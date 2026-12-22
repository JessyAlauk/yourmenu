package br.com.yourmenu.kitchen.core;

import br.com.yourmenu.kitchen.persistence.KitchenStore;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static br.com.yourmenu.kitchen.core.KitchenOrder.Status.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class KitchenServiceTest {
    private final UUID scope = UUID.randomUUID();
    private final OffsetDateTime now = OffsetDateTime.parse("2026-06-04T12:00:00Z");
    private final UUID order = UUID.randomUUID();
    private final UUID event = UUID.randomUUID();
    private final UUID item = UUID.randomUUID();
    private final KitchenStore store = mock(KitchenStore.class);
    private final KitchenService service = new KitchenService(store,
            Clock.fixed(now.toInstant(), ZoneOffset.UTC), JsonMapper.builder().build());

    @Test
    void duplicateSubmissionCreatesOnlyOneOutboxRevision() {
        var message = new OrderSubmitted(event, "OrderSubmitted", 2, now.toInstant(), scope, order, UUID.randomUUID(),
                12, List.of(new OrderSubmitted.Item(item, UUID.randomUUID(), "Prato", false, 1)));
        when(store.insert(message, now)).thenReturn(true, false);
        when(store.find(scope, order, false)).thenReturn(Optional.of(view(1, PENDING)));
        service.receive(message);
        service.receive(message);
        verify(store).enqueue(any(UUID.class), eq(order), eq(1L), contains("PENDING"), eq(now));
    }

    @Test
    void advancesOneStageAndTreatsTheSameStatusAsAnIdempotentRepeat() {
        var advanced = view(2, PREPARING);
        when(store.find(scope, order, true)).thenReturn(Optional.of(view(1, PENDING)), Optional.of(advanced));
        when(store.find(scope, order, false)).thenReturn(Optional.of(advanced));
        assertEquals(advanced, service.advance(scope, order, item, PREPARING));
        assertSame(advanced, service.advance(scope, order, item, PREPARING));
        verify(store).advance(scope, order, item, PREPARING, now);
        verify(store).enqueue(any(UUID.class), eq(order), eq(2L), contains("PREPARING"), eq(now));
    }

    @Test
    void forbidsSkippingPreparation() {
        when(store.find(scope, order, true)).thenReturn(Optional.of(view(1, PENDING)));
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> service.advance(scope, order, item, DELIVERED)).getStatusCode().value());
        verify(store, never()).advance(any(), any(), any(), any(), any());
    }

    private KitchenOrder view(long revision, KitchenOrder.Status status) {
        return new KitchenOrder(order, scope, event, 12, now, revision,
                List.of(new KitchenOrder.Item(item, "Prato", 1, status,
                        status == PREPARING ? now : null, null, null)));
    }
}
