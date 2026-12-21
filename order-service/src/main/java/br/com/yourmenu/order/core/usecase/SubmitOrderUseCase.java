package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.AlcoholAgePolicy;
import br.com.yourmenu.order.core.domain.OrderDomain;
import br.com.yourmenu.order.core.domain.OrderItemDomain;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.core.gateway.CustomerGateway;
import br.com.yourmenu.order.core.gateway.OrderGateway;
import br.com.yourmenu.order.core.gateway.TabGateway;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.UUID;

import static br.com.yourmenu.order.core.exception.OrderException.Code.CUSTOMER_AGE_UNVERIFIED;
import static br.com.yourmenu.order.core.exception.OrderException.Code.ORDER_NOT_FOUND;

@Component
public class SubmitOrderUseCase {
    private final OrderGateway orders;
    private final TabGateway tabs;
    private final CustomerGateway customers;
    private final AlcoholAgePolicy agePolicy;
    private final Clock clock;

    public SubmitOrderUseCase(OrderGateway orders, TabGateway tabs, CustomerGateway customers,
                              AlcoholAgePolicy agePolicy, Clock clock) {
        this.orders = orders;
        this.tabs = tabs;
        this.customers = customers;
        this.agePolicy = agePolicy;
        this.clock = clock;
    }

    public OrderDomain execute(UUID orderId) {
        var order = orders.findById(orderId)
                .orElseThrow(() -> new OrderException(ORDER_NOT_FOUND, "The order was not found"));
        if (order.status() != OrderDomain.Status.DRAFT) {
            return order;
        }
        if (order.items().stream().anyMatch(OrderItemDomain::alcoholic)) {
            var customer = customers.findById(tabs.findCustomerId(order.tabId()))
                    .orElseThrow(() -> new OrderException(CUSTOMER_AGE_UNVERIFIED, "The customer's age could not be verified"));
            agePolicy.verify(customer.dateOfBirth());
        }
        return orders.submit(orderId, clock.instant());
    }
}
