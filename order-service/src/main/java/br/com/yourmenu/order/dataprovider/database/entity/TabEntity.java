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
    private UUID customerId;
    private int tableNumber;
    private Instant createdAt;

    protected TabEntity() {}

    public TabEntity(UUID tabId, UUID customerId, int tableNumber, Instant createdAt) {
        this.tabId = tabId;
        this.customerId = customerId;
        this.tableNumber = tableNumber;
        this.createdAt = createdAt;
    }

    public UUID tabId() {
        return tabId;
    }

    public UUID customerId() {
        return customerId;
    }

    public int tableNumber() {
        return tableNumber;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
