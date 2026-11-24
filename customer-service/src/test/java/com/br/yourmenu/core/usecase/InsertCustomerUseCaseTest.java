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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(
        classes = {
                InsertCustomerUseCase.class
        }
)
class InsertCustomerUseCaseTest {

    @MockitoBean
    private CustomerGateway customerGateway;

    @Autowired
    private InsertCustomerUseCase insertCustomerUseCase;

    private static final Faker FAKER = new Faker(Locale.of("pt-BR"));

    private static final CustomerDomain CUSTOMER_SUCCESS = new CustomerDomain(null, FAKER.name().firstName(),
            FAKER.name().lastName(),
            FAKER.numerify("+55119########"),
            FAKER.timeAndDate().birthday());

    @Test
    void shouldInsertCustomerWhenSuccessful() {
        when(customerGateway.save(any(CustomerDomain.class))).thenReturn(CUSTOMER_SUCCESS);
        var customer = insertCustomerUseCase.execute(CUSTOMER_SUCCESS);

        assertNotNull(customer);
        assertEquals(customer, CUSTOMER_SUCCESS);
    }

}