package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.OrderOutboxDomain;
import br.com.yourmenu.order.core.gateway.OrderEventGateway;
import br.com.yourmenu.order.core.gateway.OrderOutboxGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.util.UUID;

@Component
public class PublishPendingOrderEventsUseCase {
    private static final Logger LOGGER = LoggerFactory.getLogger(PublishPendingOrderEventsUseCase.class);
    private static final Duration LEASE = Duration.ofSeconds(45);
    private static final int BATCH_SIZE = 20;

    private final OrderOutboxGateway outbox;
    private final OrderEventGateway events;
    private final Clock clock;

    public PublishPendingOrderEventsUseCase(OrderOutboxGateway outbox, OrderEventGateway events, Clock clock) {
        this.outbox = outbox;
        this.events = events;
        this.clock = clock;
    }

    public void execute() {
        for (UUID id : outbox.findCandidates(clock.instant(), BATCH_SIZE)) {
            var now = clock.instant();
            outbox.claim(id, UUID.randomUUID(), now, now.plus(LEASE)).ifPresent(this::publish);
        }
    }

    private void publish(OrderOutboxDomain event) {
        try {
            events.publish(event.orderId(), event.payload());
        } catch (RuntimeException failure) {
            LOGGER.warn("Order event {} publication failed ({})", event.eventId(), failure.getClass().getSimpleName());
            long delay = Math.min(60, 1L << Math.min(event.attemptCount() - 1, 6));
            outbox.retry(event.eventId(), event.claimToken(), clock.instant().plusSeconds(delay));
            return;
        }
        if (!outbox.markPublished(event.eventId(), event.claimToken(), clock.instant())) {
            LOGGER.warn("Order event {} publication acknowledged after its reservation was lost", event.eventId());
        }
    }
}
