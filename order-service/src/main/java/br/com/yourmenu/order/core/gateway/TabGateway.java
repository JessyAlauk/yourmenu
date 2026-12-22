package br.com.yourmenu.order.core.gateway;

import br.com.yourmenu.order.core.domain.TabDomain;
import java.util.Optional;
import java.util.UUID;

public interface TabGateway {
    Optional<TabDomain> findById(UUID scope, UUID tabId);
}
