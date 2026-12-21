package br.com.yourmenu.customer.dataprovider.database.repository;

import br.com.yourmenu.customer.dataprovider.database.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CustomerRepository extends JpaRepository<CustomerEntity, UUID> {

    List<CustomerEntity> findByFirstNameContainingIgnoreCase(String firstName);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndCustomerIdNot(
            String phone,
            UUID customerId
    );
}
