package br.com.yourmenu.order.core.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderSubmittedDomain(UUID eventId, String eventType, Integer schemaVersion, Instant occurredAt,
                                   UUID establishmentId, UUID orderId, UUID tabId, Integer tableNumber, List<Item> items) {
    public static final String EVENT_TYPE = "OrderSubmitted";
    public static final int SCHEMA_VERSION = 2;

    public static OrderSubmittedDomain from(UUID scope, UUID eventId, OrderDomain order) {
        return new OrderSubmittedDomain(eventId, EVENT_TYPE, SCHEMA_VERSION, order.queuedAt(),
                scope, order.orderId(), order.tabId(), order.tableNumber(), order.items().stream().map(Item::from).toList());
    }

    public record Item(UUID orderItemId, UUID menuItemId, String name, Boolean alcoholic, Integer quantity) {
        private static Item from(OrderItemDomain item) {
            return new Item(item.orderItemId(), item.menuItemId(), item.name(), item.alcoholic(), item.quantity());
        }
    }
}
