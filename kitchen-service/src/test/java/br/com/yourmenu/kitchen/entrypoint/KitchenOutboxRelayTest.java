package br.com.yourmenu.kitchen.entrypoint;

import br.com.yourmenu.kitchen.persistence.KitchenStore;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.mockito.Mockito.*;

class KitchenOutboxRelayTest {
    @Test
    void retriesTheSameClaimAfterBrokerFailureAndMarksItOnce() {
        var store = mock(KitchenStore.class);
        @SuppressWarnings("unchecked")
        var kafka = (KafkaTemplate<String, String>) mock(KafkaTemplate.class);
        var now = OffsetDateTime.parse("2026-06-04T12:00:00Z");
        var claim = new KitchenStore.Claim(UUID.randomUUID(), UUID.randomUUID(), "same-progress-event", 2, now);
        when(store.claim(any(), eq(now))).thenReturn(List.of(claim));
        when(kafka.send("progress", claim.orderId().toString(), claim.payload()))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("Broker unavailable")),
                        CompletableFuture.completedFuture(null));
        var relay = new KitchenOutboxRelay(store, kafka, Clock.fixed(now.toInstant(), ZoneOffset.UTC), new io.micrometer.core.instrument.simple.SimpleMeterRegistry(), "progress");

        relay.relay();
        verify(store).retry(eq(claim.eventId()), any(), eq(now.plusSeconds(4)));
        verify(store, never()).published(any(), any(), any());

        relay.relay();
        verify(kafka, times(2)).send("progress", claim.orderId().toString(), claim.payload());
        verify(store).published(eq(claim.eventId()), any(), eq(now));
    }
}
