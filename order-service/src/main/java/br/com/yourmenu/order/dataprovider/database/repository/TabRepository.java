package br.com.yourmenu.order.dataprovider.database.repository;

import br.com.yourmenu.order.dataprovider.database.entity.TabEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TabRepository extends JpaRepository<TabEntity, UUID> {
    @Query(value = """
            SELECT t.* FROM tb_tab t JOIN tb_occupancy o ON o.occupancy_id = t.occupancy_id
            WHERE t.tab_id = :id AND o.establishment_id = :scope
            """, nativeQuery = true)
    Optional<TabEntity> findScoped(@Param("scope") UUID scope, @Param("id") UUID id);
}
