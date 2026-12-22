package br.com.yourmenu.order.dataprovider.database.gateway;

import br.com.yourmenu.order.core.domain.Establishment;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TemporaryServiceStore {
    private final JdbcClient jdbc;

    public TemporaryServiceStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Establishment> establishment(String slug) {
        return jdbc.sql("""
                SELECT establishment_id, slug, public_name FROM tb_establishment
                WHERE slug = :slug AND active
                """).param("slug", slug).query(Establishment.class).optional();
    }

    public boolean open(UUID scope, UUID id, int tableNumber, OffsetDateTime now) {
        return jdbc.sql("""
                INSERT INTO tb_occupancy (occupancy_id, table_number, opened_at, establishment_id)
                VALUES (:id, :tableNumber, :now, :scope) ON CONFLICT DO NOTHING
                """).param("id", id).param("tableNumber", tableNumber).param("now", now).param("scope", scope).update() == 1;
    }

    public Optional<Occupancy> occupancy(UUID scope, UUID id, boolean lock) {
        return jdbc.sql("""
                SELECT occupancy_id, table_number, opened_at, closed_at
                FROM tb_occupancy WHERE occupancy_id = :id AND establishment_id = :scope
                """ + (lock ? " FOR UPDATE" : "")).param("id", id).param("scope", scope).query(Occupancy.class).optional();
    }

    public Optional<Occupancy> lockForTab(UUID scope, UUID tabId) {
        return jdbc.sql("""
                SELECT o.occupancy_id, o.table_number, o.opened_at, o.closed_at
                FROM tb_occupancy o JOIN tb_tab t ON t.occupancy_id = o.occupancy_id
                WHERE t.tab_id = :tabId AND o.establishment_id = :scope FOR UPDATE OF o
                """).param("tabId", tabId).param("scope", scope).query(Occupancy.class).optional();
    }

    public boolean insertCustomer(UUID scope, UUID customerId, UUID occupancyId, String phone, boolean adult) {
        return jdbc.sql("""
                INSERT INTO tb_temporary_customer (customer_id, occupancy_id, phone, adult, establishment_id)
                VALUES (:customer, :occupancy, :phone, :adult, :scope) ON CONFLICT (establishment_id, phone) DO NOTHING
                """).param("customer", customerId).param("occupancy", occupancyId)
                .param("phone", phone).param("adult", adult).param("scope", scope).update() == 1;
    }

    public long createTab(UUID tab, UUID customer, Occupancy occupancy, OffsetDateTime now) {
        return jdbc.sql("""
                INSERT INTO tb_tab (tab_id, table_number, created_at, occupancy_id, temporary_customer_id)
                VALUES (:tab, :tableNumber, :now, :occupancy, :customer) RETURNING tab_number
                """).param("tab", tab).param("tableNumber", occupancy.tableNumber()).param("now", now)
                .param("occupancy", occupancy.occupancyId()).param("customer", customer)
                .query(Long.class).single();
    }

    public void createSession(UUID id, UUID customer, OffsetDateTime expires) {
        jdbc.sql("INSERT INTO tb_customer_session VALUES (:id, :customer, :expires)")
                .param("id", id).param("customer", customer).param("expires", expires).update();
    }

    public void revokeSession(UUID scope, UUID id) {
        jdbc.sql("DELETE FROM tb_customer_session s USING tb_temporary_customer c WHERE s.customer_id = c.customer_id AND s.session_id = :id AND c.establishment_id = :scope").param("id", id).param("scope", scope).update();
    }

    public Optional<CustomerSession> session(UUID scope, UUID id, OffsetDateTime now) {
        return jdbc.sql("""
                SELECT s.session_id, t.tab_id, t.tab_number, t.occupancy_id, c.adult, c.establishment_id
                FROM tb_customer_session s JOIN tb_temporary_customer c ON c.customer_id = s.customer_id
                JOIN tb_tab t ON t.temporary_customer_id = c.customer_id
                JOIN tb_occupancy o ON o.occupancy_id = t.occupancy_id
                WHERE s.session_id = :id AND c.establishment_id = :scope AND o.establishment_id = :scope AND s.expires_at > :now AND o.closed_at IS NULL
                """).param("id", id).param("scope", scope).param("now", now).query(CustomerSession.class).optional();
    }

    public Optional<Staff> staff(UUID scope, String username) {
        return jdbc.sql("SELECT username, password_hash, role, establishment_id FROM tb_staff_account WHERE username = :username AND establishment_id = :scope AND active")
                .param("username", username).param("scope", scope).query(Staff.class).optional();
    }

    public List<FinancialTab> occupancyTabs(UUID scope, UUID id) {
        return jdbc.sql("""
                SELECT t.tab_id, t.tab_number, o.table_number, o.closed_at,
                       CASE WHEN o.closed_at IS NOT NULL THEN t.closed_total
                            ELSE COALESCE((SELECT SUM(p.total) FROM tb_order p
                                WHERE p.tab_id = t.tab_id AND p.status = 'CLOSED'), 0)
                       END AS closed_total
                FROM tb_tab t JOIN tb_occupancy o ON o.occupancy_id = t.occupancy_id
                WHERE o.occupancy_id = :id AND o.establishment_id = :scope ORDER BY t.tab_number
                """).param("id", id).param("scope", scope).query(FinancialTab.class).list();
    }

    public boolean hasUndelivered(UUID scope, UUID id) {
        return jdbc.sql("""
                SELECT EXISTS (SELECT 1 FROM tb_order p JOIN tb_tab t ON t.tab_id = p.tab_id
                               JOIN tb_occupancy o ON o.occupancy_id = t.occupancy_id
                               WHERE t.occupancy_id = :id AND o.establishment_id = :scope AND p.status IN ('QUEUED', 'IN_KITCHEN'))
                """).param("id", id).param("scope", scope).query(Boolean.class).single();
    }

    public void close(UUID scope, UUID id, OffsetDateTime now) {
        var drafts = """
                SELECT p.order_id FROM tb_order p JOIN tb_tab t ON t.tab_id = p.tab_id
                JOIN tb_occupancy o ON o.occupancy_id = t.occupancy_id
                WHERE t.occupancy_id = :id AND o.establishment_id = :scope AND p.status = 'DRAFT'
                """;
        jdbc.sql("DELETE FROM tb_order_item WHERE order_id IN (" + drafts + ")").param("id", id).param("scope", scope).update();
        jdbc.sql("DELETE FROM tb_order WHERE order_id IN (" + drafts + ")").param("id", id).param("scope", scope).update();
        jdbc.sql("""
                UPDATE tb_tab t SET closed_total = COALESCE(
                    (SELECT SUM(p.total) FROM tb_order p WHERE p.tab_id = t.tab_id AND p.status = 'CLOSED'), 0)
                WHERE t.occupancy_id = :id AND EXISTS (SELECT 1 FROM tb_occupancy WHERE occupancy_id = :id AND establishment_id = :scope)
                """).param("id", id).param("scope", scope).update();
        jdbc.sql("DELETE FROM tb_temporary_customer WHERE occupancy_id = :id AND establishment_id = :scope").param("id", id).param("scope", scope).update();
        jdbc.sql("UPDATE tb_occupancy SET closed_at = :now WHERE occupancy_id = :id AND establishment_id = :scope")
                .param("id", id).param("scope", scope).param("now", now).update();
    }

    public Optional<UUID> tabOfOrder(UUID scope, UUID orderId) {
        return jdbc.sql("SELECT p.tab_id FROM tb_order p JOIN tb_tab t ON t.tab_id = p.tab_id JOIN tb_occupancy o ON o.occupancy_id = t.occupancy_id WHERE p.order_id = :id AND o.establishment_id = :scope")
                .param("id", orderId).param("scope", scope).query(UUID.class).optional();
    }

    public BigDecimal committedTotal(UUID scope, UUID tabId) {
        return jdbc.sql("""
                SELECT COALESCE(SUM(total), 0.00) FROM tb_order
                WHERE tab_id = :id AND status <> 'DRAFT' AND EXISTS (
                    SELECT 1 FROM tb_tab t JOIN tb_occupancy o ON o.occupancy_id = t.occupancy_id
                    WHERE t.tab_id = :id AND o.establishment_id = :scope)
                """).param("id", tabId).param("scope", scope).query(BigDecimal.class).single();
    }

    public boolean recordProgress(UUID eventId, UUID orderId, long revision) {
        return jdbc.sql("""
                INSERT INTO tb_order_kitchen_progress_inbox VALUES (:id, :orderId, :revision)
                ON CONFLICT DO NOTHING
                """).param("id", eventId).param("orderId", orderId).param("revision", revision).update() == 1;
    }

    public record Occupancy(UUID occupancyId, int tableNumber, OffsetDateTime openedAt, OffsetDateTime closedAt) {}

    public record CustomerSession(UUID sessionId, UUID tabId, long tabNumber, UUID occupancyId, boolean adult, UUID establishmentId) {}

    public record Staff(String username, String passwordHash, String role, UUID establishmentId) {}

    public Optional<FinancialTab> findFinancialTab(UUID scope, long number, boolean lock) {
        var sql = """
                SELECT t.tab_id, t.tab_number, o.table_number, o.closed_at, t.closed_total
                FROM tb_tab t JOIN tb_occupancy o ON o.occupancy_id = t.occupancy_id
                WHERE t.tab_number = :number AND o.establishment_id = :scope
                """;
        return jdbc.sql(lock ? sql + " FOR UPDATE OF t" : sql)
                .param("number", number).param("scope", scope)
                .query(FinancialTab.class)
                .optional();
    }

    public List<HistoricalItem> findDeliveredItems(UUID scope, UUID tabId) {
        return jdbc.sql("""
                SELECT i.name, i.quantity, i.unit_price
                FROM tb_order o JOIN tb_order_item i ON i.order_id = o.order_id
                JOIN tb_tab t ON t.tab_id = o.tab_id JOIN tb_occupancy e ON e.occupancy_id = t.occupancy_id
                WHERE o.tab_id = :tabId AND e.establishment_id = :scope AND o.status = 'CLOSED'
                ORDER BY o.created_at, o.order_id, i.position
                """)
                .param("tabId", tabId).param("scope", scope)
                .query(HistoricalItem.class)
                .list();
    }

    public Optional<Payment> findPayment(UUID scope, UUID tabId) {
        return jdbc.sql("""
                SELECT p.amount, p.paid_at, a.username AS administrator
                FROM tb_external_payment p JOIN tb_staff_account a ON a.staff_id = p.staff_id
                JOIN tb_tab t ON t.tab_id = p.tab_id JOIN tb_occupancy o ON o.occupancy_id = t.occupancy_id
                WHERE p.tab_id = :tabId AND o.establishment_id = :scope
                """)
                .param("tabId", tabId).param("scope", scope)
                .query(Payment.class)
                .optional();
    }

    public void recordPayment(UUID scope, UUID tabId, BigDecimal amount, OffsetDateTime paidAt, String administrator) {
        jdbc.sql("""
                INSERT INTO tb_external_payment (tab_id, amount, paid_at, staff_id)
                SELECT t.tab_id, :amount, :paidAt, a.staff_id
                FROM tb_tab t JOIN tb_occupancy o ON o.occupancy_id = t.occupancy_id
                JOIN tb_staff_account a ON a.establishment_id = o.establishment_id
                WHERE t.tab_id = :tabId AND o.establishment_id = :scope
                    AND a.username = :administrator AND a.active AND a.role = 'ADMIN'
                """)
                .param("tabId", tabId).param("scope", scope)
                .param("amount", amount)
                .param("paidAt", paidAt)
                .param("administrator", administrator)
                .update();
    }

    public record FinancialTab(UUID tabId, long tabNumber, int tableNumber,
                               OffsetDateTime closedAt, BigDecimal closedTotal) {}

    public record HistoricalItem(String name, int quantity, BigDecimal unitPrice) {}

    public record Payment(BigDecimal amount, OffsetDateTime paidAt, String administrator) {}
}
