package br.com.yourmenu.order.dataprovider.database.repository;

import br.com.yourmenu.order.dataprovider.database.entity.OrderOutboxEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface OrderOutboxRepository extends JpaRepository<OrderOutboxEntity, UUID> {
    @Query("""
            select event.eventId from OrderOutboxEntity event
            where event.publishedAt is null and event.nextAttemptAt <= :now
            and (event.claimUntil is null or event.claimUntil <= :now)
            order by event.nextAttemptAt, event.eventId
            """)
    List<UUID> findCandidates(@Param("now") Instant now, Pageable page);

    @Modifying(clearAutomatically = true)
    @Query("""
            update OrderOutboxEntity event
            set event.claimToken = :token, event.claimUntil = :claimUntil, event.attemptCount = event.attemptCount + 1
            where event.eventId = :id and event.publishedAt is null and event.nextAttemptAt <= :now
            and (event.claimUntil is null or event.claimUntil <= :now)
            """)
    int claim(@Param("id") UUID eventId, @Param("token") UUID claimToken, @Param("now") Instant now,
              @Param("claimUntil") Instant claimUntil);

    @Modifying
    @Query("""
            update OrderOutboxEntity event
            set event.publishedAt = :now, event.claimToken = null, event.claimUntil = null
            where event.eventId = :id and event.claimToken = :token and event.publishedAt is null
            and event.claimUntil > :now
            """)
    int markPublished(@Param("id") UUID eventId, @Param("token") UUID claimToken, @Param("now") Instant now);

    @Modifying
    @Query("""
            update OrderOutboxEntity event
            set event.nextAttemptAt = :next, event.claimToken = null, event.claimUntil = null
            where event.eventId = :id and event.claimToken = :token and event.publishedAt is null
            """)
    int retry(@Param("id") UUID eventId, @Param("token") UUID claimToken, @Param("next") Instant nextAttemptAt);
}
