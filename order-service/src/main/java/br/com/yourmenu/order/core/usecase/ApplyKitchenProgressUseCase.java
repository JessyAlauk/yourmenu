package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.KitchenProgressDomain;
import br.com.yourmenu.order.core.gateway.OrderGateway;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class ApplyKitchenProgressUseCase {
    private final OrderGateway orders;

    public ApplyKitchenProgressUseCase(OrderGateway orders) {
        this.orders = orders;
    }

    public void execute(KitchenProgressDomain message) {
        if (message.schemaVersion() != 2 || message.establishmentId() == null || !"KitchenOrderProgressed".equals(message.eventType())
                || message.eventId() == null || message.orderId() == null || message.submissionEventId() == null
                || message.revision() < 1 || message.kitchenReceivedAt() == null || message.occurredAt() == null
                || message.occurredAt().isBefore(message.kitchenReceivedAt()) || message.items() == null
                || message.items().isEmpty() || message.items().stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Invalid progress event");
        }
        orders.apply(message);
    }
}
