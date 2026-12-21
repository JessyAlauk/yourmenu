package br.com.yourmenu.customer.core.usecase;

import br.com.yourmenu.customer.core.exception.CustomerNotFoundException;
import br.com.yourmenu.customer.core.gateway.CustomerGateway;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class DeleteCustomerUseCaseTest {

    private final CustomerGateway gateway = mock(CustomerGateway.class);
    private final DeleteCustomerUseCase useCase = new DeleteCustomerUseCase(gateway);

    private final UUID customerId = UUID.fromString("4ac255ad-8a90-4e91-889d-5852c77492d8");

    @Test
    void shouldDeleteCustomerById() {
        useCase.execute(customerId);

        verify(gateway).deleteCustomer(customerId);
    }

    @Test
    void shouldPropagateMissingCustomer() {
        var missing = new CustomerNotFoundException(customerId);
        doThrow(missing).when(gateway).deleteCustomer(customerId);

        assertEquals(missing, assertThrows(CustomerNotFoundException.class, () -> useCase.execute(customerId)));
    }
}
