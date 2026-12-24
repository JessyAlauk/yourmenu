package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.OrderDomain;
import br.com.yourmenu.order.core.domain.OrderItemDomain;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.core.gateway.OrderGateway;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore.CustomerSession;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.UUID;

import static br.com.yourmenu.order.core.exception.OrderException.Code.*;

@Component
public class SubmitOrderUseCase {
    private final OrderGateway orders;
    private final TemporaryServiceStore store;
    private final Clock clock;

    public SubmitOrderUseCase(OrderGateway orders, TemporaryServiceStore store, Clock clock) {
        this.orders = orders;
        this.store = store;
        this.clock = clock;
    }

    @Transactional
    public OrderDomain execute(UUID orderId, CustomerSession principal) {
        var scope = principal.establishmentId();
        var tabId = store.tabOfOrder(scope, orderId).filter(principal.tabId()::equals)
                .orElseThrow(() -> new OrderException(ORDER_NOT_FOUND, "The order was not found"));
        OccupancyService.requireOpen(store.lockForTab(scope, tabId)
                .orElseThrow(() -> new OrderException(ORDER_NOT_FOUND, "The order was not found")));
        store.requireActiveTabLock(tabId);
        var session = store.session(scope, principal.sessionId(), OffsetDateTime.now(clock))
                .orElseThrow(() -> new OrderException(ORDER_NOT_FOUND, "The order was not found"));
        var order = orders.findById(scope, orderId)
                .orElseThrow(() -> new OrderException(ORDER_NOT_FOUND, "The order was not found"));
        if (order.status() != OrderDomain.Status.DRAFT) {
            return order;
        }
        if (!session.adult() && order.items().stream().anyMatch(OrderItemDomain::alcoholic)) {
            throw new OrderException(AGE_REQUIREMENT_NOT_MET, "The customer must be at least 18 to order alcohol");
        }
        return orders.submit(scope, orderId, clock.instant());
    }
}
