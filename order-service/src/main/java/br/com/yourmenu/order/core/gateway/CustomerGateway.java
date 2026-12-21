package br.com.yourmenu.order.core.gateway;

import br.com.yourmenu.order.core.domain.CustomerDomain;
import java.util.Optional;
import java.util.UUID;

public interface CustomerGateway {
    Optional<CustomerDomain> findById(UUID customerId);
}
