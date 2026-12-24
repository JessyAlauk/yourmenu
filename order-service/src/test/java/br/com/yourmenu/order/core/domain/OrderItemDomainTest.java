package br.com.yourmenu.order.core.domain;

import br.com.yourmenu.order.core.exception.OrderException;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.UUID;

import static br.com.yourmenu.order.core.domain.OrderItemDomain.Status.*;
import static br.com.yourmenu.order.core.exception.OrderException.Code.INVALID_STATUS_TRANSITION;
import static org.junit.jupiter.api.Assertions.*;

class OrderItemDomainTest {
    private final Instant now = Instant.parse("2026-06-04T12:00:00Z");
    private final OrderItemDomain item = new OrderItemDomain(UUID.randomUUID(), UUID.randomUUID(),
            "Fries", false, 2, PENDING, null, null, null, new java.math.BigDecimal("2.00"));

    @Test
    void transitionsSequentiallyAndPreservesDatesOnRepeats() {
        var preparing = item.transitionTo(PREPARING, now);
        assertEquals(PREPARING, preparing.status());
        assertNull(preparing.preparedAt());
        var prepared = preparing.transitionTo(PREPARED, now.plusSeconds(1));
        assertSame(prepared, prepared.transitionTo(PREPARED, now.plusSeconds(2)));
        var delivered = prepared.transitionTo(DELIVERED, now.plusSeconds(3));
        assertEquals(DELIVERED, delivered.status());
        assertEquals(now, delivered.preparingAt());
        assertEquals(now.plusSeconds(1), delivered.preparedAt());
        assertEquals(now.plusSeconds(3), delivered.deliveredAt());
    }

    @Test
    void transitionsPreserveOptionalSnapshotDescription() {
        var described = new OrderItemDomain(item.orderItemId(), item.menuItemId(), item.name(),
                item.alcoholic(), item.quantity(), PENDING, null, null, null, item.unitPrice(), "Batata fina");
        assertEquals("Batata fina", described.transitionTo(PREPARING, now).description());
        assertNull(item.transitionTo(PREPARING, now).description());
    }

    @Test
    void rejectsSkipAndRegressionWithoutMutatingTheItem() {
        assertEquals(INVALID_STATUS_TRANSITION,
                assertThrows(OrderException.class, () -> item.transitionTo(DELIVERED, now)).code());
        assertEquals(PENDING, item.status());
        assertNull(item.deliveredAt());
        var preparing = item.transitionTo(PREPARING, now);
        assertEquals(INVALID_STATUS_TRANSITION,
                assertThrows(OrderException.class, () -> preparing.transitionTo(PENDING, now.plusSeconds(1))).code());
        assertEquals(PREPARING, preparing.status());
        assertEquals(now, preparing.preparingAt());
    }
}
