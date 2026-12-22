package br.com.yourmenu.kitchen.core;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record KitchenOrderProgress(UUID eventId, int schemaVersion, String eventType, UUID submissionEventId,
                                   UUID establishmentId, UUID orderId, long revision, OffsetDateTime kitchenReceivedAt,
                                   OffsetDateTime occurredAt, List<Item> items) {
    public static KitchenOrderProgress from(KitchenOrder order, OffsetDateTime now) {
        return new KitchenOrderProgress(UUID.randomUUID(), 2, "KitchenOrderProgressed", order.submissionEventId(),
                order.establishmentId(), order.orderId(), order.revision(), order.kitchenReceivedAt(), now,
                order.items().stream().map(item -> new Item(item.orderItemId(), item.status(), item.preparingAt(),
                        item.preparedAt(), item.deliveredAt())).toList());
    }

    public record Item(UUID orderItemId, KitchenOrder.Status status, OffsetDateTime preparingAt,
                       OffsetDateTime preparedAt, OffsetDateTime deliveredAt) {}
}
