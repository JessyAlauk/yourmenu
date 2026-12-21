package br.com.yourmenu.order.core.gateway;

import br.com.yourmenu.order.core.domain.TabDomain;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface TabGateway {
    TabDomain insert(UUID customerId, int tableNumber, Instant now);
    Optional<TabDomain> findById(UUID tabId);
    boolean existsById(UUID tabId);
    UUID findCustomerId(UUID tabId);
}
