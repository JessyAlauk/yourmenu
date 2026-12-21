package br.com.yourmenu.customer.core.usecase;

import br.com.yourmenu.customer.core.domain.CustomerDomain;
import br.com.yourmenu.customer.core.exception.CustomerAlreadyExistsException;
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

class InsertCustomerUseCaseTest {

    private final CustomerGateway gateway = mock(CustomerGateway.class);
    private final InsertCustomerUseCase useCase = new InsertCustomerUseCase(gateway);

    private final CustomerDomain customer = new CustomerDomain(
            UUID.fromString("4ac255ad-8a90-4e91-889d-5852c77492d8"),
            "Ana", "Silva", "+5511987654321", LocalDate.of(1990, 5, 12));

    @Test
    void shouldInsertCustomerWhenSuccessful() {
        var request = new CustomerDomain(null, customer.firstName(), customer.lastName(),
                customer.phone(), customer.dateOfBirth());
        when(gateway.existsByPhone(request.phone())).thenReturn(false);
        when(gateway.save(request)).thenReturn(customer);

        assertEquals(customer, useCase.execute(request));
        verify(gateway).existsByPhone(request.phone());
        verify(gateway).save(request);
    }

    @Test
    void shouldRejectDuplicatePhoneWithoutSaving() {
        when(gateway.existsByPhone(customer.phone())).thenReturn(true);

        assertThrows(CustomerAlreadyExistsException.class, () -> useCase.execute(customer));
        verify(gateway, never()).save(any());
    }
}
