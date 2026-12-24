package br.com.yourmenu.order.dataprovider.database.entity;

import java.math.BigDecimal;
import br.com.yourmenu.order.core.domain.OrderItemDomain;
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
@Table(name = "tb_order_item")
public class OrderItemEntity {
    @Id
    private UUID orderItemId;
    private UUID orderId;
    private UUID menuItemId;
    private int position;
    private String name;
    private String description;

    public String description() {
        return description;
    }
    private boolean alcoholic;
    private int quantity;
    private BigDecimal unitPrice;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private OrderItemDomain.Status status;
    private Instant preparingAt;
    private Instant preparedAt;
    private Instant deliveredAt;

    public BigDecimal unitPrice() {
        return unitPrice;
    }

    protected OrderItemEntity() {}

    public OrderItemEntity(UUID orderId, int position, OrderItemDomain item) {
        this.orderItemId = item.orderItemId();
        this.orderId = orderId;
        this.menuItemId = item.menuItemId();
        this.position = position;
        this.name = item.name();
        this.description = item.description();
        this.alcoholic = item.alcoholic();
        this.quantity = item.quantity();
        this.unitPrice = item.unitPrice();
        this.status = item.status();
        this.preparingAt = item.preparingAt();
        this.preparedAt = item.preparedAt();
        this.deliveredAt = item.deliveredAt();
    }

    public UUID orderItemId() {
        return orderItemId;
    }

    public UUID menuItemId() {
        return menuItemId;
    }

    public String name() {
        return name;
    }

    public boolean alcoholic() {
        return alcoholic;
    }

    public int quantity() {
        return quantity;
    }

    public OrderItemDomain.Status status() {
        return status;
    }

    public Instant preparingAt() {
        return preparingAt;
    }

    public Instant preparedAt() {
        return preparedAt;
    }

    public Instant deliveredAt() {
        return deliveredAt;
    }

    public void applyProgress(br.com.yourmenu.order.core.domain.KitchenProgressDomain.Item item) {
        status = item.status();
        preparingAt = item.preparingAt();
        preparedAt = item.preparedAt();
        deliveredAt = item.deliveredAt();
    }
}
