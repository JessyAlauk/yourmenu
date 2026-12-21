package br.com.yourmenu.order.dataprovider.database.repository;

import br.com.yourmenu.order.dataprovider.database.entity.MenuItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

import java.util.UUID;

public interface MenuItemRepository extends JpaRepository<MenuItemEntity, UUID> {
    List<MenuItemEntity> findAllByOrderByNameAscMenuItemIdAsc();
}
