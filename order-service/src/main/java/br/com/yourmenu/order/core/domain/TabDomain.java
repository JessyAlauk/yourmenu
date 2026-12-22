package br.com.yourmenu.order.core.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TabDomain(UUID tabId, UUID occupancyId, long tabNumber, java.math.BigDecimal closedTotal, int tableNumber, Instant createdAt, List<OrderDomain> orders) {}
