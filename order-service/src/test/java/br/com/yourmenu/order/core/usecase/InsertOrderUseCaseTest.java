package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.MenuItemDomain;
import br.com.yourmenu.order.core.domain.OrderDomain;
import br.com.yourmenu.order.core.domain.OrderItemDomain;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.core.gateway.MenuItemGateway;
import br.com.yourmenu.order.core.gateway.OrderGateway;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static br.com.yourmenu.order.core.exception.OrderException.Code.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InsertOrderUseCaseTest {
    private final UUID scope = UUID.randomUUID();
    private final UUID tabId = UUID.randomUUID();
    private final UUID itemId = UUID.randomUUID();
    private final UUID missingId = UUID.randomUUID();
    private final Instant now = Instant.parse("2026-06-04T12:00:00Z");
    private final TemporaryServiceStore store = mock(TemporaryServiceStore.class);
    private final CustomerSession session = new CustomerSession(UUID.randomUUID(), tabId, 1, UUID.randomUUID(), true, scope);
    private final MenuItemGateway menu = mock(MenuItemGateway.class);
    private final OrderGateway orders = mock(OrderGateway.class);
    private final InsertOrderUseCase useCase = new InsertOrderUseCase(menu, orders, Clock.fixed(now, ZoneOffset.UTC), store);

    private void openSession() {
        var date = OffsetDateTime.ofInstant(now, ZoneOffset.UTC);
        when(store.lockForTab(scope, tabId)).thenReturn(Optional.of(new Occupancy(session.occupancyId(), 12, date, null)));
        when(store.session(scope, session.sessionId(), date)).thenReturn(Optional.of(session));
    }

    @Test
    void keepsDistinctLinesAndCatalogSnapshotForTheSameProduct() {
        openSession();
        when(menu.findAvailable(scope, List.of(itemId))).thenReturn(List.of(new MenuItemDomain(itemId, "Lager Beer", true, new BigDecimal("12.00"), true, "Cerveja clara")));
        when(orders.insert(eq(scope), eq(tabId), anyList(), eq(now))).thenAnswer(call -> new OrderDomain(
                UUID.randomUUID(), tabId, 12, OrderDomain.Status.DRAFT, now, null, null, null, call.getArgument(2), new BigDecimal("36.00")));
        var result = useCase.execute(tabId, List.of(new InsertOrderUseCase.Item(itemId, 2),
                new InsertOrderUseCase.Item(itemId, 1)), session);
        assertEquals(List.of(2, 1), result.items().stream().map(OrderItemDomain::quantity).toList());
        assertTrue(result.items().stream().allMatch(line -> line.menuItemId().equals(itemId) && line.alcoholic()
                && line.name().equals("Lager Beer") && line.unitPrice().equals(new BigDecimal("12.00"))));
        assertTrue(result.items().stream().allMatch(line -> "Cerveja clara".equals(line.description())));
        assertNotEquals(result.items().get(0).orderItemId(), result.items().get(1).orderItemId());
    }

    @Test
    void rejectsMissingTabBeforeLoadingCatalog() {
        assertEquals(TAB_NOT_FOUND, assertThrows(OrderException.class,
                () -> useCase.execute(tabId, List.of(new InsertOrderUseCase.Item(itemId, 1)), session)).code());
        verifyNoInteractions(menu, orders);
    }

    @Test
    void rejectsEmptyOrderAndInvalidQuantityWithoutWriting() {
        openSession();
        assertEquals(INVALID_REQUEST, assertThrows(OrderException.class,
                () -> useCase.execute(tabId, List.of(), session)).code());
        assertEquals(INVALID_REQUEST, assertThrows(OrderException.class,
                () -> useCase.execute(tabId, List.of(new InsertOrderUseCase.Item(itemId, 0)), session)).code());
        verifyNoInteractions(menu, orders);
    }

    @Test
    void rejectsWholeOrderWhenOneProductIsMissing() {
        openSession();
        when(menu.findAvailable(scope, List.of(itemId, missingId))).thenReturn(List.of(new MenuItemDomain(itemId, "Fries", false, new BigDecimal("9.00"), true)));
        assertEquals(MENU_ITEM_NOT_FOUND, assertThrows(OrderException.class, () -> useCase.execute(tabId,
                List.of(new InsertOrderUseCase.Item(itemId, 1), new InsertOrderUseCase.Item(missingId, 1)), session)).code());
        verifyNoInteractions(orders);
    }
}
