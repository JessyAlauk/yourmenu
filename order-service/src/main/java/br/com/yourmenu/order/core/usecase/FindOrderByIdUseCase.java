package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.OrderDomain;
import br.com.yourmenu.order.core.gateway.OrderGateway;
import br.com.yourmenu.order.core.exception.OrderException;

import java.util.UUID;

import static br.com.yourmenu.order.core.exception.OrderException.Code.ORDER_NOT_FOUND;
import org.springframework.stereotype.Component;

@Component
public class FindOrderByIdUseCase {
    private final OrderGateway gateway;

    public FindOrderByIdUseCase(OrderGateway gateway) {
        this.gateway = gateway;
    }

    public OrderDomain execute(UUID scope, UUID id) {
        return gateway.findById(scope, id).orElseThrow(() -> new OrderException(ORDER_NOT_FOUND, "The order was not found"));
    }
}
