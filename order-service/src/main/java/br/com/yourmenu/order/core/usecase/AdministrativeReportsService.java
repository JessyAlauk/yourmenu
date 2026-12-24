package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeReportsStore;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeReportsStore.Entry;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeReportsStore.Hour;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeReportsStore.Product;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdministrativeReportsService {
    private final AdministrativeReportsStore store;
    private final Clock clock;

    public AdministrativeReportsService(AdministrativeReportsStore store, Clock clock) {
        this.store = store;
        this.clock = clock;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Report report(UUID establishment, LocalDate from, LocalDate to) {
        var zone = ZoneId.of(store.timeZone(establishment));
        if (from == null || to == null || to.isBefore(from) || to.isAfter(LocalDate.now(clock.withZone(zone)))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Intervalo de datas inválido");
        }
        var start = from.atStartOfDay(zone).toOffsetDateTime();
        var end = to.plusDays(1).atStartOfDay(zone).toOffsetDateTime();
        var traffic = store.traffic(establishment, zone.getId(), start, end);
        var peak = traffic.stream().max(Comparator.comparingLong(Hour::total)
                .thenComparing(Comparator.comparingInt(Hour::hour).reversed())).orElse(null);
        var products = store.products(establishment, start, end);
        var entries = store.entries(establishment, zone.getId(), start, end);
        var total = entries.stream().map(Entry::total).reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
        return new Report(zone.getId(), traffic, peak, products, new CashEntries(total, entries));
    }

    public record Report(String timeZone, List<Hour> trafficByHour, Hour peak, List<Product> products,
                         CashEntries cashEntries) {}
    public record CashEntries(BigDecimal total, List<Entry> entries) {}
}
