package br.com.yourmenu.customer.core.domain;

import java.time.LocalDate;
import java.util.UUID;

import static org.apache.commons.lang3.ObjectUtils.getIfNull;

public record CustomerDomain(UUID customerId,
                             String firstName,
                             String lastName,
                             String phone,
                             LocalDate dateOfBirth) {


    public CustomerDomain update(CustomerDomain customer) {

        return new CustomerDomain(
                getIfNull(customer.customerId(), this.customerId),
                getIfNull(customer.firstName(), this.firstName),
                getIfNull(customer.lastName(), this.lastName),
                getIfNull(customer.phone(), this.phone),
                getIfNull(customer.dateOfBirth(), this.dateOfBirth)
        );
    }

}
