package br.com.yourmenu.order.dataprovider.database.mapper;

import br.com.yourmenu.order.core.domain.OrderDomain;
import br.com.yourmenu.order.core.domain.TabDomain;
import br.com.yourmenu.order.dataprovider.database.entity.TabEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TabEntityMapper {
    public TabDomain toTabDomain(TabEntity tab, List<OrderDomain> orders) {
        return new TabDomain(tab.tabId(), tab.occupancyId(), tab.tabNumber(), tab.closedTotal(), tab.tableNumber(), tab.createdAt(), orders);
    }
}
