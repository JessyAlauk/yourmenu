package br.com.yourmenu.order.dataprovider.database.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "tb_menu_item")
public class MenuItemEntity {
    @Id
    private UUID menuItemId;
    private String name;
    private boolean alcoholic;

    protected MenuItemEntity() {}

    public MenuItemEntity(UUID menuItemId, String name, boolean alcoholic) {
        this.menuItemId = menuItemId;
        this.name = name;
        this.alcoholic = alcoholic;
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
