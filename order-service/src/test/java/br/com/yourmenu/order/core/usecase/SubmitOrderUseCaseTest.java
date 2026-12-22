package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.OrderDomain;
import br.com.yourmenu.order.core.domain.OrderItemDomain;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.core.gateway.OrderGateway;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore.CustomerSession;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore.Occupancy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SubmitOrderUseCaseTest {
    private final UUID scope = UUID.randomUUID();
    private final OffsetDateTime now = OffsetDateTime.parse("2026-06-04T12:00:00Z");
    private final UUID orderId = UUID.randomUUID();
    private final UUID tabId = UUID.randomUUID();
    private final UUID occupancy = UUID.randomUUID();
    private final OrderGateway orders = mock(OrderGateway.class);
    private final TemporaryServiceStore store = mock(TemporaryServiceStore.class);
    private final SubmitOrderUseCase submit = new SubmitOrderUseCase(orders, store,
            Clock.fixed(now.toInstant(), ZoneOffset.UTC));

    @Test
    void rejectsTheWholeOrderWhenAnItemIsAlcoholicAndTheCustomerIsUnderage() {
        var session = present(false, true);
        var error = assertThrows(OrderException.class, () -> submit.execute(orderId, session));
        assertEquals(OrderException.Code.AGE_REQUIREMENT_NOT_MET, error.code());
        verify(orders, never()).submit(any(), any(), any());
    }

    @Test
    void acceptsAnAdultAndKeepsTheStoredPriceSnapshot() {
        var session = present(true, true);
        var draft = orders.findById(scope, orderId).orElseThrow();
        when(orders.submit(scope, orderId, now.toInstant())).thenReturn(new OrderDomain(orderId, tabId, 12,
                OrderDomain.Status.QUEUED, now.toInstant(), now.toInstant(), null, null, draft.items(), draft.total()));
        var result = submit.execute(orderId, session);
        assertEquals(OrderDomain.Status.QUEUED, result.status());
        assertEquals(new BigDecimal("12.00"), result.items().getFirst().unitPrice());
    }

    @Test
    void acceptsNonAlcoholicProductForUnderageCustomer() {
        var session = present(false, false);
        submit.execute(orderId, session);
        verify(orders).submit(scope, orderId, now.toInstant());
    }

    @Test
    void rejectsRevokedSessionBeforeAccessingOrder() {
        var session = present(true, true);
        when(store.session(scope, session.sessionId(), now)).thenReturn(Optional.empty());
        assertEquals(OrderException.Code.ORDER_NOT_FOUND,
                assertThrows(OrderException.class, () -> submit.execute(orderId, session)).code());
        verifyNoInteractions(orders);
    }

    private CustomerSession present(boolean adult, boolean alcoholic) {
        var session = new CustomerSession(UUID.randomUUID(), tabId, 2, occupancy, adult, scope);
        when(store.tabOfOrder(scope, orderId)).thenReturn(Optional.of(tabId));
        when(store.lockForTab(scope, tabId)).thenReturn(Optional.of(new Occupancy(occupancy, 12, now, null)));
        when(store.session(scope, session.sessionId(), now)).thenReturn(Optional.of(session));
        var price = new BigDecimal("12.00");
        var line = new OrderItemDomain(UUID.randomUUID(), UUID.randomUUID(), "Product", alcoholic, 1,
                OrderItemDomain.Status.PENDING, null, null, null, price);
        when(orders.findById(scope, orderId)).thenReturn(Optional.of(new OrderDomain(orderId, tabId, 12,
                OrderDomain.Status.DRAFT, now.toInstant(), null, null, null, List.of(line), price)));
        return session;
    }
}
