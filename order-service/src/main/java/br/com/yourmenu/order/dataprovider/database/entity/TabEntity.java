package br.com.yourmenu.order.dataprovider.database.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tb_tab")
public class TabEntity {
    @Id
    private UUID tabId;
    private UUID occupancyId;
    private long tabNumber;
    private java.math.BigDecimal closedTotal;
    private int tableNumber;
    private Instant createdAt;

    protected TabEntity() {}

    public UUID tabId() {
        return tabId;
    }

    public UUID occupancyId() {
        return occupancyId;
    }

    public long tabNumber() {
        return tabNumber;
    }

    public java.math.BigDecimal closedTotal() {
        return closedTotal;
    }

    public int tableNumber() {
        return tableNumber;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
