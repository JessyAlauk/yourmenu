package br.com.yourmenu.customer.core.usecase;

import br.com.yourmenu.customer.core.exception.CustomerAlreadyExistsException;
import br.com.yourmenu.customer.core.gateway.CustomerGateway;
import br.com.yourmenu.customer.core.domain.CustomerDomain;
import br.com.yourmenu.customer.core.gateway.PhoneNormalizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class InsertCustomerUseCase {
    private static final Logger LOG = LoggerFactory.getLogger(InsertCustomerUseCase.class);

    private final CustomerGateway customerGateway;

    public InsertCustomerUseCase(CustomerGateway customerGateway) {
        this.customerGateway = customerGateway;
    }

    public CustomerDomain execute(CustomerDomain customerDomain){

        if (customerGateway.existsByPhone(customerDomain.phone())) {
            throw new CustomerAlreadyExistsException();
        }

        var customer = customerGateway.save(customerDomain);

        LOG.info("m=execute, customerId={}, msg='Created successfully.'", customer.customerId());
        return customer;
    }
}
