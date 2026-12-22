package br.com.yourmenu.order.dataprovider.database.gateway;

import br.com.yourmenu.order.core.domain.TabDomain;
import br.com.yourmenu.order.core.gateway.TabGateway;
import br.com.yourmenu.order.dataprovider.database.mapper.OrderEntityMapper;
import br.com.yourmenu.order.dataprovider.database.mapper.TabEntityMapper;
import br.com.yourmenu.order.dataprovider.database.repository.OrderItemRepository;
import br.com.yourmenu.order.dataprovider.database.repository.OrderRepository;
import br.com.yourmenu.order.dataprovider.database.repository.TabRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;


@Repository
public class TabGatewayImpl implements TabGateway {
    private final TabRepository tabs;
    private final OrderRepository orders;
    private final OrderItemRepository items;
    private final TabEntityMapper tabMapper;
    private final OrderEntityMapper orderMapper;

    public TabGatewayImpl(TabRepository tabs, OrderRepository orders, OrderItemRepository items,
                          TabEntityMapper tabMapper, OrderEntityMapper orderMapper) {
        this.tabs = tabs;
        this.orders = orders;
        this.items = items;
        this.tabMapper = tabMapper;
        this.orderMapper = orderMapper;
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Optional<TabDomain> findById(UUID scope, UUID tabId) {
        return tabs.findScoped(scope, tabId).map(tab -> tabMapper.toTabDomain(tab,
                orders.findAllByTabIdOrderByCreatedAtAscOrderIdAsc(tabId).stream()
                        .map(order -> orderMapper.toOrderDomain(order, tab.tableNumber(),
                                items.findAllByOrderIdOrderByPositionAsc(order.orderId())))
                        .toList()));
    }

}
