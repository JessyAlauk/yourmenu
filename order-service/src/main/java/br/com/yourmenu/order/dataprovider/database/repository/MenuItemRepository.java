package br.com.yourmenu.order.dataprovider.database.repository;

import br.com.yourmenu.order.dataprovider.database.entity.MenuItemEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MenuItemRepository extends JpaRepository<MenuItemEntity, UUID> {
    List<MenuItemEntity> findByEstablishmentIdOrderByNameAscMenuItemIdAsc(UUID scope);

    @org.springframework.data.jpa.repository.Query(value = """
            SELECT item.* FROM tb_menu_item item
            WHERE item.establishment_id = :scope AND item.available AND item.unit_price IS NOT NULL
                AND (NOT EXISTS (SELECT 1 FROM tb_menu_settings s
                        WHERE s.establishment_id = :scope AND s.published)
                    OR EXISTS (SELECT 1 FROM tb_published_menu_category c
                        WHERE c.establishment_id = :scope AND c.category_id = item.category_id))
            ORDER BY item.name, item.menu_item_id
            """, nativeQuery = true)
    List<MenuItemEntity> findByEstablishmentIdAndAvailableTrueAndUnitPriceIsNotNullOrderByNameAscMenuItemIdAsc(@Param("scope") UUID scope);

    List<MenuItemEntity> findByEstablishmentIdAndAvailableTrueAndUnitPriceIsNotNullAndMenuItemIdIn(UUID scope,
                                                                                                 Collection<UUID> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<MenuItemEntity> findByEstablishmentIdAndMenuItemId(UUID scope, UUID id);
}
