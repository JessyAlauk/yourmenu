package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.OrderDomain;
import br.com.yourmenu.order.core.domain.OrderItemDomain;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.core.gateway.OrderGateway;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.UUID;

import static br.com.yourmenu.order.core.exception.OrderException.Code.INVALID_REQUEST;

@Component
public class UpdateOrderItemStatusUseCase {
    private final OrderGateway orders;
    private final Clock clock;

    public UpdateOrderItemStatusUseCase(OrderGateway orders, Clock clock) {
        this.orders = orders;
        this.clock = clock;
    }

    public OrderDomain execute(UUID orderId, UUID orderItemId, OrderItemDomain.Status status) {
        if (status == null || status == OrderItemDomain.Status.PENDING) {
            throw new OrderException(INVALID_REQUEST, "A valid kitchen item status is required");
        }
        return orders.updateItemStatus(orderId, orderItemId, status, clock.instant());
    }
}
