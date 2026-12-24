package br.com.yourmenu.order.core.domain;

import java.math.BigDecimal;
import br.com.yourmenu.order.core.exception.OrderException;

import java.time.Instant;
import java.util.UUID;

import static br.com.yourmenu.order.core.exception.OrderException.Code.INVALID_STATUS_TRANSITION;

public record OrderItemDomain(UUID orderItemId, UUID menuItemId, String name, boolean alcoholic, int quantity,
                              Status status, Instant preparingAt, Instant preparedAt, Instant deliveredAt, BigDecimal unitPrice,
                              String description) {
    public OrderItemDomain(UUID orderItemId, UUID menuItemId, String name, boolean alcoholic, int quantity,
                           Status status, Instant preparingAt, Instant preparedAt, Instant deliveredAt,
                           BigDecimal unitPrice) {
        this(orderItemId, menuItemId, name, alcoholic, quantity, status, preparingAt, preparedAt, deliveredAt,
                unitPrice, null);
    }

    public enum Status { PENDING, PREPARING, PREPARED, DELIVERED }

    public OrderItemDomain transitionTo(Status target, Instant now) {
        if (target == status) {
            return this;
        }
        boolean valid = switch (status) {
            case PENDING -> target == Status.PREPARING;
            case PREPARING -> target == Status.PREPARED;
            case PREPARED -> target == Status.DELIVERED;
            case DELIVERED -> false;
        };
        if (!valid) {
            throw new OrderException(INVALID_STATUS_TRANSITION, "The order item cannot transition to the requested status");
        }
        return new OrderItemDomain(orderItemId, menuItemId, name, alcoholic, quantity, target,
                target == Status.PREPARING ? now : preparingAt,
                target == Status.PREPARED ? now : preparedAt,
                target == Status.DELIVERED ? now : deliveredAt, unitPrice, description);
    }
}
