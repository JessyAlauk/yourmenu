package br.com.yourmenu.order.dataprovider.database.repository;

import br.com.yourmenu.order.dataprovider.database.entity.OrderItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import br.com.yourmenu.order.core.domain.OrderItemDomain;
import java.util.List;
import java.util.Optional;

import java.util.UUID;

public interface OrderItemRepository extends JpaRepository<OrderItemEntity, UUID> {
    List<OrderItemEntity> findAllByOrderIdOrderByPositionAsc(UUID orderId);

    Optional<OrderItemEntity> findByOrderItemIdAndOrderId(UUID orderItemId, UUID orderId);

    boolean existsByOrderIdAndStatusNot(UUID orderId, OrderItemDomain.Status status);
}
