package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.TabDomain;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.core.gateway.CustomerGateway;
import br.com.yourmenu.order.core.gateway.TabGateway;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.UUID;

import static br.com.yourmenu.order.core.exception.OrderException.Code.CUSTOMER_NOT_FOUND;
import static br.com.yourmenu.order.core.exception.OrderException.Code.INVALID_REQUEST;

@Component
public class InsertTabUseCase {
    private final CustomerGateway customers;
    private final TabGateway tabs;
    private final Clock clock;

    public InsertTabUseCase(CustomerGateway customers, TabGateway tabs, Clock clock) {
        this.customers = customers;
        this.tabs = tabs;
        this.clock = clock;
    }

    public TabDomain execute(UUID customerId, int tableNumber) {
        if (customerId == null || tableNumber < 1) {
            throw new OrderException(INVALID_REQUEST, "A customer and a positive table number are required");
        }
        customers.findById(customerId)
                .orElseThrow(() -> new OrderException(CUSTOMER_NOT_FOUND, "The customer was not found"));
        return tabs.insert(customerId, tableNumber, clock.instant());
    }
}
