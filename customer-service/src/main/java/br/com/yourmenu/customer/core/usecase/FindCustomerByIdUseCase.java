package br.com.yourmenu.customer.core.usecase;

import br.com.yourmenu.customer.core.domain.CustomerDomain;
import br.com.yourmenu.customer.core.exception.CustomerNotFoundException;
import br.com.yourmenu.customer.core.gateway.CustomerGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class FindCustomerByIdUseCase {
    private static final Logger LOG = LoggerFactory.getLogger(FindCustomerByFirstNameUseCase.class);

    private final CustomerGateway customerGateway;

    public FindCustomerByIdUseCase(CustomerGateway customerGateway) {
        this.customerGateway = customerGateway;
    }

    public CustomerDomain execute(UUID id){
        var customer = customerGateway.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));

        LOG.info("m=execute, customerId={}, msg='Read successfully.'", id);
        return customer;
    }
}
