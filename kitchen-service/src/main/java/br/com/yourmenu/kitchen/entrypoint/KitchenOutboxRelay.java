package br.com.yourmenu.kitchen.entrypoint;

import br.com.yourmenu.kitchen.persistence.KitchenStore;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
public class KitchenOutboxRelay {
    private static final Logger LOG = LoggerFactory.getLogger(KitchenOutboxRelay.class);

    private final KitchenStore store;
    private final KafkaTemplate<String, String> kafka;
    private final Clock clock;
    private final MeterRegistry meters;
    private final String topic;

    public KitchenOutboxRelay(KitchenStore store, KafkaTemplate<String, String> kafka, Clock clock, MeterRegistry meters,
                             @Value("${kitchen.progress-topic}") String topic) {
        this.store = store;
        this.kafka = kafka;
        this.clock = clock;
        this.meters = meters;
        this.topic = topic;
    }

    @Scheduled(fixedDelayString = "${kitchen.relay-interval-ms:1000}")
    public void relay() {
        var token = UUID.randomUUID();
        for (var claim : store.claim(token, OffsetDateTime.now(clock))) {
            var delay = Duration.between(claim.nextAttemptAt(), OffsetDateTime.now(clock));
            meters.timer("yourmenu.kitchen.outbox.ready.delay").record(delay.isNegative() ? Duration.ZERO : delay);
            try {
                kafka.send(topic, claim.orderId().toString(), claim.payload()).get(10, TimeUnit.SECONDS);
                store.published(claim.eventId(), token, OffsetDateTime.now(clock));
            } catch (InterruptedException failure) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception failure) {
                meters.counter("yourmenu.kitchen.outbox.publication.failure").increment();
                LOG.warn("Kitchen progress {} for order {} awaits retry after {}",
                        claim.eventId(), claim.orderId(), failure.getClass().getSimpleName());
                store.retry(claim.eventId(), token,
                        OffsetDateTime.now(clock).plusSeconds(1L << Math.min(claim.attempts(), 8)));
            }
        }
    }
}
