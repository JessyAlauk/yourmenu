package br.com.yourmenu.customer.core.usecase;

import br.com.yourmenu.customer.core.domain.CustomerDomain;
import br.com.yourmenu.customer.core.exception.CustomerAlreadyExistsException;
import br.com.yourmenu.customer.core.gateway.CustomerGateway;
import br.com.yourmenu.customer.core.gateway.PhoneNormalizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class UpdateCustomerUseCase {
    private static final Logger LOG = LoggerFactory.getLogger(UpdateCustomerUseCase.class);

    private final CustomerGateway customerGateway;

    public UpdateCustomerUseCase(
            CustomerGateway customerGateway
    ) {
        this.customerGateway = customerGateway;
    }

    public CustomerDomain execute(CustomerDomain customerDomain) {

        if (customerGateway.existsByPhoneAndCustomerIdNot(
                customerDomain.phone(),
                customerDomain.customerId()
        )) {
            throw new CustomerAlreadyExistsException();
        }

        var customer = customerGateway.updateCustomer(customerDomain);

        LOG.info(
                "m=execute, customerId={}, msg='Updated successfully.'",
                customer.customerId()
        );

        return customer;
    }
}