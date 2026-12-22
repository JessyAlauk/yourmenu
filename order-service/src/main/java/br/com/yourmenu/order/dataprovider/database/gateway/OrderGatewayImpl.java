package br.com.yourmenu.order.dataprovider.database.gateway;

import br.com.yourmenu.order.core.domain.OrderDomain;
import br.com.yourmenu.order.core.domain.OrderItemDomain;
import br.com.yourmenu.order.core.domain.OrderSubmittedDomain;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.core.gateway.OrderGateway;
import br.com.yourmenu.order.core.domain.KitchenProgressDomain;
import br.com.yourmenu.order.dataprovider.database.entity.OrderEntity;
import br.com.yourmenu.order.dataprovider.database.entity.OrderItemEntity;
import br.com.yourmenu.order.dataprovider.database.entity.OrderOutboxEntity;
import br.com.yourmenu.order.dataprovider.database.entity.TabEntity;
import br.com.yourmenu.order.dataprovider.database.mapper.OrderEntityMapper;
import br.com.yourmenu.order.core.usecase.OccupancyService;
import br.com.yourmenu.order.dataprovider.database.repository.OrderItemRepository;
import br.com.yourmenu.order.dataprovider.database.repository.OrderOutboxRepository;
import br.com.yourmenu.order.dataprovider.database.repository.OrderRepository;
import br.com.yourmenu.order.dataprovider.database.repository.TabRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static br.com.yourmenu.order.core.exception.OrderException.Code.INVALID_REQUEST;
import static br.com.yourmenu.order.core.exception.OrderException.Code.ORDER_NOT_FOUND;
import static br.com.yourmenu.order.core.exception.OrderException.Code.TAB_NOT_FOUND;

@Repository
public class OrderGatewayImpl implements OrderGateway {
    private final OrderRepository orders;
    private final OrderItemRepository items;
    private final TabRepository tabs;
    private final OrderOutboxRepository outbox;
    private final TemporaryServiceStore store;
    private final OrderEntityMapper mapper;
    private final JsonMapper json;

    public OrderGatewayImpl(OrderRepository orders, OrderItemRepository items, TabRepository tabs,
                            OrderOutboxRepository outbox, TemporaryServiceStore store,
                            OrderEntityMapper mapper, JsonMapper json) {
        this.orders = orders;
        this.items = items;
        this.tabs = tabs;
        this.outbox = outbox;
        this.store = store;
        this.mapper = mapper;
        this.json = json;
    }

    @Override
    @Transactional
    public OrderDomain insert(UUID scope, UUID tabId, List<OrderItemDomain> lines, Instant now) {
        requireOpenTab(scope, tabId);
        var tab = findTab(scope, tabId);
        var orderId = UUID.randomUUID();
        var total = lines.stream()
                .map(line -> line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())))
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
        if (total.precision() > 19) {
            throw new OrderException(INVALID_REQUEST, "The order total exceeds the supported amount");
        }
        var entity = orders.saveAndFlush(new OrderEntity(orderId, tabId, now, total));
        var orderItems = new ArrayList<OrderItemEntity>(lines.size());
        for (int index = 0; index < lines.size(); index++) {
            orderItems.add(new OrderItemEntity(orderId, index + 1, lines.get(index)));
        }
        return mapper.toOrderDomain(entity, tab.tableNumber(), items.saveAll(orderItems));
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Optional<OrderDomain> findById(UUID scope, UUID orderId) {
        return orders.findScoped(scope, orderId).map(order -> toOrderDomain(scope, order));
    }

    @Override
    @Transactional
    public OrderDomain submit(UUID scope, UUID orderId, Instant now) {
        requireOpenTab(scope, store.tabOfOrder(scope, orderId).orElseThrow(() -> new OrderException(ORDER_NOT_FOUND, "The order was not found")));
        var order = lockOrder(scope, orderId);
        if (order.status() != OrderDomain.Status.DRAFT) {
            return toOrderDomain(scope, order);
        }
        if (store.committedTotal(scope, order.tabId()).add(order.total()).precision() > 19) {
            throw new OrderException(INVALID_REQUEST, "The tab total exceeds the supported amount");
        }
        order.queue(now);
        var result = toOrderDomain(scope, order);
        var event = OrderSubmittedDomain.from(scope, UUID.randomUUID(), result);
        outbox.save(new OrderOutboxEntity(event.eventId(), orderId, json.writeValueAsString(event), now));
        return result;
    }

    @Override
    @Transactional
    public void apply(KitchenProgressDomain progress) {
        var scope = progress.establishmentId();
        var tabId = store.tabOfOrder(scope, progress.orderId())
                .orElseThrow(() -> invalidProgress("unknown order"));
        store.lockForTab(scope, tabId).orElseThrow(() -> invalidProgress("unknown occupancy"));
        var order = lockOrder(scope, progress.orderId());
        if (outbox.findById(progress.submissionEventId())
                .filter(event -> event.orderId().equals(order.orderId()))
                .filter(event -> {
                    var submission = json.readValue(event.payload(), OrderSubmittedDomain.class);
                    return submission.schemaVersion() == 2 && scope.equals(submission.establishmentId());
                }).isEmpty()) {
            throw invalidProgress("unknown submission");
        }
        if (progress.revision() <= order.kitchenRevision()) {
            return;
        }
        if (order.status() != OrderDomain.Status.QUEUED && order.status() != OrderDomain.Status.IN_KITCHEN) {
            throw invalidProgress("order state does not accept updates");
        }
        if (progress.kitchenReceivedAt().isBefore(order.queuedAt())
                || (order.kitchenReceivedAt() != null && !order.kitchenReceivedAt().equals(progress.kitchenReceivedAt()))) {
            throw invalidProgress("invalid receipt timestamp");
        }
        var rows = items.findAllByOrderIdOrderByPositionAsc(order.orderId());
        var updates = new java.util.HashMap<UUID, KitchenProgressDomain.Item>();
        for (var item : progress.items()) {
            if (item.orderItemId() == null || updates.putIfAbsent(item.orderItemId(), item) != null) {
                throw invalidProgress("duplicate or missing item");
            }
        }
        if (updates.size() != rows.size()) {
            throw invalidProgress("item count differs");
        }
        Instant lastDelivery = null;
        boolean delivered = true;
        for (var row : rows) {
            var update = updates.get(row.orderItemId());
            validate(row, update, progress);
            row.applyProgress(update);
            if (update.deliveredAt() == null) {
                delivered = false;
            } else if (lastDelivery == null || lastDelivery.isBefore(update.deliveredAt())) {
                lastDelivery = update.deliveredAt();
            }
        }
        if (order.kitchenReceivedAt() == null) {
            order.receive(progress.kitchenReceivedAt());
        }
        if (delivered) {
            order.close(lastDelivery);
        }
        order.reflectRevision(progress.revision());
        if (!store.recordProgress(progress.eventId(), progress.orderId(), progress.revision())) {
            throw invalidProgress("progress identity conflicts with a recorded event");
        }
    }

    private void validate(OrderItemEntity row, KitchenProgressDomain.Item next, KitchenProgressDomain progress) {
        if (next == null || next.status() == null || next.status().ordinal() < row.status().ordinal()) {
            throw invalidProgress("item is absent or regressed");
        }
        Instant[] previous = {row.preparingAt(), row.preparedAt(), row.deliveredAt()};
        Instant[] incoming = {next.preparingAt(), next.preparedAt(), next.deliveredAt()};
        var earliest = progress.kitchenReceivedAt();
        for (int index = 0; index < incoming.length; index++) {
            var time = incoming[index];
            if ((index < next.status().ordinal()) != (time != null)
                    || (previous[index] != null && !previous[index].equals(time))) {
                throw invalidProgress("item lifecycle is inconsistent");
            }
            if (time != null) {
                if (time.isBefore(earliest) || time.isAfter(progress.occurredAt())) {
                    throw invalidProgress("item timestamps are out of order");
                }
                earliest = time;
            }
        }
    }

    private IllegalArgumentException invalidProgress(String reason) {
        return new IllegalArgumentException("Invalid kitchen progress: " + reason);
    }

    private void requireOpenTab(UUID scope, UUID tabId) {
        OccupancyService.requireOpen(store.lockForTab(scope, tabId)
                .orElseThrow(() -> new OrderException(TAB_NOT_FOUND, "The tab was not found")));
    }

    private OrderEntity lockOrder(UUID scope, UUID orderId) {
        return orders.lockScoped(scope, orderId)
                .orElseThrow(() -> new OrderException(ORDER_NOT_FOUND, "The order was not found"));
    }

    private TabEntity findTab(UUID scope, UUID tabId) {
        return tabs.findScoped(scope, tabId).orElseThrow(() -> new OrderException(TAB_NOT_FOUND, "The tab was not found"));
    }

    private OrderDomain toOrderDomain(UUID scope, OrderEntity order) {
        return mapper.toOrderDomain(order, findTab(scope, order.tabId()).tableNumber(),
                items.findAllByOrderIdOrderByPositionAsc(order.orderId()));
    }
}
