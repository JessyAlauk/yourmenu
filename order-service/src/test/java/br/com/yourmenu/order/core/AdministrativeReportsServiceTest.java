package br.com.yourmenu.order.core;

import br.com.yourmenu.order.core.usecase.AdministrativeReportsService;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeReportsStore;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeReportsStore.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdministrativeReportsServiceTest {
    private final UUID scope = UUID.randomUUID();
    private final String zone = "America/Sao_Paulo";
    private final LocalDate today = LocalDate.of(2026, 12, 22);
    private final AdministrativeReportsStore store = mock(AdministrativeReportsStore.class);
    private final AdministrativeReportsService service = new AdministrativeReportsService(store,
            Clock.fixed(Instant.parse("2026-12-23T01:00:00Z"), ZoneOffset.UTC));

    @Test
    void rejectsFutureLocalDatesAndReversedRanges() {
        when(store.timeZone(scope)).thenReturn(zone);
        assertEquals(400, assertThrows(ResponseStatusException.class,
                () -> service.report(scope, today, today.plusDays(1))).getStatusCode().value());
        assertEquals(400, assertThrows(ResponseStatusException.class,
                () -> service.report(scope, today, today.minusDays(1))).getStatusCode().value());
        verify(store, never()).entries(any(), any(), any(), any());
    }

    @Test
    void usesInclusiveLocalDayAndSumsOnlyConfirmedEntryRows() {
        when(store.timeZone(scope)).thenReturn(zone);
        var start = OffsetDateTime.parse("2026-12-22T00:00:00-03:00");
        var end = start.plusDays(1);
        when(store.traffic(scope, zone, start, end)).thenReturn(List.of(new Hour(16, 2), new Hour(14, 2)));
        var entries = List.of(new Entry(today, new BigDecimal("20.10")), new Entry(today, new BigDecimal("10.25")));
        when(store.entries(scope, zone, start, end)).thenReturn(entries);
        var report = service.report(scope, today, today);
        assertEquals(new Hour(14, 2), report.peak());
        assertEquals(new BigDecimal("30.35"), report.cashEntries().total());
        assertEquals(entries, report.cashEntries().entries());
        assertEquals(List.of("total", "entries"), Arrays.stream(report.cashEntries().getClass().getRecordComponents())
                .map(java.lang.reflect.RecordComponent::getName).toList());
        verify(store).products(scope, start, end);
    }
}
