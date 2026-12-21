package br.com.yourmenu.order.dataprovider.database.repository;

import br.com.yourmenu.order.dataprovider.database.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import br.com.yourmenu.order.core.domain.OrderDomain;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.util.List;
import java.util.Optional;

import java.util.UUID;

public interface OrderRepository extends JpaRepository<OrderEntity, UUID> {
    List<OrderEntity> findAllByTabIdOrderByCreatedAtAscOrderIdAsc(UUID tabId);

    List<OrderEntity> findAllByStatusOrderByKitchenReceivedAtAscOrderIdAsc(OrderDomain.Status status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select orders from OrderEntity orders where orders.orderId = :orderId")
    Optional<OrderEntity> findByIdForUpdate(@Param("orderId") UUID orderId);
}
