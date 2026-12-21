package br.com.yourmenu.customer.dataprovider.database.gateway;

import br.com.yourmenu.customer.core.domain.CustomerDomain;
import br.com.yourmenu.customer.core.exception.CustomerNotFoundException;
import br.com.yourmenu.customer.core.gateway.CustomerGateway;
import br.com.yourmenu.customer.dataprovider.database.mapper.CustomerEntityMapper;
import br.com.yourmenu.customer.dataprovider.database.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Component
public class CustomerGatewayImpl implements CustomerGateway {
    private static final Logger LOG = LoggerFactory.getLogger(CustomerGatewayImpl.class);

    private final CustomerRepository customerRepository;

    public CustomerGatewayImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public CustomerDomain save(CustomerDomain domain) {

        if (Objects.isNull(domain)) {
            throw new IllegalArgumentException("Oops!, param domain cannot be null");
        }

        var customer = CustomerEntityMapper.toCustomerEntity(domain);
        var customerEntity = customerRepository.save(customer);
        return CustomerEntityMapper.toCustomerDomain(customerEntity);
    }

    @Override
    public List<CustomerDomain> findAll() {
        return customerRepository.findAll()
                .stream()
                .map(CustomerEntityMapper::toCustomerDomain)
                .toList();
    }

    @Override
    public Optional<CustomerDomain> findById(UUID id) {
        return customerRepository.findById(id)
                .map(CustomerEntityMapper::toCustomerDomain);
    }

    @Override
    public List<CustomerDomain> findByFirstName(String firstName) {
        return customerRepository.findByFirstNameContainingIgnoreCase(firstName)
                .stream()
                .map(CustomerEntityMapper::toCustomerDomain)
                .toList();
    }

    @Override
    public CustomerDomain updateCustomer(CustomerDomain customerDomain) {
        var customer = findById(customerDomain.customerId())
                .orElseThrow(() -> new CustomerNotFoundException(customerDomain.customerId()));
        return save(customer.update(customerDomain));
    }

    @Override
    public void deleteCustomer(UUID id) {
        var customer = findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
        var customerEntity = CustomerEntityMapper.toCustomerEntity(customer);
        customerRepository.delete(customerEntity);
    }

    @Override
    public boolean existsByPhone(String phone) {
        return customerRepository.existsByPhone(phone);
    }

    @Override
    public boolean existsByPhoneAndCustomerIdNot(
            String phone,
            UUID customerId
    ) {
        return customerRepository
                .existsByPhoneAndCustomerIdNot(phone, customerId);
    }
}
