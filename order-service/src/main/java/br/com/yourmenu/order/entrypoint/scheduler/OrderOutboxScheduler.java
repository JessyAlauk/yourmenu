package br.com.yourmenu.order.entrypoint.scheduler;

import br.com.yourmenu.order.core.usecase.PublishPendingOrderEventsUseCase;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "order.outbox.relay-enabled", havingValue = "true", matchIfMissing = true)
public class OrderOutboxScheduler {
    private final PublishPendingOrderEventsUseCase publish;

    public OrderOutboxScheduler(PublishPendingOrderEventsUseCase publish) {
        this.publish = publish;
    }

    @Scheduled(fixedDelayString = "${order.outbox.relay-interval-ms}")
    public void publishPending() {
        publish.execute();
    }
}
