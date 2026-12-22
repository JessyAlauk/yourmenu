package br.com.yourmenu.kitchen.core;

import br.com.yourmenu.kitchen.persistence.KitchenStore;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.stream.Stream;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class KitchenService {
    private final KitchenStore store;
    private final Clock clock;
    private final JsonMapper json;

    public KitchenService(KitchenStore store, Clock clock, JsonMapper json) {
        this.store = store;
        this.clock = clock;
        this.json = json;
    }

    @Transactional
    public void receive(OrderSubmitted message) {
        if (!"OrderSubmitted".equals(message.eventType()) || message.schemaVersion() != 2 || message.establishmentId() == null
                || message.eventId() == null || message.orderId() == null || message.tabId() == null || message.occurredAt() == null
                || message.tableNumber() < 1 || message.items() == null || message.items().isEmpty()
                || message.items().stream().anyMatch(item -> item == null || item.orderItemId() == null
                || item.menuItemId() == null || item.alcoholic() == null || item.name() == null || item.name().isBlank()
                || item.name().length() > 120 || item.quantity() < 1)
                || message.items().stream().map(OrderSubmitted.Item::orderItemId).distinct().count() != message.items().size()) {
            throw new IllegalArgumentException("Invalid submission event");
        }
        var submittedAt = message.occurredAt().atOffset(ZoneOffset.UTC).truncatedTo(ChronoUnit.MICROS);
        var now = latest(OffsetDateTime.now(clock).truncatedTo(ChronoUnit.MICROS), submittedAt);
        if (store.insert(message, now)) {
            publish(store.find(message.establishmentId(), message.orderId(), false).orElseThrow(), now);
        } else if (store.find(message.establishmentId(), message.orderId(), false)
                .filter(order -> order.submissionEventId().equals(message.eventId())).isEmpty()) {
            throw new IllegalArgumentException("Submission identity conflicts with an existing order");
        }
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<KitchenOrder> queue(UUID establishmentId) {
        return store.queue(establishmentId);
    }

    @Transactional
    public KitchenOrder advance(UUID establishmentId, UUID orderId, UUID itemId, KitchenOrder.Status target) {
        var order = store.find(establishmentId, orderId, true).orElseThrow(() -> missing("ORDER_NOT_FOUND"));
        var item = order.items().stream().filter(candidate -> candidate.orderItemId().equals(itemId))
                .findFirst().orElseThrow(() -> missing("ORDER_ITEM_NOT_FOUND"));
        if (item.status() == target) {
            return order;
        }
        if (target == null || target.ordinal() != item.status().ordinal() + 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "INVALID_STATUS_TRANSITION");
        }
        var now = order.items().stream()
                .flatMap(line -> Stream.of(line.preparingAt(), line.preparedAt(), line.deliveredAt()))
                .filter(Objects::nonNull)
                .reduce(latest(OffsetDateTime.now(clock).truncatedTo(ChronoUnit.MICROS), order.kitchenReceivedAt()),
                        this::latest);
        store.advance(establishmentId, orderId, itemId, target, now);
        var updated = store.find(establishmentId, orderId, false).orElseThrow();
        publish(updated, now);
        return updated;
    }

    private OffsetDateTime latest(OffsetDateTime first, OffsetDateTime second) {
        return first.isBefore(second) ? second : first;
    }

    private void publish(KitchenOrder order, OffsetDateTime now) {
        var event = KitchenOrderProgress.from(order, now);
        store.enqueue(event.eventId(), event.orderId(), event.revision(), json.writeValueAsString(event), now);
    }

    private ResponseStatusException missing(String code) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, code);
    }
}
