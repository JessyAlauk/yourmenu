package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.MenuItemDomain;
import br.com.yourmenu.order.core.gateway.MenuItemGateway;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Component
public class FindAllMenuItemsUseCase {
    private final MenuItemGateway gateway;

    public FindAllMenuItemsUseCase(MenuItemGateway gateway) {
        this.gateway = gateway;
    }

    public List<MenuItemDomain> execute(UUID scope, boolean publishedOnly) {
        return gateway.findAll(scope, publishedOnly);
    }

    public MenuItemDomain create(UUID scope, MenuItemDomain product) {
        return gateway.create(scope, product);
    }

    public MenuItemDomain patch(UUID scope, UUID id, String name, Boolean alcoholic, BigDecimal price, Boolean available) {
        return gateway.patch(scope, id, name, alcoholic, price, available);
    }
}
