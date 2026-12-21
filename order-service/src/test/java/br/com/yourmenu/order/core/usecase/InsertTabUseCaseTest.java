package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.CustomerDomain;
import br.com.yourmenu.order.core.domain.TabDomain;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.core.gateway.CustomerGateway;
import br.com.yourmenu.order.core.gateway.TabGateway;
import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static br.com.yourmenu.order.core.exception.OrderException.Code.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InsertTabUseCaseTest {
    private final UUID customerId = UUID.randomUUID();
    private final Instant now = Instant.parse("2026-06-04T12:00:00Z");
    private final CustomerGateway customers = mock(CustomerGateway.class);
    private final TabGateway tabs = mock(TabGateway.class);
    private final InsertTabUseCase useCase = new InsertTabUseCase(customers, tabs, Clock.fixed(now, ZoneOffset.UTC));

    @Test
    void insertsTabAfterValidatingCustomer() {
        var tab = new TabDomain(UUID.randomUUID(), customerId, 12, now, List.of());
        when(customers.findById(customerId)).thenReturn(Optional.of(new CustomerDomain(customerId, null)));
        when(tabs.insert(customerId, 12, now)).thenReturn(tab);
        assertEquals(tab, useCase.execute(customerId, 12));
        var ordered = inOrder(customers, tabs);
        ordered.verify(customers).findById(customerId);
        ordered.verify(tabs).insert(customerId, 12, now);
    }

    @Test
    void doesNotInsertTabWhenCustomerIsMissing() {
        when(customers.findById(customerId)).thenReturn(Optional.empty());
        assertEquals(CUSTOMER_NOT_FOUND,
                assertThrows(OrderException.class, () -> useCase.execute(customerId, 12)).code());
        verifyNoInteractions(tabs);
    }

    @Test
    void distinguishesCustomerServiceFailureAndDoesNotInsert() {
        when(customers.findById(customerId)).thenThrow(new OrderException(CUSTOMER_SERVICE_UNAVAILABLE, "Unavailable"));
        assertEquals(CUSTOMER_SERVICE_UNAVAILABLE,
                assertThrows(OrderException.class, () -> useCase.execute(customerId, 12)).code());
        verifyNoInteractions(tabs);
    }
}
