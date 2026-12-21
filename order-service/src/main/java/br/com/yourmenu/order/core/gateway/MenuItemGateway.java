package br.com.yourmenu.order.core.gateway;

import br.com.yourmenu.order.core.domain.MenuItemDomain;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface MenuItemGateway {
    List<MenuItemDomain> findAll();
    List<MenuItemDomain> findAllById(Collection<UUID> menuItemIds);
}
