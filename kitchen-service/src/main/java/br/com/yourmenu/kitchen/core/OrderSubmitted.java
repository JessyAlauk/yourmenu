package br.com.yourmenu.kitchen.core;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderSubmitted(UUID eventId, String eventType, int schemaVersion, Instant occurredAt,
                             UUID establishmentId, UUID orderId, UUID tabId, int tableNumber, List<Item> items) {
    public record Item(UUID orderItemId, UUID menuItemId, String name, Boolean alcoholic, int quantity) {}
}
