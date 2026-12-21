package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.MenuItemDomain;
import br.com.yourmenu.order.core.domain.OrderDomain;
import br.com.yourmenu.order.core.domain.OrderItemDomain;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.core.gateway.MenuItemGateway;
import br.com.yourmenu.order.core.gateway.OrderGateway;
import br.com.yourmenu.order.core.gateway.TabGateway;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static br.com.yourmenu.order.core.exception.OrderException.Code.INVALID_REQUEST;
import static br.com.yourmenu.order.core.exception.OrderException.Code.MENU_ITEM_NOT_FOUND;
import static br.com.yourmenu.order.core.exception.OrderException.Code.TAB_NOT_FOUND;

@Component
public class InsertOrderUseCase {
    private final TabGateway tabs;
    private final MenuItemGateway menuItems;
    private final OrderGateway orders;
    private final Clock clock;

    public InsertOrderUseCase(TabGateway tabs, MenuItemGateway menuItems, OrderGateway orders, Clock clock) {
        this.tabs = tabs;
        this.menuItems = menuItems;
        this.orders = orders;
        this.clock = clock;
    }

    public OrderDomain execute(UUID tabId, List<Item> items) {
        if (!tabs.existsById(tabId)) {
            throw new OrderException(TAB_NOT_FOUND, "The tab was not found");
        }
        if (items == null || items.isEmpty() || items.stream().anyMatch(item ->
                item == null || item.menuItemId() == null || item.quantity() < 1)) {
            throw new OrderException(INVALID_REQUEST, "At least one valid item with a positive quantity is required");
        }
        var ids = items.stream().map(Item::menuItemId).distinct().toList();
        var catalog = menuItems.findAllById(ids).stream()
                .collect(Collectors.toMap(MenuItemDomain::menuItemId, Function.identity()));
        var lines = new ArrayList<OrderItemDomain>(items.size());
        for (Item item : items) {
            var product = catalog.get(item.menuItemId());
            if (product == null) {
                throw new OrderException(MENU_ITEM_NOT_FOUND, "A requested menu item was not found");
            }
            lines.add(new OrderItemDomain(UUID.randomUUID(), item.menuItemId(), product.name(), product.alcoholic(),
                    item.quantity(), OrderItemDomain.Status.PENDING, null, null, null));
        }
        return orders.insert(tabId, List.copyOf(lines), clock.instant());
    }

    public record Item(UUID menuItemId, int quantity) {}
}
