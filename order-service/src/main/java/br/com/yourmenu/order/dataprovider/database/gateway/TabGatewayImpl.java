package br.com.yourmenu.order.dataprovider.database.gateway;

import br.com.yourmenu.order.core.domain.TabDomain;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.core.gateway.TabGateway;
import br.com.yourmenu.order.dataprovider.database.entity.TabEntity;
import br.com.yourmenu.order.dataprovider.database.mapper.OrderEntityMapper;
import br.com.yourmenu.order.dataprovider.database.mapper.TabEntityMapper;
import br.com.yourmenu.order.dataprovider.database.repository.OrderItemRepository;
import br.com.yourmenu.order.dataprovider.database.repository.OrderRepository;
import br.com.yourmenu.order.dataprovider.database.repository.TabRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static br.com.yourmenu.order.core.exception.OrderException.Code.TAB_NOT_FOUND;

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
    @Transactional
    public TabDomain insert(UUID customerId, int tableNumber, Instant now) {
        var tab = tabs.save(new TabEntity(UUID.randomUUID(), customerId, tableNumber, now));
        return tabMapper.toTabDomain(tab, List.of());
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Optional<TabDomain> findById(UUID tabId) {
        return tabs.findById(tabId).map(tab -> tabMapper.toTabDomain(tab,
                orders.findAllByTabIdOrderByCreatedAtAscOrderIdAsc(tabId).stream()
                        .map(order -> orderMapper.toOrderDomain(order, tab.tableNumber(),
                                items.findAllByOrderIdOrderByPositionAsc(order.orderId())))
                        .toList()));
    }

    @Override
    public boolean existsById(UUID tabId) {
        return tabs.existsById(tabId);
    }

    @Override
    public UUID findCustomerId(UUID tabId) {
        return tabs.findCustomerId(tabId).orElseThrow(() -> new OrderException(TAB_NOT_FOUND, "The tab was not found"));
    }
}
