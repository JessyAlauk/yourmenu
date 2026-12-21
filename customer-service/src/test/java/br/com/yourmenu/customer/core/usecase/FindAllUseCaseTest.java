package br.com.yourmenu.customer.core.usecase;

import br.com.yourmenu.customer.core.domain.CustomerDomain;
import br.com.yourmenu.customer.core.gateway.CustomerGateway;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FindAllUseCaseTest {

    private final CustomerGateway gateway = mock(CustomerGateway.class);
    private final FindAllUseCase useCase = new FindAllUseCase(gateway);

    private final CustomerDomain customer = new CustomerDomain(
            UUID.fromString("4ac255ad-8a90-4e91-889d-5852c77492d8"),
            "Ana", "Silva", "+5511987654321", LocalDate.of(1990, 5, 12));

    @Test
    void shouldReturnAllCustomers() {
        var customers = List.of(customer);
        when(gateway.findAll()).thenReturn(customers);

        assertEquals(customers, useCase.execute());
        verify(gateway).findAll();
    }

    @Test
    void shouldReturnEmptyList() {
        when(gateway.findAll()).thenReturn(List.of());

        assertEquals(List.of(), useCase.execute());
        verify(gateway).findAll();
    }
}
