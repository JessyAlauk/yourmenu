package br.com.yourmenu.order.dataprovider.database.mapper;

import br.com.yourmenu.order.core.domain.MenuItemDomain;
import br.com.yourmenu.order.dataprovider.database.entity.MenuItemEntity;
import org.springframework.stereotype.Component;

@Component
public class MenuItemEntityMapper {
    public MenuItemDomain toMenuItemDomain(MenuItemEntity item) {
        return new MenuItemDomain(item.menuItemId(), item.name(), item.alcoholic(), item.unitPrice(), item.available(), item.description(), item.categoryId(), item.photoId());
    }
}
