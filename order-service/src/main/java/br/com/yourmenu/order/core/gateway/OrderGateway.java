package br.com.yourmenu.order.core.gateway;

import br.com.yourmenu.order.core.domain.OrderDomain;
import br.com.yourmenu.order.core.domain.OrderItemDomain;
import br.com.yourmenu.order.core.domain.OrderSubmittedDomain;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderGateway {
    OrderDomain insert(UUID tabId, List<OrderItemDomain> lines, Instant now);
    Optional<OrderDomain> findById(UUID orderId);
    OrderDomain submit(UUID orderId, Instant now);
    void receive(OrderSubmittedDomain event, Instant now);
    List<OrderDomain> findAllKitchenOrders();
    OrderDomain updateItemStatus(UUID orderId, UUID orderItemId, OrderItemDomain.Status status, Instant now);
}
