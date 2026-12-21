package br.com.yourmenu.order.entrypoint.controller.dto.responses;

import br.com.yourmenu.order.core.domain.OrderDomain;
import br.com.yourmenu.order.core.domain.OrderItemDomain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record GetOrderResponseDTO(UUID orderId, UUID tabId, int tableNumber, OrderDomain.Status status,
                                  Instant createdAt, Instant queuedAt, Instant kitchenReceivedAt,
                                  Instant closedAt, List<Item> items) {
    public record Item(UUID orderItemId, UUID menuItemId, String name, boolean alcoholic, int quantity,
                       OrderItemDomain.Status status, Instant preparingAt, Instant preparedAt, Instant deliveredAt) {}
}
