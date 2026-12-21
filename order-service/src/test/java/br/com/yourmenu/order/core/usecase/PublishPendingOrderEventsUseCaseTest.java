package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.OrderOutboxDomain;
import br.com.yourmenu.order.core.gateway.OrderEventGateway;
import br.com.yourmenu.order.core.gateway.OrderOutboxGateway;
import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.*;

class PublishPendingOrderEventsUseCaseTest {
    private final Instant now = Instant.parse("2026-06-04T12:00:00Z");
    private final UUID eventId = UUID.randomUUID();
    private final UUID orderId = UUID.randomUUID();
    private final UUID claimToken = UUID.randomUUID();
    private final String payload = "order payload";
    private final OrderOutboxGateway outbox = mock(OrderOutboxGateway.class);
    private final OrderEventGateway events = mock(OrderEventGateway.class);
    private final PublishPendingOrderEventsUseCase useCase =
            new PublishPendingOrderEventsUseCase(outbox, events, Clock.fixed(now, ZoneOffset.UTC));

    @Test
    void retriesSameEventAfterFailedPublishAndMarksOnlyAfterSuccess() {
        when(outbox.findCandidates(now, 20)).thenReturn(List.of(eventId));
        when(outbox.claim(eq(eventId), any(), eq(now), eq(now.plusSeconds(45))))
                .thenReturn(Optional.of(new OrderOutboxDomain(eventId, orderId, payload, claimToken, 1)));
        doThrow(new IllegalStateException()).doNothing().when(events).publish(orderId, payload);
        useCase.execute();
        verify(outbox, never()).markPublished(any(), any(), any());
        useCase.execute();

        var ordered = inOrder(events, outbox);
        ordered.verify(events).publish(orderId, payload);
        ordered.verify(outbox).retry(eventId, claimToken, now.plusSeconds(1));
        ordered.verify(events).publish(orderId, payload);
        ordered.verify(outbox).markPublished(eventId, claimToken, now);
    }

    @Test
    void doesNotPublishWhenAnotherRelayOwnsTheReservation() {
        when(outbox.findCandidates(now, 20)).thenReturn(List.of(eventId));
        useCase.execute();
        verifyNoInteractions(events);
    }
}
