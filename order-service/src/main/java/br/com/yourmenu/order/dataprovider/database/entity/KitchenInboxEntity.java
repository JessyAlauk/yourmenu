package br.com.yourmenu.order.dataprovider.database.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tb_kitchen_inbox")
public class KitchenInboxEntity {
    @Id
    private UUID eventId;
    private Instant processedAt;

    protected KitchenInboxEntity() {}

    public KitchenInboxEntity(UUID eventId, Instant processedAt) {
        this.eventId = eventId;
        this.processedAt = processedAt;
    }
}
