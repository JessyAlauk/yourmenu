package br.com.yourmenu.order.core.domain;

import java.util.UUID;

public record MenuItemDomain(UUID menuItemId, String name, boolean alcoholic) {}
