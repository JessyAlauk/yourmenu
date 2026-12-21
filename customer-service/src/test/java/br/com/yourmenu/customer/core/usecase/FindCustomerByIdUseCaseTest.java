package br.com.yourmenu.customer.core.usecase;

import br.com.yourmenu.customer.core.domain.CustomerDomain;
import br.com.yourmenu.customer.core.exception.CustomerNotFoundException;
import br.com.yourmenu.customer.core.gateway.CustomerGateway;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FindCustomerByIdUseCaseTest {

    private final CustomerGateway gateway = mock(CustomerGateway.class);
    private final FindCustomerByIdUseCase useCase = new FindCustomerByIdUseCase(gateway);

    private final CustomerDomain customer = new CustomerDomain(
            UUID.fromString("4ac255ad-8a90-4e91-889d-5852c77492d8"),
            "Ana", "Silva", "+5511987654321", LocalDate.of(1990, 5, 12));

    @Test
    void shouldFindCustomerById() {
        when(gateway.findById(customer.customerId())).thenReturn(Optional.of(customer));

        assertEquals(customer, useCase.execute(customer.customerId()));
        verify(gateway).findById(customer.customerId());
    }

    @Test
    void shouldRejectUnknownCustomerId() {
        when(gateway.findById(customer.customerId())).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> useCase.execute(customer.customerId()));
        verify(gateway).findById(customer.customerId());
    }
}
