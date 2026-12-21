package br.com.yourmenu.order.core.gateway;

import br.com.yourmenu.order.core.domain.OrderOutboxDomain;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderOutboxGateway {
    List<UUID> findCandidates(Instant now, int limit);
    Optional<OrderOutboxDomain> claim(UUID eventId, UUID claimToken, Instant now, Instant claimUntil);
    boolean markPublished(UUID eventId, UUID claimToken, Instant publishedAt);
    boolean retry(UUID eventId, UUID claimToken, Instant nextAttemptAt);
}
