package com.br.yourmenu.core.usecase;

import com.br.yourmenu.core.domain.CustomerDomain;
import com.br.yourmenu.core.gateway.CustomerGateway;
import net.datafaker.Faker;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
        FindCustomerByIdUseCase.class
})
class FindCustomerByIdUseCaseTest {

    @MockitoBean
    private CustomerGateway customerGateway;

    @Autowired
    private FindCustomerByIdUseCase findCustomerByIdUseCase;

    private static final Faker FAKER = new Faker(Locale.of("pt-BR"));

    private CustomerDomain customer = new CustomerDomain(UUID.randomUUID(), FAKER.name().firstName(),
            FAKER.name().lastName(),
            FAKER.numerify("+55119########"),
            FAKER.timeAndDate().birthday());

    @Test
    void shouldFindCustomerById() {
        when(customerGateway.findById(any())).thenReturn(Optional.ofNullable(customer));
        var result = findCustomerByIdUseCase.execute(customer.customerId());
        assertNotNull(result);
        assertEquals(result, customer);
    }
}