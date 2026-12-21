package br.com.yourmenu.customer.dataprovider.database.gateway;

import br.com.yourmenu.customer.core.domain.CustomerDomain;
import br.com.yourmenu.customer.core.exception.CustomerNotFoundException;
import br.com.yourmenu.customer.dataprovider.database.entity.CustomerEntity;
import br.com.yourmenu.customer.dataprovider.database.repository.CustomerRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CustomerGatewayImplTest {

    private static final UUID ID = UUID.fromString("4ac255ad-8a90-4e91-889d-5852c77492d8");
    private static final String FIRST_NAME = "Astolfo";
    private static final String LAST_NAME = "Pereira";
    private static final String PHONE = "+5511912347890";
    private static final LocalDate DATE_OF_BIRTH = LocalDate.of(2005, 8, 8);

    private final CustomerRepository repository = mock(CustomerRepository.class);
    private final CustomerGatewayImpl gateway = new CustomerGatewayImpl(repository);

    @Test
    void shouldSaveNewCustomer() {
        var input = new CustomerDomain(null, FIRST_NAME, LAST_NAME, PHONE, DATE_OF_BIRTH);
        when(repository.save(any(CustomerEntity.class))).thenAnswer(invocation -> {
            CustomerEntity entity = invocation.getArgument(0);
            assertNull(entity.getCustomerId());
            assertEquals(FIRST_NAME, entity.getFirstName());
            assertEquals(LAST_NAME, entity.getLastName());
            assertEquals(PHONE, entity.getPhone());
            assertEquals(DATE_OF_BIRTH, entity.getDateOfBirth());
            return new CustomerEntity(ID, FIRST_NAME, LAST_NAME, PHONE, DATE_OF_BIRTH);
        });

        assertEquals(new CustomerDomain(ID, FIRST_NAME, LAST_NAME, PHONE, DATE_OF_BIRTH), gateway.save(input));
    }

    @Test
    void shouldRejectNullCustomerBeforeSaving() {
        assertThrows(IllegalArgumentException.class, () -> gateway.save(null));
        verifyNoInteractions(repository);
    }

    @Test
    void shouldReturnCustomerWhenFindByName() {
        when(repository.findByFirstNameContainingIgnoreCase(FIRST_NAME))
                .thenReturn(List.of(existingCustomer()));

        assertEquals(List.of(new CustomerDomain(ID, FIRST_NAME, LAST_NAME, PHONE, DATE_OF_BIRTH)),
                gateway.findByFirstName(FIRST_NAME));
    }

    @Test
    void shouldReturnEmptyWhenNoCustomerMatchesName() {
        when(repository.findByFirstNameContainingIgnoreCase(FIRST_NAME)).thenReturn(List.of());

        assertEquals(List.of(), gateway.findByFirstName(FIRST_NAME));
    }

    @Test
    void shouldPreserveOmittedFieldsWhenUpdating() {
        var patch = new CustomerDomain(ID, "Otávio", null, null, null);
        when(repository.findById(ID)).thenReturn(Optional.of(existingCustomer()));
        when(repository.save(any(CustomerEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals(new CustomerDomain(ID, "Otávio", LAST_NAME, PHONE, DATE_OF_BIRTH),
                gateway.updateCustomer(patch));
        verify(repository).save(any(CustomerEntity.class));
    }

    @Test
    void shouldRejectUpdateForUnknownCustomerWithoutSaving() {
        var patch = new CustomerDomain(ID, "Otávio", null, null, null);
        when(repository.findById(ID)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> gateway.updateCustomer(patch));
        verify(repository, never()).save(any(CustomerEntity.class));
    }

    @Test
    void shouldRejectDeleteForUnknownCustomerWithoutDeleting() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> gateway.deleteCustomer(ID));
        verify(repository, never()).delete(any(CustomerEntity.class));
    }

    private CustomerEntity existingCustomer() {
        return new CustomerEntity(ID, FIRST_NAME, LAST_NAME, PHONE, DATE_OF_BIRTH);
    }
}
