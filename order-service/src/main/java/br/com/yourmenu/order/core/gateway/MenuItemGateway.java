package br.com.yourmenu.order.core.gateway;

import br.com.yourmenu.order.core.domain.MenuItemDomain;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface MenuItemGateway {
    List<MenuItemDomain> findAll(UUID scope, boolean publishedOnly);
    List<MenuItemDomain> findAvailable(UUID scope, Collection<UUID> menuItemIds);
    MenuItemDomain create(UUID scope, MenuItemDomain product);
    MenuItemDomain patch(UUID scope, UUID id, String name, Boolean alcoholic, BigDecimal unitPrice, Boolean available);
}
