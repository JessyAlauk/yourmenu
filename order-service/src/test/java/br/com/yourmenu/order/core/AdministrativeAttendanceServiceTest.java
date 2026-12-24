package br.com.yourmenu.order.core;

import br.com.yourmenu.order.core.usecase.AdministrativeAttendanceService;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeAttendanceStore;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeAttendanceStore.*;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdministrativeAttendanceServiceTest {
    private final UUID scope = UUID.randomUUID();
    private final UUID tabId = UUID.randomUUID();
    private final OffsetDateTime now = OffsetDateTime.parse("2026-12-23T12:00:00Z");
    private final AdministrativeAttendanceStore store = mock(AdministrativeAttendanceStore.class);
    private final TemporaryServiceStore occupancy = mock(TemporaryServiceStore.class);
    private final AdministrativeAttendanceService service = new AdministrativeAttendanceService(
            store, occupancy, Clock.fixed(now.toInstant(), ZoneOffset.UTC));

    @Test
    void missingScopedResourcesDoNotMutate() {
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> service.detail(scope, 9)).getStatusCode().value());
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> service.deactivate(scope, 9)).getStatusCode().value());
        verify(store, never()).deactivate(any(), anyInt());
        verify(store, never()).items(any());
    }

    @Test
    void checksQuantityAndRejectsRemovalOfOccupiedTable() {
        for (int count : List.of(0, 201)) {
            assertEquals(400, assertThrows(ResponseStatusException.class,
                    () -> service.createTables(scope, count)).getStatusCode().value());
        }
        verifyNoInteractions(store);
        when(store.createTables(scope, 1)).thenReturn(List.of(new Table(10, UUID.randomUUID(), true, null)),
                List.of(new Table(11, UUID.randomUUID(), true, null)));
        assertEquals(10, service.createTables(scope, 1).getFirst().number());
        when(store.lockTable(scope, 10)).thenReturn(true);
        service.deactivate(scope, 10);
        verify(store).deactivate(scope, 10);
        assertEquals(11, service.createTables(scope, 1).getFirst().number());
        when(store.openOccupancy(scope, 10)).thenReturn(UUID.randomUUID());
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> service.deactivate(scope, 10)).getStatusCode().value());
        verify(store, times(1)).deactivate(scope, 10);
    }

    @Test
    void manualTabsUseOneNormalizedIdentityAndRemainUnlinked() {
        enable();
        var birth = LocalDate.of(1990, 1, 8);
        var first = new Tab(tabId, 1, null, null, null, "OPEN");
        var next = new Tab(UUID.randomUUID(), 2, null, null, null, "OPEN");
        when(store.identify(scope, "+5511987654321", birth, null, null, null)).thenReturn(true);
        when(store.createTab(scope, "+5511987654321", now)).thenReturn(1L, 2L);
        when(store.tab(scope, 1, false)).thenReturn(first);
        when(store.tab(scope, 2, false)).thenReturn(next);
        assertEquals(first, service.createTab(scope, "(11) 98765-4321", birth, null, null, null));
        assertEquals(next, service.createTab(scope, "+55 11 98765-4321", birth, null, null, null));
        assertEquals(409, assertThrows(ResponseStatusException.class, () ->
                service.createTab(scope, "+5511987654321", birth.plusDays(1), null, null, null)).getStatusCode().value());
        verify(store, times(2)).createTab(scope, "+5511987654321", now);
        verifyNoInteractions(occupancy);
    }

    @Test
    void firstLinkOpensOccupancyAndOtherTableConflicts() {
        enable();
        var linkedOccupancy = UUID.randomUUID();
        when(store.lockTable(scope, 4)).thenReturn(true);
        when(store.tab(scope, 1, true)).thenReturn(new Tab(tabId, 1, null, null, null, "OPEN"),
                new Tab(tabId, 1, 4, linkedOccupancy, null, "OPEN"));
        when(occupancy.open(eq(scope), any(), eq(4), eq(now))).thenReturn(true);
        when(store.tab(scope, 1, false)).thenReturn(new Tab(tabId, 1, 4, linkedOccupancy, null, "OPEN"));
        assertEquals(4, service.link(scope, 4, 1).tableNumber());
        verify(occupancy).open(eq(scope), any(), eq(4), eq(now));
        verify(store).link(eq(tabId), any(), eq(4), eq(scope), eq(now));
        when(store.openOccupancy(scope, 4)).thenReturn(linkedOccupancy, UUID.randomUUID());
        assertEquals(linkedOccupancy, service.link(scope, 4, 1).occupancyId());
        assertEquals(409, assertThrows(ResponseStatusException.class, () -> service.link(scope, 4, 1)).getStatusCode().value());
        verify(store, times(1)).link(eq(tabId), any(), eq(4), eq(scope), eq(now));
    }

    @Test
    void cancellationKeepsItemsAndRejectsWhenStoreFindsSubmission() {
        var open = new Tab(tabId, 1, 4, UUID.randomUUID(), null, "OPEN");
        var cancelled = new Tab(tabId, 1, 4, open.occupancyId(), null, "CANCELLED");
        var item = new Item("Suco", "Sem açúcar", 1, java.math.BigDecimal.TEN);
        when(store.tab(scope, 1, true)).thenReturn(open);
        when(store.cancel(tabId, now, "pedido do cliente")).thenReturn(false, true);
        when(store.tab(scope, 1, false)).thenReturn(cancelled);
        when(store.items(tabId)).thenReturn(List.of(item));
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> service.cancel(scope, 1, "pedido do cliente")).getStatusCode().value());
        var detail = service.cancel(scope, 1, " pedido do cliente ");
        assertEquals(cancelled, detail.tab());
        assertEquals(List.of(item), detail.items());
    }

    private void enable() {
        ReflectionTestUtils.setField(service, "administrativeAttendance", true);
    }
}
