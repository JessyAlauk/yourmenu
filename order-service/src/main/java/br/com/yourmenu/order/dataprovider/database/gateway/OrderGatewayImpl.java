package br.com.yourmenu.order.dataprovider.database.gateway;

import br.com.yourmenu.order.core.domain.OrderDomain;
import br.com.yourmenu.order.core.domain.OrderItemDomain;
import br.com.yourmenu.order.core.domain.OrderSubmittedDomain;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.core.gateway.OrderGateway;
import br.com.yourmenu.order.dataprovider.database.entity.KitchenInboxEntity;
import br.com.yourmenu.order.dataprovider.database.entity.OrderEntity;
import br.com.yourmenu.order.dataprovider.database.entity.OrderItemEntity;
import br.com.yourmenu.order.dataprovider.database.entity.OrderOutboxEntity;
import br.com.yourmenu.order.dataprovider.database.entity.TabEntity;
import br.com.yourmenu.order.dataprovider.database.mapper.OrderEntityMapper;
import br.com.yourmenu.order.dataprovider.database.repository.KitchenInboxRepository;
import br.com.yourmenu.order.dataprovider.database.repository.OrderItemRepository;
import br.com.yourmenu.order.dataprovider.database.repository.OrderOutboxRepository;
import br.com.yourmenu.order.dataprovider.database.repository.OrderRepository;
import br.com.yourmenu.order.dataprovider.database.repository.TabRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static br.com.yourmenu.order.core.exception.OrderException.Code.INVALID_STATUS_TRANSITION;
import static br.com.yourmenu.order.core.exception.OrderException.Code.ORDER_ITEM_NOT_FOUND;
import static br.com.yourmenu.order.core.exception.OrderException.Code.ORDER_NOT_FOUND;
import static br.com.yourmenu.order.core.exception.OrderException.Code.TAB_NOT_FOUND;

@Repository
public class OrderGatewayImpl implements OrderGateway {
    private final OrderRepository orders;
    private final OrderItemRepository items;
    private final TabRepository tabs;
    private final OrderOutboxRepository outbox;
    private final KitchenInboxRepository inbox;
    private final OrderEntityMapper mapper;
    private final JsonMapper json;

    public OrderGatewayImpl(OrderRepository orders, OrderItemRepository items, TabRepository tabs,
                            OrderOutboxRepository outbox, KitchenInboxRepository inbox,
                            OrderEntityMapper mapper, JsonMapper json) {
        this.orders = orders;
        this.items = items;
        this.tabs = tabs;
        this.outbox = outbox;
        this.inbox = inbox;
        this.mapper = mapper;
        this.json = json;
    }

    @Override
    @Transactional
    public OrderDomain insert(UUID tabId, List<OrderItemDomain> lines, Instant now) {
        var tab = findTab(tabId);
        var orderId = UUID.randomUUID();
        var entity = orders.saveAndFlush(new OrderEntity(orderId, tabId, now));
        var orderItems = new ArrayList<OrderItemEntity>(lines.size());
        for (int index = 0; index < lines.size(); index++) {
            orderItems.add(new OrderItemEntity(orderId, index + 1, lines.get(index)));
        }
        return mapper.toOrderDomain(entity, tab.tableNumber(), items.saveAll(orderItems));
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Optional<OrderDomain> findById(UUID orderId) {
        return orders.findById(orderId).map(this::toOrderDomain);
    }

    @Override
    @Transactional
    public OrderDomain submit(UUID orderId, Instant now) {
        var order = lockOrder(orderId);
        if (order.status() != OrderDomain.Status.DRAFT) {
            return toOrderDomain(order);
        }
        order.queue(now);
        var result = toOrderDomain(order);
        var event = OrderSubmittedDomain.from(UUID.randomUUID(), result);
        outbox.save(new OrderOutboxEntity(event.eventId(), orderId, json.writeValueAsString(event), now));
        return result;
    }

    @Override
    @Transactional
    public void receive(OrderSubmittedDomain event, Instant now) {
        var order = lockOrder(event.orderId());
        var submitted = outbox.findById(event.eventId())
                .filter(record -> record.orderId().equals(order.orderId()))
                .orElseThrow(() -> new IllegalArgumentException("OrderSubmitted does not match a recorded submission"));
        if (!event.equals(json.readValue(submitted.payload(), OrderSubmittedDomain.class))) {
            throw new IllegalArgumentException("OrderSubmitted does not match the submitted payload");
        }
        if (inbox.existsById(event.eventId())) {
            return;
        }
        if (order.status() != OrderDomain.Status.QUEUED) {
            throw new IllegalStateException("Order is not queued for kitchen receipt");
        }
        inbox.save(new KitchenInboxEntity(event.eventId(), now));
        order.receive(now);
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<OrderDomain> findAllKitchenOrders() {
        return orders.findAllByStatusOrderByKitchenReceivedAtAscOrderIdAsc(OrderDomain.Status.IN_KITCHEN)
                .stream().map(this::toOrderDomain).toList();
    }

    @Override
    @Transactional
    public OrderDomain updateItemStatus(UUID orderId, UUID orderItemId, OrderItemDomain.Status status, Instant now) {
        var order = lockOrder(orderId);
        var item = items.findByOrderItemIdAndOrderId(orderItemId, orderId)
                .orElseThrow(() -> new OrderException(ORDER_ITEM_NOT_FOUND, "The item was not found in the order"));
        if (order.status() != OrderDomain.Status.IN_KITCHEN && order.status() != OrderDomain.Status.CLOSED) {
            throw new OrderException(INVALID_STATUS_TRANSITION, "The order has not arrived in the kitchen");
        }
        var current = mapper.toOrderItemDomain(item);
        var updated = current.transitionTo(status, now);
        if (current != updated) {
            item.applyStatus(updated);
            if (status == OrderItemDomain.Status.DELIVERED) {
                items.flush();
                if (!items.existsByOrderIdAndStatusNot(orderId, OrderItemDomain.Status.DELIVERED)) {
                    order.close(now);
                }
            }
        }
        return toOrderDomain(order);
    }

    private OrderEntity lockOrder(UUID orderId) {
        return orders.findByIdForUpdate(orderId)
                .orElseThrow(() -> new OrderException(ORDER_NOT_FOUND, "The order was not found"));
    }

    private TabEntity findTab(UUID tabId) {
        return tabs.findById(tabId).orElseThrow(() -> new OrderException(TAB_NOT_FOUND, "The tab was not found"));
    }

    private OrderDomain toOrderDomain(OrderEntity order) {
        return mapper.toOrderDomain(order, findTab(order.tabId()).tableNumber(),
                items.findAllByOrderIdOrderByPositionAsc(order.orderId()));
    }
}
