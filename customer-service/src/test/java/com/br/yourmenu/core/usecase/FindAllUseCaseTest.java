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

import java.util.List;
import java.util.Locale;

import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
        FindAllUseCase.class
})
class FindAllUseCaseTest {

    @MockitoBean
    private CustomerGateway customerGateway;

    @Autowired
    private FindAllUseCase findAllUseCase;

    private static final Faker FAKER = new Faker(Locale.of("pt-BR"));

    private CustomerDomain customer = new CustomerDomain(null, FAKER.name().firstName(),
            FAKER.name().lastName(),
            FAKER.numerify("+55119########"),
            FAKER.timeAndDate().birthday());

    private List<CustomerDomain> customers = List.of(customer, customer, customer, customer, customer);

    @Test
    void shouldReturnAllCustomers() {
        when(customerGateway.findAll()).thenReturn(customers);
        assertNotNull(findAllUseCase.execute());
    }

}