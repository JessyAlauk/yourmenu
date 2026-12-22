package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore.FinancialTab;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore.Payment;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExternalPaymentServiceTest {
    private final UUID scope = UUID.randomUUID();
    private final UUID tab = UUID.randomUUID();
    private final OffsetDateTime now = OffsetDateTime.parse("2026-06-04T12:00:00Z");
    private final BigDecimal total = new BigDecimal("12.34");
    private final TemporaryServiceStore store = mock(TemporaryServiceStore.class);
    private final ExternalPaymentService service = new ExternalPaymentService(store,
            Clock.fixed(now.toInstant(), ZoneOffset.UTC));

    @Test
    void settlesOnceUsingTheFrozenTotalAndOriginalAdministrator() {
        var receipt = new Payment(total, now, "operator");
        when(store.findFinancialTab(scope, 57L, true)).thenReturn(Optional.of(new FinancialTab(tab, 57, 12, now, total)));
        when(store.findPayment(scope, tab)).thenReturn(Optional.empty(), Optional.of(receipt));
        assertEquals(receipt, service.settle(scope, 57, "operator").payment());
        assertEquals(receipt, service.settle(scope, 57, "other").payment());
        verify(store).recordPayment(scope, tab, total, now, "operator");
        verify(store, never()).recordPayment(eq(scope), eq(tab), any(), any(), eq("other"));
    }

    @Test
    void rejectsUnknownTabsAndLegacyTabsWithNoKnownTotal() {
        assertEquals(OrderException.Code.TAB_NOT_FOUND,
                assertThrows(OrderException.class, () -> service.find(scope, 57)).code());
        when(store.findFinancialTab(scope, 57L, true)).thenReturn(Optional.of(new FinancialTab(tab, 57, 12, now, null)));
        assertEquals(OrderException.Code.TOTAL_UNAVAILABLE,
                assertThrows(OrderException.class, () -> service.settle(scope, 57, "operator")).code());
        verify(store, never()).recordPayment(any(), any(), any(), any(), any());
    }
}
