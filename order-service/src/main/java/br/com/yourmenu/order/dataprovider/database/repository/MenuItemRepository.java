package br.com.yourmenu.order.dataprovider.database.repository;

import br.com.yourmenu.order.dataprovider.database.entity.MenuItemEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MenuItemRepository extends JpaRepository<MenuItemEntity, UUID> {
    List<MenuItemEntity> findByEstablishmentIdOrderByNameAscMenuItemIdAsc(UUID scope);

    List<MenuItemEntity> findByEstablishmentIdAndAvailableTrueAndUnitPriceIsNotNullOrderByNameAscMenuItemIdAsc(UUID scope);

    List<MenuItemEntity> findByEstablishmentIdAndAvailableTrueAndUnitPriceIsNotNullAndMenuItemIdIn(UUID scope,
                                                                                                 Collection<UUID> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<MenuItemEntity> findByEstablishmentIdAndMenuItemId(UUID scope, UUID id);
}
