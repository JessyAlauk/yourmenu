package br.com.yourmenu.order.core.domain;

import java.util.UUID;

public record OrderOutboxDomain(UUID eventId, UUID orderId, String payload, UUID claimToken, int attemptCount) {}
