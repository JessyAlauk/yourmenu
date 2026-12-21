package br.com.yourmenu.customer.core.usecase;

import br.com.yourmenu.customer.core.domain.CustomerDomain;
import br.com.yourmenu.customer.core.exception.CustomerAlreadyExistsException;
import br.com.yourmenu.customer.core.exception.CustomerNotFoundException;
import br.com.yourmenu.customer.core.gateway.CustomerGateway;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UpdateCustomerUseCaseTest {

    private final CustomerGateway gateway = mock(CustomerGateway.class);
    private final UpdateCustomerUseCase useCase = new UpdateCustomerUseCase(gateway);

    private final CustomerDomain customer = new CustomerDomain(
            UUID.fromString("4ac255ad-8a90-4e91-889d-5852c77492d8"),
            "Ana", "Silva", "+5511987654321", LocalDate.of(1990, 5, 12));

    @Test
    void shouldUpdateCustomerWithAvailablePhone() {
        var patch = new CustomerDomain(customer.customerId(), null, null, customer.phone(), null);
        when(gateway.updateCustomer(patch)).thenReturn(customer);

        assertEquals(customer, useCase.execute(patch));
        verify(gateway).existsByPhoneAndCustomerIdNot(customer.phone(), customer.customerId());
        verify(gateway).updateCustomer(patch);
    }

    @Test
    void shouldUpdateCustomerWithOmittedPhone() {
        var patch = new CustomerDomain(customer.customerId(), customer.firstName(), null, null, null);
        when(gateway.updateCustomer(patch)).thenReturn(customer);

        assertEquals(customer, useCase.execute(patch));
        verify(gateway).updateCustomer(patch);
    }

    @Test
    void shouldRejectPhoneAssignedToAnotherCustomer() {
        when(gateway.existsByPhoneAndCustomerIdNot(customer.phone(), customer.customerId())).thenReturn(true);

        assertThrows(CustomerAlreadyExistsException.class, () -> useCase.execute(customer));
        verify(gateway, never()).updateCustomer(any());
    }

    @Test
    void shouldPropagateMissingCustomer() {
        var missing = new CustomerNotFoundException(customer.customerId());
        when(gateway.updateCustomer(customer)).thenThrow(missing);

        assertEquals(missing, assertThrows(CustomerNotFoundException.class, () -> useCase.execute(customer)));
    }
}
