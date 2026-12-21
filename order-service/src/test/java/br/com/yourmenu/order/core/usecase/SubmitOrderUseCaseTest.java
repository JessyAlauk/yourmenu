package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.*;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.core.gateway.*;
import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static br.com.yourmenu.order.core.domain.OrderDomain.Status.*;
import static br.com.yourmenu.order.core.exception.OrderException.Code.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SubmitOrderUseCaseTest {
    private final UUID orderId = UUID.randomUUID();
    private final UUID tabId = UUID.randomUUID();
    private final UUID customerId = UUID.randomUUID();
    private final Instant now = Instant.parse("2026-06-04T12:00:00Z");
    private final Clock clock = Clock.fixed(now, ZoneOffset.UTC);
    private final OrderGateway orders = mock(OrderGateway.class);
    private final TabGateway tabs = mock(TabGateway.class);
    private final CustomerGateway customers = mock(CustomerGateway.class);
    private final SubmitOrderUseCase useCase = new SubmitOrderUseCase(orders, tabs, customers,
            new AlcoholAgePolicy(clock), clock);

    @Test
    void rejectsAnUnderageCustomerWithoutSubmitting() {
        alcoholicDraft();
        when(customers.findById(customerId)).thenReturn(Optional.of(
                new CustomerDomain(customerId, LocalDate.parse("2008-06-05"))));
        assertEquals(AGE_REQUIREMENT_NOT_MET,
                assertThrows(OrderException.class, () -> useCase.execute(orderId)).code());
        verify(orders, never()).submit(any(), any());
    }

    @Test
    void rejectsUnavailableOrMissingCustomerWithoutSubmitting() {
        alcoholicDraft();
        when(customers.findById(customerId))
                .thenThrow(new OrderException(CUSTOMER_SERVICE_UNAVAILABLE, "Unavailable"))
                .thenReturn(Optional.empty());
        assertEquals(CUSTOMER_SERVICE_UNAVAILABLE,
                assertThrows(OrderException.class, () -> useCase.execute(orderId)).code());
        assertEquals(CUSTOMER_AGE_UNVERIFIED,
                assertThrows(OrderException.class, () -> useCase.execute(orderId)).code());
        verify(orders, never()).submit(any(), any());
    }

    @Test
    void submitsEligibleAlcoholicOrder() {
        alcoholicDraft();
        when(customers.findById(customerId)).thenReturn(Optional.of(
                new CustomerDomain(customerId, LocalDate.parse("2008-06-04"))));
        var queued = order(QUEUED, true);
        when(orders.submit(orderId, now)).thenReturn(queued);
        assertEquals(queued, useCase.execute(orderId));
        verify(orders).submit(orderId, now);
    }

    @Test
    void nonAlcoholicOrderDoesNotRequireAgeLookup() {
        when(orders.findById(orderId)).thenReturn(Optional.of(order(DRAFT, false)));
        var queued = order(QUEUED, false);
        when(orders.submit(orderId, now)).thenReturn(queued);
        assertEquals(queued, useCase.execute(orderId));
        verifyNoInteractions(tabs, customers);
    }

    @Test
    void repeatsAnAcceptedSubmissionWithoutEnqueuingOrRecheckingAge() {
        var queued = order(QUEUED, true);
        when(orders.findById(orderId)).thenReturn(Optional.of(queued));
        assertEquals(queued, useCase.execute(orderId));
        verify(orders, never()).submit(any(), any());
        verifyNoInteractions(tabs, customers);
    }

    private void alcoholicDraft() {
        when(orders.findById(orderId)).thenReturn(Optional.of(order(DRAFT, true)));
        when(tabs.findCustomerId(tabId)).thenReturn(customerId);
    }

    private OrderDomain order(OrderDomain.Status status, boolean alcoholic) {
        var line = new OrderItemDomain(UUID.randomUUID(), UUID.randomUUID(), "Product", alcoholic, 1,
                OrderItemDomain.Status.PENDING, null, null, null);
        return new OrderDomain(orderId, tabId, 12, status, now, status == QUEUED ? now : null, null, null, List.of(line));
    }
}
