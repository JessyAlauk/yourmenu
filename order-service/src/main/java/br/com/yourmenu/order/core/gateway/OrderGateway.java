package br.com.yourmenu.order.core.gateway;

import br.com.yourmenu.order.core.domain.OrderDomain;
import br.com.yourmenu.order.core.domain.OrderItemDomain;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderGateway {
    OrderDomain insert(UUID scope, UUID tabId, List<OrderItemDomain> lines, Instant now);
    Optional<OrderDomain> findById(UUID scope, UUID orderId);
    OrderDomain submit(UUID scope, UUID orderId, Instant now);
    void apply(br.com.yourmenu.order.core.domain.KitchenProgressDomain progress);
}
