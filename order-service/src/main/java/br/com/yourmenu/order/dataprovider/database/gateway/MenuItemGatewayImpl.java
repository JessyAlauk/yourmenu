package br.com.yourmenu.order.dataprovider.database.gateway;

import br.com.yourmenu.order.core.domain.MenuItemDomain;
import br.com.yourmenu.order.core.gateway.MenuItemGateway;
import br.com.yourmenu.order.dataprovider.database.mapper.MenuItemEntityMapper;
import br.com.yourmenu.order.dataprovider.database.repository.MenuItemRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.dataprovider.database.entity.MenuItemEntity;

import java.math.BigDecimal;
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
    public List<MenuItemDomain> findAll(UUID scope, boolean publishedOnly) {
        var rows = publishedOnly ? items.findByEstablishmentIdAndAvailableTrueAndUnitPriceIsNotNullOrderByNameAscMenuItemIdAsc(scope)
                : items.findByEstablishmentIdOrderByNameAscMenuItemIdAsc(scope);
        return rows.stream().map(mapper::toMenuItemDomain).toList();
    }

    @Override
    public List<MenuItemDomain> findAvailable(UUID scope, Collection<UUID> menuItemIds) {
        return items.findByEstablishmentIdAndAvailableTrueAndUnitPriceIsNotNullAndMenuItemIdIn(scope, menuItemIds)
                .stream().map(mapper::toMenuItemDomain).toList();
    }

    @Override
    @Transactional
    public MenuItemDomain create(UUID scope, MenuItemDomain product) {
        var entity = new MenuItemEntity(UUID.randomUUID(), scope, product.name(), product.alcoholic(),
                product.unitPrice(), product.available());
        return mapper.toMenuItemDomain(items.save(entity));
    }

    @Override
    @Transactional
    public MenuItemDomain patch(UUID scope, UUID id, String name, Boolean alcoholic, BigDecimal unitPrice,
                                Boolean available) {
        var entity = items.findByEstablishmentIdAndMenuItemId(scope, id).orElseThrow(() ->
                new OrderException(OrderException.Code.MENU_ITEM_NOT_FOUND, "The menu item was not found"));
        entity.update(name == null ? entity.name() : name, alcoholic == null ? entity.alcoholic() : alcoholic,
                unitPrice == null ? entity.unitPrice() : unitPrice, available == null ? entity.available() : available);
        return mapper.toMenuItemDomain(entity);
    }
}
