package br.com.yourmenu.order.dataprovider.database.mapper;

import br.com.yourmenu.order.core.domain.OrderDomain;
import br.com.yourmenu.order.core.domain.OrderItemDomain;
import br.com.yourmenu.order.dataprovider.database.entity.OrderEntity;
import br.com.yourmenu.order.dataprovider.database.entity.OrderItemEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderEntityMapper {
    public OrderDomain toOrderDomain(OrderEntity order, int tableNumber, List<OrderItemEntity> items) {
        return new OrderDomain(order.orderId(), order.tabId(), tableNumber, order.status(),
                order.createdAt(), order.queuedAt(), order.kitchenReceivedAt(), order.closedAt(),
                items.stream().map(this::toOrderItemDomain).toList(), order.total());
    }

    public OrderItemDomain toOrderItemDomain(OrderItemEntity item) {
        return new OrderItemDomain(item.orderItemId(), item.menuItemId(), item.name(), item.alcoholic(),
                item.quantity(), item.status(), item.preparingAt(), item.preparedAt(), item.deliveredAt(), item.unitPrice(), item.description());
    }
}
