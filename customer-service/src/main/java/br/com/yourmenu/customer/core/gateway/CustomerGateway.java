package br.com.yourmenu.customer.core.gateway;

import br.com.yourmenu.customer.core.domain.CustomerDomain;
import br.com.yourmenu.customer.entrypoint.controller.dto.mapper.CustomerMapper;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerGateway {

    CustomerDomain save(CustomerDomain customerDomain);

    List<CustomerDomain> findAll();

    Optional<CustomerDomain> findById(UUID id);

    List<CustomerDomain> findByFirstName(String firstName);

    CustomerDomain updateCustomer(CustomerDomain customerDomain);

    void deleteCustomer(UUID id);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndCustomerIdNot(
            String phone,
            UUID customerId
    );

}
