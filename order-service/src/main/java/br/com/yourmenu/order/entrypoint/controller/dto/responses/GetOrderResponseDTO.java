package br.com.yourmenu.order.entrypoint.controller.dto.responses;

import io.swagger.v3.oas.annotations.media.Schema;
import br.com.yourmenu.order.core.domain.OrderDomain;
import br.com.yourmenu.order.core.domain.OrderItemDomain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record GetOrderResponseDTO(UUID orderId, UUID tabId, int tableNumber, OrderDomain.Status status,
                                  Instant createdAt, Instant queuedAt, Instant kitchenReceivedAt,
                                  Instant closedAt, List<Item> items, @Schema(description = "Valor BRL decimal em texto", nullable = true) String total) {
    public record Item(UUID orderItemId, UUID menuItemId, String name, boolean alcoholic, int quantity,
                       OrderItemDomain.Status status, Instant preparingAt, Instant preparedAt, Instant deliveredAt, @Schema(description = "Valor BRL decimal em texto", nullable = true) String unitPrice) {}
}
