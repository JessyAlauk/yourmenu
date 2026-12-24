package br.com.yourmenu.order.dataprovider.database.gateway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class AdministrativeAttendanceStore {
    private static final String TAB_SELECT = """
            SELECT t.tab_id, t.tab_number, t.table_number, t.occupancy_id, t.closed_total,
                CASE WHEN t.cancelled_at IS NOT NULL THEN 'CANCELLED'
                    WHEN p.tab_id IS NOT NULL THEN 'PAID'
                    WHEN o.closed_at IS NOT NULL THEN 'AWAITING_PAYMENT' ELSE 'OPEN' END AS status
            FROM tb_tab t LEFT JOIN tb_occupancy o USING (occupancy_id) LEFT JOIN tb_external_payment p USING (tab_id)
            WHERE coalesce(t.establishment_id, o.establishment_id) = :scope
            """;
    private final JdbcClient jdbc;

    public AdministrativeAttendanceStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Table> tables(UUID scope) {
        return jdbc.sql("""
                SELECT t.table_number AS number, t.entry_code,
                    o.occupancy_id IS NULL AS available, o.occupancy_id
                FROM tb_administrative_table t
                LEFT JOIN tb_occupancy o ON o.establishment_id = t.establishment_id
                    AND o.table_number = t.table_number AND o.closed_at IS NULL
                WHERE t.establishment_id = :scope AND t.active
                ORDER BY t.table_number
                """).param("scope", scope).query(Table.class).list();
    }

    public List<Table> createTables(UUID scope, int quantity) {
        return jdbc.sql("""
                WITH counter AS (
                    INSERT INTO tb_table_counter (establishment_id, last_number) VALUES (:scope, :quantity)
                    ON CONFLICT (establishment_id) DO UPDATE
                    SET last_number = tb_table_counter.last_number + :quantity RETURNING last_number
                ), inserted AS (
                    INSERT INTO tb_administrative_table (establishment_id, table_number)
                    SELECT :scope, generate_series(last_number - :quantity + 1, last_number) FROM counter
                    RETURNING table_number, entry_code
                )
                SELECT table_number AS number, entry_code, true AS available, NULL::uuid AS occupancy_id
                FROM inserted ORDER BY table_number
                """).param("scope", scope).param("quantity", quantity).query(Table.class).list();
    }

    public boolean lockTable(UUID scope, int number) {
        return jdbc.sql("""
                SELECT table_number FROM tb_administrative_table
                WHERE establishment_id = :scope AND table_number = :number AND active FOR UPDATE
                """).param("scope", scope).param("number", number).query(Integer.class).optional().isPresent();
    }

    public UUID openOccupancy(UUID scope, int number) {
        return jdbc.sql("""
                SELECT occupancy_id FROM tb_occupancy WHERE establishment_id = :scope
                    AND table_number = :number AND closed_at IS NULL FOR UPDATE
                """).param("scope", scope).param("number", number).query(UUID.class).optional().orElse(null);
    }

    public void deactivate(UUID scope, int number) {
        jdbc.sql("UPDATE tb_administrative_table SET active = false WHERE establishment_id = :scope AND table_number = :number")
                .param("scope", scope).param("number", number).update();
    }

    public boolean identify(UUID scope, String phone, LocalDate dob, String first, String last, String email) {
        return jdbc.sql("""
                INSERT INTO tb_customer_identity (establishment_id, phone, date_of_birth, first_name, last_name, email)
                VALUES (:scope, :phone, :dob, :first, :last, :email)
                ON CONFLICT (establishment_id, phone) DO UPDATE
                SET first_name = coalesce(excluded.first_name, tb_customer_identity.first_name),
                    last_name = coalesce(excluded.last_name, tb_customer_identity.last_name),
                    email = coalesce(excluded.email, tb_customer_identity.email)
                WHERE tb_customer_identity.date_of_birth = excluded.date_of_birth
                """).param("scope", scope).param("phone", phone).param("dob", dob).param("first", first)
                .param("last", last).param("email", email).update() == 1;
    }

    public long createTab(UUID scope, String phone, OffsetDateTime now) {
        return jdbc.sql("""
                INSERT INTO tb_tab (tab_id, establishment_id, identity_phone, created_at)
                VALUES (:id, :scope, :phone, :now) RETURNING tab_number
                """).param("id", UUID.randomUUID()).param("scope", scope).param("phone", phone)
                .param("now", now).query(Long.class).single();
    }

    public Tab tab(UUID scope, long number, boolean lock) {
        return jdbc.sql(TAB_SELECT + " AND t.tab_number = :number" + (lock ? " FOR UPDATE OF t" : ""))
                .param("scope", scope).param("number", number).query(Tab.class).optional().orElse(null);
    }

    public List<Tab> tabs(UUID scope, Long number, String status, long offset, int limit) {
        return jdbc.sql("SELECT * FROM (" + TAB_SELECT + """
                ) visible WHERE (CAST(:number AS bigint) IS NULL OR tab_number = :number)
                AND (CAST(:status AS text) IS NULL OR status = :status)
                ORDER BY tab_number DESC LIMIT :limit OFFSET :offset
                """).param("scope", scope).param("number", number).param("status", status)
                .param("limit", limit).param("offset", offset).query(Tab.class).list();
    }

    public void link(UUID tab, UUID occupancy, int table, UUID scope, OffsetDateTime now) {
        jdbc.sql("UPDATE tb_tab SET occupancy_id = :occupancy, table_number = :table WHERE tab_id = :tab")
                .param("occupancy", occupancy).param("table", table).param("tab", tab).update();
        arrival(tab, scope, now);
    }

    public void arrival(UUID tab, UUID scope, OffsetDateTime now) {
        jdbc.sql("""
                INSERT INTO tb_customer_arrival (tab_id, establishment_id, arrived_at)
                VALUES (:tab, :scope, :now) ON CONFLICT (tab_id) DO NOTHING
                """).param("tab", tab).param("scope", scope).param("now", now).update();
    }

    public boolean cancel(UUID id, OffsetDateTime now, String reason) {
        return jdbc.sql("""
                UPDATE tb_tab SET cancelled_at = :now, cancellation_reason = :reason
                WHERE tab_id = :id AND cancelled_at IS NULL
                    AND NOT EXISTS (SELECT 1 FROM tb_order WHERE tab_id = :id AND queued_at IS NOT NULL)
                """).param("id", id).param("now", now).param("reason", reason).update() == 1;
    }

    public List<Item> items(UUID id) {
        return jdbc.sql("""
                SELECT i.name, i.description, i.quantity, i.unit_price
                FROM tb_order_item i JOIN tb_order o USING (order_id)
                WHERE o.tab_id = :id ORDER BY o.created_at, o.order_id, i.position
                """).param("id", id).query(Item.class).list();
    }

    public record Table(int number, UUID entryCode, boolean available, UUID occupancyId) {
    }
    public record Tab(UUID tabId, long tabNumber, Integer tableNumber, UUID occupancyId, BigDecimal closedTotal,
                      String status) {}
    public record Item(String name, String description, int quantity, BigDecimal unitPrice) {}
}
