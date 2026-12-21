package br.com.yourmenu.order.core.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TabDomain(UUID tabId, UUID customerId, int tableNumber, Instant createdAt, List<OrderDomain> orders) {}
