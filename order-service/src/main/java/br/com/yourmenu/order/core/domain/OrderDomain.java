package br.com.yourmenu.order.core.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderDomain(UUID orderId, UUID tabId, int tableNumber, Status status, Instant createdAt,
                          Instant queuedAt, Instant kitchenReceivedAt, Instant closedAt, List<OrderItemDomain> items) {
    public enum Status { DRAFT, QUEUED, IN_KITCHEN, CLOSED }
}
