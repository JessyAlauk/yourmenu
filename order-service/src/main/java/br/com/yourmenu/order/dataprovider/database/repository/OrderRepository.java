package br.com.yourmenu.order.dataprovider.database.repository;

import br.com.yourmenu.order.dataprovider.database.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

import java.util.UUID;

public interface OrderRepository extends JpaRepository<OrderEntity, UUID> {
    List<OrderEntity> findAllByTabIdOrderByCreatedAtAscOrderIdAsc(UUID tabId);

    @Query(value = """
            SELECT p.* FROM tb_order p JOIN tb_tab t ON t.tab_id = p.tab_id
            JOIN tb_occupancy o ON o.occupancy_id = t.occupancy_id
            WHERE p.order_id = :id AND o.establishment_id = :scope
            """, nativeQuery = true)
    Optional<OrderEntity> findScoped(@Param("scope") UUID scope, @Param("id") UUID id);

    @Query(value = """
            SELECT p.* FROM tb_order p JOIN tb_tab t ON t.tab_id = p.tab_id
            JOIN tb_occupancy o ON o.occupancy_id = t.occupancy_id
            WHERE p.order_id = :id AND o.establishment_id = :scope FOR UPDATE OF p
            """, nativeQuery = true)
    Optional<OrderEntity> lockScoped(@Param("scope") UUID scope, @Param("id") UUID id);
}
