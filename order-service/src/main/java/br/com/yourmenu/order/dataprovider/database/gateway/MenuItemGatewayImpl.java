package br.com.yourmenu.order.dataprovider.database.gateway;

import br.com.yourmenu.order.core.domain.MenuItemDomain;
import br.com.yourmenu.order.core.gateway.MenuItemGateway;
import br.com.yourmenu.order.dataprovider.database.mapper.MenuItemEntityMapper;
import br.com.yourmenu.order.dataprovider.database.repository.MenuItemRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public class MenuItemGatewayImpl implements MenuItemGateway {
    private final MenuItemRepository items;
    private final MenuItemEntityMapper mapper;

    public MenuItemGatewayImpl(MenuItemRepository items, MenuItemEntityMapper mapper) {
        this.items = items;
        this.mapper = mapper;
    }

    @Override
    public List<MenuItemDomain> findAll() {
        return items.findAllByOrderByNameAscMenuItemIdAsc().stream().map(mapper::toMenuItemDomain).toList();
    }

    @Override
    public List<MenuItemDomain> findAllById(Collection<UUID> menuItemIds) {
        return items.findAllById(menuItemIds).stream().map(mapper::toMenuItemDomain).toList();
    }
}
