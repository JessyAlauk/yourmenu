package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.AlcoholAgePolicy;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore.CustomerSession;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore.FinancialTab;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore.Occupancy;
import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static br.com.yourmenu.order.core.exception.OrderException.Code.*;

@Service
public class OccupancyService {
    private final TemporaryServiceStore store;
    private final AlcoholAgePolicy agePolicy;
    private final Clock clock;
    @Value("${yourmenu.administrative-attendance.enabled:false}")
    private boolean administrativeAttendance;

    @Autowired
    private br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeAttendanceStore administrativeStore;

    public OccupancyService(TemporaryServiceStore store, AlcoholAgePolicy agePolicy, Clock clock) {
        this.store = store;
        this.agePolicy = agePolicy;
        this.clock = clock;
    }

    @Transactional
    public Occupancy open(UUID scope, int tableNumber) {
        if (administrativeAttendance) {
            throw new TableLinkRequiredException();
        }

        store.registerLegacyTable(scope, tableNumber);
        store.lockAttendanceTable(scope, tableNumber);

        var id = UUID.randomUUID();
        var now = now();
        if (!store.open(scope, id, tableNumber, now)) {
            throw new OrderException(TABLE_OCCUPIED, "The table already has an open occupancy");
        }

        return new Occupancy(id, tableNumber, now, null);
    }

    @Transactional
    public CustomerSession join(UUID scope, UUID occupancyId, String phone, LocalDate dateOfBirth) {
        var stableTable = administrativeAttendance ? store.tableForEntryCode(scope, occupancyId, true) : java.util.Optional.<Integer>empty();
        var occupancy = stableTable.isPresent()
                ? store.openForTable(scope, stableTable.get()).orElseGet(() -> createOccupancy(scope, stableTable.get()))
                : store.occupancy(scope, occupancyId, true).filter(found -> found.closedAt() == null)
                    .orElseThrow(() -> new OrderException(OCCUPANCY_NOT_FOUND, "The occupancy was not found"));
        occupancyId = occupancy.occupancyId();

        var normalized = normalize(phone);

        boolean adult = true;

        try {
            agePolicy.verify(dateOfBirth);
        } catch (OrderException age) {
            if (age.code() != AGE_REQUIREMENT_NOT_MET) {
                throw new OrderException(INVALID_REQUEST, "Invalid date of birth");
            }
            adult = false;
        }

        if (administrativeAttendance && !administrativeStore.identify(scope, normalized, dateOfBirth, null, null, null)) {
            throw new OrderException(PHONE_ACTIVE, "Customer data do not match");
        }

        var customer = UUID.randomUUID();

        if (!store.insertCustomer(scope, customer, occupancyId, normalized, adult)) {
            if (administrativeAttendance) {
                var existing = store.registration(scope, occupancyId, normalized).orElse(null);

                if (existing != null) {
                    var session = UUID.randomUUID();
                    store.createSession(session, existing.customerId(), now().plusDays(1));
                    return new CustomerSession(session, existing.tabId(), existing.tabNumber(), occupancyId, existing.adult(), scope);
                }
            }
            throw new OrderException(PHONE_ACTIVE, "The phone already has an active registration");
        }

        var tab = UUID.randomUUID();
        var now = now();
        var number = store.createTab(tab, customer, occupancy, now);

        if (administrativeAttendance) administrativeStore.arrival(tab, scope, now);

        var session = UUID.randomUUID();
        store.createSession(session, customer, now.plusDays(1));
        return new CustomerSession(session, tab, number, occupancyId, adult, scope);
    }

    @Transactional(readOnly = true)
    public Overview find(UUID scope, UUID id) {
        return overview(scope, load(scope, id, false));
    }

    @Transactional
    public Overview close(UUID scope, UUID id) {
        store.lockAttendanceTableForOccupancy(scope, id);

        var occupancy = load(scope, id, true);

        if (occupancy.closedAt() == null) {
            if (store.hasUndelivered(scope, id)) {
                throw new OrderException(ORDERS_PENDING, "Submitted orders still await delivery confirmation");
            }
            store.close(scope, id, now());
            occupancy = load(scope, id, false);
        }

        return overview(scope, occupancy);
    }

    @Transactional(readOnly = true)
    public int availability(UUID scope, UUID id) {
        if (administrativeAttendance) {
            var table = store.tableForEntryCode(scope, id, false);
            if (table.isPresent()) return table.get();
        }
        return store.occupancy(scope, id, false).filter(value -> value.closedAt() == null)
                .orElseThrow(() -> new OrderException(OCCUPANCY_NOT_FOUND, "The occupancy was not found")).tableNumber();
    }

    private Occupancy createOccupancy(UUID scope, int table) {
        var id = UUID.randomUUID();
        var openedAt = now();
        if (!store.open(scope, id, table, openedAt)) {
            throw new OrderException(TABLE_OCCUPIED, "The table already has an open occupancy");
        }
        return new Occupancy(id, table, openedAt, null);
    }

    private Overview overview(UUID scope, Occupancy occupancy) {
        return new Overview(occupancy.occupancyId(), occupancy.tableNumber(), occupancy.openedAt(),
                occupancy.closedAt(), store.occupancyTabs(scope, occupancy.occupancyId()));
    }

    private Occupancy load(UUID scope, UUID id, boolean lock) {
        return store.occupancy(scope, id, lock).orElseThrow(() -> new OrderException(OCCUPANCY_NOT_FOUND, "The occupancy was not found"));
    }

    public static void requireOpen(Occupancy occupancy) {
        if (occupancy.closedAt() != null) {
            throw new OrderException(OCCUPANCY_CLOSED, "The occupancy is closed");
        }
    }

    private OffsetDateTime now() {
        return OffsetDateTime.now(clock);
    }

    private String normalize(String raw) {
        var util = PhoneNumberUtil.getInstance();
        try {
            var input = util.parse(raw, "BR");
            if (util.isValidNumber(input)) {
                return util.format(input, PhoneNumberUtil.PhoneNumberFormat.E164);
            }
        } catch (NumberParseException ignored) {
            // The input is intentionally excluded from responses and logs.
        }
        throw new OrderException(INVALID_REQUEST, "Invalid phone number");
    }

    public static final class TableLinkRequiredException extends RuntimeException {
    }

    public record Overview(UUID occupancyId, int tableNumber, OffsetDateTime openedAt, OffsetDateTime closedAt,
                           List<FinancialTab> tabs) {}
}
