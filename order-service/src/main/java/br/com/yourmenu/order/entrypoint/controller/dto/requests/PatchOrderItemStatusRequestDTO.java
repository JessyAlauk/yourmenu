package br.com.yourmenu.order.entrypoint.controller.dto.requests;

import br.com.yourmenu.order.core.domain.OrderItemDomain;
import jakarta.validation.constraints.NotNull;

public record PatchOrderItemStatusRequestDTO(@NotNull Status status) {
    public enum Status {
        PREPARING, PREPARED, DELIVERED;

        public OrderItemDomain.Status toDomainStatus() {
            return OrderItemDomain.Status.valueOf(name());
        }
    }
}
