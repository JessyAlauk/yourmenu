package br.com.yourmenu.order.core.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record KitchenProgressDomain(UUID eventId, int schemaVersion, String eventType, UUID submissionEventId,
                                    UUID establishmentId, UUID orderId, long revision, Instant kitchenReceivedAt, Instant occurredAt,
                                    List<Item> items) {
    public record Item(UUID orderItemId, OrderItemDomain.Status status,
                       Instant preparingAt, Instant preparedAt, Instant deliveredAt) {}
}
