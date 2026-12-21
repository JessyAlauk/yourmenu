package br.com.yourmenu.order.dataprovider.database.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "tb_order_outbox")
public class OrderOutboxEntity {
    @Id
    private UUID eventId;
    private UUID orderId;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String payload;
    private Instant createdAt;
    private Instant publishedAt;
    private Instant nextAttemptAt;
    private int attemptCount;
    private UUID claimToken;
    private Instant claimUntil;

    protected OrderOutboxEntity() {}

    public OrderOutboxEntity(UUID eventId, UUID orderId, String payload, Instant createdAt) {
        this.eventId = eventId;
        this.orderId = orderId;
        this.payload = payload;
        this.createdAt = createdAt;
        this.nextAttemptAt = createdAt;
    }

    public UUID eventId() {
        return eventId;
    }

    public UUID orderId() {
        return orderId;
    }

    public String payload() {
        return payload;
    }

    public int attemptCount() {
        return attemptCount;
    }

    public UUID claimToken() {
        return claimToken;
    }
}
