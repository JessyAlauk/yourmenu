package br.com.yourmenu.kitchen.persistence;

import br.com.yourmenu.kitchen.core.KitchenOrder;
import br.com.yourmenu.kitchen.core.OrderSubmitted;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class KitchenStore {
    private final JdbcClient jdbc;

    public KitchenStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public boolean insert(OrderSubmitted message, OffsetDateTime now) {
        int added = jdbc.sql("""
                INSERT INTO tb_kitchen_order (order_id, submission_event_id, table_number, received_at, revision, establishment_id)
                VALUES (:id, :event, :table, :received, 1, :establishment)
                ON CONFLICT DO NOTHING
                """).param("id", message.orderId()).param("event", message.eventId())
                .param("establishment", message.establishmentId()).param("table", message.tableNumber()).param("received", now).update();
        if (added == 0) {
            return false;
        }
        int position = 0;
        for (var item : message.items()) {
            jdbc.sql("""
                    INSERT INTO tb_kitchen_item (order_item_id, order_id, position, name, quantity, status)
                    VALUES (:item, :orderId, :position, :name, :quantity, 'PENDING')
                    """).param("item", item.orderItemId()).param("orderId", message.orderId())
                    .param("position", ++position).param("name", item.name()).param("quantity", item.quantity())
                    .update();
        }
        return true;
    }

    public Optional<KitchenOrder> find(UUID establishment, UUID id, boolean lock) {
        return jdbc.sql("""
                SELECT order_id, establishment_id, submission_event_id, table_number, received_at, revision
                FROM tb_kitchen_order WHERE order_id = :id AND establishment_id = :establishment
                """ + (lock ? " FOR UPDATE" : ""))
                .param("id", id).param("establishment", establishment).query(Header.class).optional().map(this::withItems);
    }

    public List<KitchenOrder> queue(UUID establishment) {
        return jdbc.sql("""
                SELECT order_id, establishment_id, submission_event_id, table_number, received_at, revision
                FROM tb_kitchen_order o
                WHERE o.establishment_id = :establishment AND EXISTS (SELECT 1 FROM tb_kitchen_item i WHERE i.order_id = o.order_id AND i.status <> 'DELIVERED')
                ORDER BY received_at, order_id
                """).param("establishment", establishment).query(Header.class).list().stream().map(this::withItems).toList();
    }

    private KitchenOrder withItems(Header header) {
        var items = jdbc.sql("""
                SELECT i.order_item_id, i.name, i.quantity, i.status, i.preparing_at, i.prepared_at, i.delivered_at
                FROM tb_kitchen_item i JOIN tb_kitchen_order o ON o.order_id = i.order_id
                WHERE i.order_id = :id AND o.establishment_id = :establishment ORDER BY i.position
                """).param("id", header.orderId()).param("establishment", header.establishmentId()).query((rs, index) -> new KitchenOrder.Item(
                rs.getObject("order_item_id", UUID.class), rs.getString("name"), rs.getInt("quantity"),
                KitchenOrder.Status.valueOf(rs.getString("status")), rs.getObject("preparing_at", OffsetDateTime.class),
                rs.getObject("prepared_at", OffsetDateTime.class), rs.getObject("delivered_at", OffsetDateTime.class)))
                .list();
        return new KitchenOrder(header.orderId(), header.establishmentId(), header.submissionEventId(), header.tableNumber(),
                header.receivedAt(), header.revision(), items);
    }

    public void advance(UUID establishment, UUID orderId, UUID itemId, KitchenOrder.Status next, OffsetDateTime now) {
        jdbc.sql("""
                UPDATE tb_kitchen_item SET status = :status,
                preparing_at = CASE WHEN :status = 'PREPARING' THEN :now ELSE preparing_at END,
                prepared_at = CASE WHEN :status = 'PREPARED' THEN :now ELSE prepared_at END,
                delivered_at = CASE WHEN :status = 'DELIVERED' THEN :now ELSE delivered_at END
                WHERE order_item_id = :item AND order_id = :orderId
                AND EXISTS (SELECT 1 FROM tb_kitchen_order WHERE order_id = :orderId AND establishment_id = :establishment)
                """).param("status", next.name()).param("now", now).param("item", itemId)
                .param("orderId", orderId).param("establishment", establishment).update();
        jdbc.sql("UPDATE tb_kitchen_order SET revision = revision + 1 WHERE order_id = :id AND establishment_id = :establishment")
                .param("id", orderId).param("establishment", establishment).update();
    }

    public void enqueue(UUID eventId, UUID orderId, long revision, String payload, OffsetDateTime now) {
        jdbc.sql("""
                INSERT INTO tb_kitchen_outbox (event_id, order_id, revision, payload, next_attempt_at)
                VALUES (:event, :orderId, :revision, :payload, :now)
                """).param("event", eventId).param("orderId", orderId).param("revision", revision)
                .param("payload", payload).param("now", now).update();
    }

    public List<Claim> claim(UUID token, OffsetDateTime now) {
        return jdbc.sql("""
                WITH pending AS (
                    SELECT event_id FROM tb_kitchen_outbox
                    WHERE published_at IS NULL AND next_attempt_at <= :now
                    AND (claim_until IS NULL OR claim_until <= :now)
                    ORDER BY next_attempt_at, event_id LIMIT 8 FOR UPDATE SKIP LOCKED
                )
                UPDATE tb_kitchen_outbox o SET claim_token = :token, claim_until = :until,
                    attempts = attempts + 1
                FROM pending WHERE o.event_id = pending.event_id
                RETURNING o.event_id, o.order_id, o.payload, o.attempts, o.next_attempt_at
                """).param("now", now).param("token", token).param("until", now.plusMinutes(2))
                .query(Claim.class).list();
    }

    public void published(UUID eventId, UUID token, OffsetDateTime now) {
        jdbc.sql("""
                UPDATE tb_kitchen_outbox SET published_at = :now, claim_token = NULL, claim_until = NULL
                WHERE event_id = :id AND claim_token = :token
                """).param("now", now).param("id", eventId).param("token", token).update();
    }

    public void retry(UUID eventId, UUID token, OffsetDateTime next) {
        jdbc.sql("""
                UPDATE tb_kitchen_outbox SET next_attempt_at = :next, claim_token = NULL, claim_until = NULL
                WHERE event_id = :id AND claim_token = :token
                """).param("next", next).param("id", eventId).param("token", token).update();
    }

    public record Header(UUID orderId, UUID establishmentId, UUID submissionEventId, int tableNumber, OffsetDateTime receivedAt, long revision) {}

    public record Claim(UUID eventId, UUID orderId, String payload, int attempts, OffsetDateTime nextAttemptAt) {}
}
