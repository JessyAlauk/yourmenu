package com.br.yourmenu.core.usecase;

import com.br.yourmenu.core.exception.CustomerAlreadyExistsException;
import com.br.yourmenu.core.gateway.CustomerGateway;
import com.br.yourmenu.core.domain.CustomerDomain;
import com.br.yourmenu.core.gateway.PhoneNormalizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class InsertCustomerUseCase {
    private static final Logger LOG = LoggerFactory.getLogger(InsertCustomerUseCase.class);

    private final CustomerGateway customerGateway;

    private final PhoneNormalizer phoneNormalizer;

    public InsertCustomerUseCase(CustomerGateway customerGateway, PhoneNormalizer phoneNormalizer) {
        this.customerGateway = customerGateway;
        this.phoneNormalizer = phoneNormalizer;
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
