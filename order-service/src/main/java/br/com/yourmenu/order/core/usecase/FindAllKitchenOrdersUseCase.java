package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.OrderDomain;
import br.com.yourmenu.order.core.gateway.OrderGateway;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class FindAllKitchenOrdersUseCase {
    private final OrderGateway gateway;

    public FindAllKitchenOrdersUseCase(OrderGateway gateway) {
        this.gateway = gateway;
    }

    public List<OrderDomain> execute() {
        return gateway.findAllKitchenOrders();
    }
}
