package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.OrderSubmittedDomain;
import br.com.yourmenu.order.core.gateway.OrderGateway;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.HashSet;
import java.util.Objects;

@Component
public class ReceiveOrderSubmittedUseCase {
    private final OrderGateway orders;
    private final Clock clock;

    public ReceiveOrderSubmittedUseCase(OrderGateway orders, Clock clock) {
        this.orders = orders;
        this.clock = clock;
    }

    public void execute(String key, OrderSubmittedDomain event) {
        if (event == null || !OrderSubmittedDomain.EVENT_TYPE.equals(event.eventType())
                || !Objects.equals(OrderSubmittedDomain.SCHEMA_VERSION, event.schemaVersion())
                || event.eventId() == null || event.occurredAt() == null || event.tabId() == null
                || event.orderId() == null || !event.orderId().toString().equals(key)
                || event.tableNumber() == null || event.tableNumber() < 1 || event.items() == null
                || event.items().isEmpty()) {
            throw new IllegalArgumentException("Invalid OrderSubmitted event");
        }
        var itemIds = new HashSet<>();
        for (var item : event.items()) {
            if (item == null || item.orderItemId() == null || !itemIds.add(item.orderItemId())
                    || item.menuItemId() == null || item.name() == null || item.name().isBlank()
                    || item.alcoholic() == null || item.quantity() == null || item.quantity() < 1) {
                throw new IllegalArgumentException("Invalid OrderSubmitted event item");
            }
        }
        orders.receive(event, clock.instant());
    }
}
