package br.com.yourmenu.kitchen.core;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record KitchenOrder(UUID orderId, UUID establishmentId, UUID submissionEventId, int tableNumber, OffsetDateTime kitchenReceivedAt,
                           long revision, List<Item> items) {
    public enum Status { PENDING, PREPARING, PREPARED, DELIVERED }

    public record Item(UUID orderItemId, String name, int quantity, Status status,
                       OffsetDateTime preparingAt, OffsetDateTime preparedAt, OffsetDateTime deliveredAt) {}
}
