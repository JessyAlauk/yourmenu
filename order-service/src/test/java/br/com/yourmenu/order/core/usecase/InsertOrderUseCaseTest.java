package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.MenuItemDomain;
import br.com.yourmenu.order.core.domain.OrderDomain;
import br.com.yourmenu.order.core.domain.OrderItemDomain;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.core.gateway.MenuItemGateway;
import br.com.yourmenu.order.core.gateway.OrderGateway;
import br.com.yourmenu.order.core.gateway.TabGateway;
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
    private final UUID tabId = UUID.randomUUID();
    private final UUID itemId = UUID.randomUUID();
    private final UUID missingId = UUID.randomUUID();
    private final Instant now = Instant.parse("2026-06-04T12:00:00Z");
    private final TabGateway tabs = mock(TabGateway.class);
    private final MenuItemGateway menu = mock(MenuItemGateway.class);
    private final OrderGateway orders = mock(OrderGateway.class);
    private final InsertOrderUseCase useCase = new InsertOrderUseCase(tabs, menu, orders, Clock.fixed(now, ZoneOffset.UTC));

    @Test
    void keepsDistinctLinesAndCatalogSnapshotForTheSameProduct() {
        when(tabs.existsById(tabId)).thenReturn(true);
        when(menu.findAllById(List.of(itemId))).thenReturn(List.of(new MenuItemDomain(itemId, "Lager Beer", true)));
        when(orders.insert(eq(tabId), anyList(), eq(now))).thenAnswer(call -> new OrderDomain(
                UUID.randomUUID(), tabId, 12, OrderDomain.Status.DRAFT, now, null, null, null, call.getArgument(1)));
        var result = useCase.execute(tabId, List.of(new InsertOrderUseCase.Item(itemId, 2),
                new InsertOrderUseCase.Item(itemId, 1)));
        assertEquals(List.of(2, 1), result.items().stream().map(OrderItemDomain::quantity).toList());
        assertTrue(result.items().stream().allMatch(line -> line.menuItemId().equals(itemId) && line.alcoholic()
                && line.name().equals("Lager Beer")));
        assertNotEquals(result.items().get(0).orderItemId(), result.items().get(1).orderItemId());
    }

    @Test
    void rejectsMissingTabBeforeLoadingCatalog() {
        assertEquals(TAB_NOT_FOUND, assertThrows(OrderException.class,
                () -> useCase.execute(tabId, List.of(new InsertOrderUseCase.Item(itemId, 1)))).code());
        verifyNoInteractions(menu, orders);
    }

    @Test
    void rejectsEmptyOrderAndInvalidQuantityWithoutWriting() {
        when(tabs.existsById(tabId)).thenReturn(true);
        assertEquals(INVALID_REQUEST, assertThrows(OrderException.class,
                () -> useCase.execute(tabId, List.of())).code());
        assertEquals(INVALID_REQUEST, assertThrows(OrderException.class,
                () -> useCase.execute(tabId, List.of(new InsertOrderUseCase.Item(itemId, 0)))).code());
        verifyNoInteractions(menu, orders);
    }

    @Test
    void rejectsWholeOrderWhenOneProductIsMissing() {
        when(tabs.existsById(tabId)).thenReturn(true);
        when(menu.findAllById(List.of(itemId, missingId))).thenReturn(List.of(new MenuItemDomain(itemId, "Fries", false)));
        assertEquals(MENU_ITEM_NOT_FOUND, assertThrows(OrderException.class, () -> useCase.execute(tabId,
                List.of(new InsertOrderUseCase.Item(itemId, 1), new InsertOrderUseCase.Item(missingId, 1)))).code());
        verifyNoInteractions(orders);
    }
}
