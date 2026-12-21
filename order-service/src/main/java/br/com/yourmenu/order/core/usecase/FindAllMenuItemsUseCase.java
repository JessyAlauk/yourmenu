package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.MenuItemDomain;
import br.com.yourmenu.order.core.gateway.MenuItemGateway;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class FindAllMenuItemsUseCase {
    private final MenuItemGateway gateway;

    public FindAllMenuItemsUseCase(MenuItemGateway gateway) {
        this.gateway = gateway;
    }

    public List<MenuItemDomain> execute() {
        return gateway.findAll();
    }
}
