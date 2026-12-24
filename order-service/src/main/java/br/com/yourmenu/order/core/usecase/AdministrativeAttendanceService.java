package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeAttendanceStore;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeAttendanceStore.Item;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeAttendanceStore.Tab;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeAttendanceStore.Table;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore;
import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdministrativeAttendanceService {
    private final AdministrativeAttendanceStore store;
    private final TemporaryServiceStore occupancy;
    private final Clock clock;
    @org.springframework.beans.factory.annotation.Value("${yourmenu.administrative-attendance.enabled:false}")
    private boolean administrativeAttendance;

    public AdministrativeAttendanceService(AdministrativeAttendanceStore store, TemporaryServiceStore occupancy, Clock clock) {
        this.store = store;
        this.occupancy = occupancy;
        this.clock = clock;
    }

    public List<Table> tables(UUID scope) {
        return store.tables(scope);
    }

    @Transactional
    public List<Table> createTables(UUID scope, int quantity) {
        if (quantity < 1 || quantity > 200) throw error(HttpStatus.BAD_REQUEST, "Quantidade inválida");
        return store.createTables(scope, quantity);
    }

    @Transactional
    public void deactivate(UUID scope, int number) {
        requireTable(scope, number);
        if (store.openOccupancy(scope, number) != null) throw error(HttpStatus.CONFLICT, "Mesa em atendimento");
        store.deactivate(scope, number);
    }

    @Transactional
    public Tab createTab(UUID scope, String rawPhone, LocalDate dob, String first, String last, String email) {
        requireAdministrativeAttendance();
        var phone = normalizedPhone(rawPhone);
        if (dob == null || dob.isAfter(LocalDate.now(clock))) throw error(HttpStatus.BAD_REQUEST, "Nascimento inválido");
        if (!store.identify(scope, phone, dob, first, last, email)) throw error(HttpStatus.CONFLICT, "Nascimento divergente");
        return find(scope, store.createTab(scope, phone, now()), false);
    }

    @Transactional
    public Tab link(UUID scope, int number, long tabNumber) {
        requireAdministrativeAttendance();
        requireTable(scope, number);
        var active = store.openOccupancy(scope, number);
        var tab = find(scope, tabNumber, true);
        if (!"OPEN".equals(tab.status())) throw error(HttpStatus.CONFLICT, "Comanda não está aberta");
        if (tab.occupancyId() != null) {
            if (tab.occupancyId().equals(active)) return tab;
            throw error(HttpStatus.CONFLICT, "Comanda vinculada a outra mesa");
        }
        if (active == null) {
            active = UUID.randomUUID();
            if (!occupancy.open(scope, active, number, now())) throw error(HttpStatus.CONFLICT, "Mesa ocupada");
        }
        store.link(tab.tabId(), active, number, scope, now());
        return find(scope, tabNumber, false);
    }

    public List<Tab> tabs(UUID scope, Long number, String status, int page, int limit) {
        if (page < 0 || limit < 1 || limit > 200 || (status != null &&
                !Set.of("OPEN","AWAITING_PAYMENT","PAID","CANCELLED").contains(status))) {
            throw error(HttpStatus.BAD_REQUEST, "Filtro inválido");
        }
        return store.tabs(scope, number, status, (long) page * limit, limit);
    }

    public Detail detail(UUID scope, long number) {
        var tab = find(scope, number, false);
        return new Detail(tab, store.items(tab.tabId()));
    }

    @Transactional
    public Detail cancel(UUID scope, long number, String reason) {
        if (reason == null || reason.isBlank() || reason.length() > 500) {
            throw error(HttpStatus.BAD_REQUEST, "Motivo inválido");
        }
        var tab = find(scope, number, true);
        if (!"OPEN".equals(tab.status()) || !store.cancel(tab.tabId(), now(), reason.trim())) {
            throw error(HttpStatus.CONFLICT, "Comanda não pode ser cancelada");
        }
        return detail(scope, number);
    }

    private void requireAdministrativeAttendance() {
        if (!administrativeAttendance) {
            throw error(HttpStatus.CONFLICT, "Novo fluxo de atendimento ainda não ativado");
        }
    }

    private Tab find(UUID scope, long number, boolean lock) {
        var tab = store.tab(scope, number, lock);
        if (tab == null) throw error(HttpStatus.NOT_FOUND, "Comanda não encontrada");
        return tab;
    }

    private void requireTable(UUID scope, int number) {
        if (!store.lockTable(scope, number)) throw error(HttpStatus.NOT_FOUND, "Mesa não encontrada");
    }

    private static String normalizedPhone(String value) {
        var util = PhoneNumberUtil.getInstance();
        try {
            var phone = util.parse(value, "BR");
            if (util.isValidNumber(phone)) return util.format(phone, PhoneNumberUtil.PhoneNumberFormat.E164);
        } catch (NumberParseException ignored) {
            // Avoid echoing raw phone numbers.
        }
        throw error(HttpStatus.BAD_REQUEST, "Telefone inválido");
    }

    private OffsetDateTime now() {
        return OffsetDateTime.now(clock);
    }

    private static ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }

    public record Detail(Tab tab, List<Item> items) {}
}
