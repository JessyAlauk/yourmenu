package br.com.yourmenu.order.dataprovider.database.repository;

import br.com.yourmenu.order.dataprovider.database.entity.TabEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

import java.util.UUID;

public interface TabRepository extends JpaRepository<TabEntity, UUID> {
    @Query("select tab.customerId from TabEntity tab where tab.tabId = :tabId")
    Optional<UUID> findCustomerId(@Param("tabId") UUID tabId);
}
