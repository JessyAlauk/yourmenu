package br.com.yourmenu.order.dataprovider.database.entity;

import java.math.BigDecimal;
import br.com.yourmenu.order.core.domain.OrderDomain;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "tb_order")
public class OrderEntity {
    @Id
    private UUID orderId;
    private UUID tabId;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private OrderDomain.Status status;
    private Instant createdAt;
    private Instant queuedAt;
    private Instant kitchenReceivedAt;
    private Instant closedAt;
    private long kitchenRevision;

    public long kitchenRevision() {
        return kitchenRevision;
    }

    public void reflectRevision(long revision) {
        kitchenRevision = revision;
    }
    private BigDecimal total;

    public BigDecimal total() {
        return total;
    }

    protected OrderEntity() {}

    public OrderEntity(UUID orderId, UUID tabId, Instant createdAt, BigDecimal total) {
        this.orderId = orderId;
        this.tabId = tabId;
        this.createdAt = createdAt;
        this.total = total;
        this.status = OrderDomain.Status.DRAFT;
    }

    public UUID orderId() {
        return orderId;
    }

    public UUID tabId() {
        return tabId;
    }

    public OrderDomain.Status status() {
        return status;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant queuedAt() {
        return queuedAt;
    }

    public Instant kitchenReceivedAt() {
        return kitchenReceivedAt;
    }

    public Instant closedAt() {
        return closedAt;
    }

    public void queue(Instant now) {
        status = OrderDomain.Status.QUEUED;
        queuedAt = now;
    }

    public void receive(Instant now) {
        status = OrderDomain.Status.IN_KITCHEN;
        kitchenReceivedAt = now;
    }

    public void close(Instant now) {
        status = OrderDomain.Status.CLOSED;
        closedAt = now;
    }
}
