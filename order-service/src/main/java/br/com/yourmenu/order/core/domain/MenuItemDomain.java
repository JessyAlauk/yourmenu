package br.com.yourmenu.order.core.domain;

import java.math.BigDecimal;
import java.util.UUID;

public record MenuItemDomain(UUID menuItemId, String name, boolean alcoholic, BigDecimal unitPrice, boolean available, String description, UUID categoryId, UUID photoId) {
    public MenuItemDomain(UUID id, String name, boolean alcoholic, BigDecimal unitPrice, boolean available,
                          String description) {
        this(id, name, alcoholic, unitPrice, available, description, null, null);
    }

    public MenuItemDomain(UUID id, String name, boolean alcoholic, BigDecimal unitPrice, boolean available) {
        this(id, name, alcoholic, unitPrice, available, null, null, null);
    }
}
