package br.com.yourmenu.order.dataprovider.database.gateway;

import br.com.yourmenu.order.core.domain.OrderOutboxDomain;
import br.com.yourmenu.order.core.gateway.OrderOutboxGateway;
import br.com.yourmenu.order.dataprovider.database.repository.OrderOutboxRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class OrderOutboxGatewayImpl implements OrderOutboxGateway {
    private final OrderOutboxRepository repository;

    public OrderOutboxGatewayImpl(OrderOutboxRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UUID> findCandidates(Instant now, int limit) {
        return repository.findCandidates(now, PageRequest.ofSize(limit));
    }

    @Override
    @Transactional
    public Optional<OrderOutboxDomain> claim(UUID eventId, UUID claimToken, Instant now, Instant claimUntil) {
        if (repository.claim(eventId, claimToken, now, claimUntil) == 0) {
            return Optional.empty();
        }
        return repository.findById(eventId).map(event -> new OrderOutboxDomain(
                event.eventId(), event.orderId(), event.payload(), event.claimToken(), event.attemptCount()));
    }

    @Override
    @Transactional
    public boolean markPublished(UUID eventId, UUID claimToken, Instant publishedAt) {
        return repository.markPublished(eventId, claimToken, publishedAt) == 1;
    }

    @Override
    @Transactional
    public boolean retry(UUID eventId, UUID claimToken, Instant nextAttemptAt) {
        return repository.retry(eventId, claimToken, nextAttemptAt) == 1;
    }
}
