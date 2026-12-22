package br.com.yourmenu.order.core.domain;

import java.math.BigDecimal;
import java.util.UUID;

public record MenuItemDomain(UUID menuItemId, String name, boolean alcoholic, BigDecimal unitPrice, boolean available) {}
