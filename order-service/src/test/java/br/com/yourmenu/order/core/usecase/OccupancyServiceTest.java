package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.AlcoholAgePolicy;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore.Occupancy;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OccupancyServiceTest {
    private final UUID scope = UUID.randomUUID();
    private final UUID id = UUID.randomUUID();
    private final OffsetDateTime now = OffsetDateTime.parse("2026-06-04T12:00:00Z");
    private final Clock clock = Clock.fixed(now.toInstant(), ZoneOffset.UTC);
    private final TemporaryServiceStore store = mock(TemporaryServiceStore.class);
    private final Occupancy opened = new Occupancy(id, 12, now, null);
    private final OccupancyService service = new OccupancyService(store, new AlcoholAgePolicy(clock), clock);
    private final LocalDate birth = LocalDate.of(1990, 6, 4);

    @Test
    void equivalentPhonesGoThroughTheSameUniquenessCheck() {
        when(store.occupancy(scope, id, true)).thenReturn(Optional.of(opened));
        when(store.insertCustomer(eq(scope), any(), eq(id), eq("+5511912345678"), eq(true))).thenReturn(true, false);
        when(store.createTab(any(), any(), eq(opened), eq(now))).thenReturn(11L);
        assertEquals(11L, service.join(scope, id, "(11) 91234-5678", birth).tabNumber());
        assertEquals(OrderException.Code.PHONE_ACTIVE,
                assertThrows(OrderException.class, () -> service.join(scope, id, "+55 11 91234-5678", birth)).code());
        verify(store, times(2)).insertCustomer(eq(scope), any(), eq(id), eq("+5511912345678"), eq(true));
        verify(store).createSession(any(), any(), eq(now.plusDays(1)));
    }

    @Test
    void reopeningAllowsASeparateIdentityForTheSamePhone() {
        when(store.occupancy(scope, id, true)).thenReturn(Optional.of(opened));
        var next = UUID.randomUUID();
        var reopened = new Occupancy(next, 12, now, null);
        when(store.occupancy(scope, next, true)).thenReturn(Optional.of(reopened));
        when(store.insertCustomer(eq(scope), any(), any(), eq("+5511912345678"), eq(true))).thenReturn(true);
        when(store.createTab(any(), any(), any(), eq(now))).thenReturn(11L, 12L);
        var first = service.join(scope, id, "+5511912345678", birth);
        var second = service.join(scope, next, "+5511912345678", birth);
        assertNotEquals(first.tabId(), second.tabId());
        assertNotEquals(first.sessionId(), second.sessionId());
        assertEquals(next, second.occupancyId());
        assertEquals(12L, second.tabNumber());
    }

    @Test
    void closingDelegatesTheAtomicPurgeAndReturnsClosedState() {
        when(store.occupancy(scope, id, true)).thenReturn(Optional.of(opened));
        when(store.occupancy(scope, id, false)).thenReturn(Optional.of(new Occupancy(id, 12, now, now)));
        assertEquals(now, service.close(scope, id).closedAt());
        verify(store).close(scope, id, now);
    }

    @Test
    void pendingDeliveryPreventsClosingAndPurging() {
        when(store.occupancy(scope, id, true)).thenReturn(Optional.of(opened));
        when(store.hasUndelivered(scope, id)).thenReturn(true);
        assertEquals(OrderException.Code.ORDERS_PENDING,
                assertThrows(OrderException.class, () -> service.close(scope, id)).code());
        verify(store, never()).close(any(), any(), any());
    }

    @Test
    void persistenceFailureIsPropagatedToTheTransaction() {
        when(store.occupancy(scope, id, true)).thenReturn(Optional.of(opened));
        var failure = new IllegalStateException("Database failed");
        doThrow(failure).when(store).close(scope, id, now);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> service.close(scope, id)));
    }
}
