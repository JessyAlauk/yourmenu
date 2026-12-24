package br.com.yourmenu.order.dataprovider.database.entity;

import java.math.BigDecimal;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "tb_menu_item")
public class MenuItemEntity {
    @Id
    private UUID menuItemId;
    private UUID establishmentId;
    private boolean available;
    private String name;
    private String description;
    private UUID categoryId;
    private UUID photoId;

    public UUID categoryId() { return categoryId; }
    public UUID photoId() { return photoId; }

    public void updateCatalog(String description, UUID categoryId) {
        if (description != null) this.description = description;
        if (categoryId != null) this.categoryId = categoryId;
    }

    public String description() {
        return description;
    }
    private boolean alcoholic;
    private BigDecimal unitPrice;

    public BigDecimal unitPrice() {
        return unitPrice;
    }

    protected MenuItemEntity() {}

    public MenuItemEntity(UUID menuItemId, UUID establishmentId, String name, boolean alcoholic, BigDecimal unitPrice, boolean available) {
        this.menuItemId = menuItemId;
        this.establishmentId = establishmentId;
        update(name, alcoholic, unitPrice, available);
    }

    public void update(String name, boolean alcoholic, BigDecimal unitPrice, boolean available) {
        this.available = available;
        this.name = name;
        this.alcoholic = alcoholic;
        this.unitPrice = unitPrice;
    }

    public boolean available() {
        return available;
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
}
