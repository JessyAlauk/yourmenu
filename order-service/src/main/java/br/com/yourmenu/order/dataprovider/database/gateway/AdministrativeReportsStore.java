package br.com.yourmenu.order.dataprovider.database.gateway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class AdministrativeReportsStore {
    private final JdbcClient jdbc;

    public AdministrativeReportsStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public String timeZone(UUID establishment) {
        return jdbc.sql("SELECT time_zone FROM tb_establishment WHERE establishment_id = :id")
                .param("id", establishment).query(String.class).single();
    }

    public List<Hour> traffic(UUID establishment, String zone, OffsetDateTime start, OffsetDateTime end) {
        return jdbc.sql("""
                SELECT extract(hour FROM arrived_at AT TIME ZONE :zone)::int AS hour, count(*) AS total
                FROM tb_customer_arrival
                WHERE establishment_id = :id AND arrived_at >= :start AND arrived_at < :end
                GROUP BY 1 ORDER BY 1
                """).param("zone", zone).param("id", establishment).param("start", start).param("end", end)
                .query((rs, row) -> new Hour(rs.getInt("hour"), rs.getLong("total"))).list();
    }

    public List<Product> products(UUID establishment, OffsetDateTime start, OffsetDateTime end) {
        return jdbc.sql("""
                SELECT item.menu_item_id,
                    (array_agg(item.name ORDER BY item.delivered_at DESC, item.order_item_id))[1] AS name,
                    sum(item.quantity) AS units
                FROM tb_order_item item JOIN tb_order ord USING (order_id)
                JOIN tb_tab tab USING (tab_id)
                LEFT JOIN tb_occupancy occupancy USING (occupancy_id)
                WHERE coalesce(tab.establishment_id, occupancy.establishment_id) = :id
                    AND tab.cancelled_at IS NULL AND item.delivered_at >= :start AND item.delivered_at < :end
                GROUP BY item.menu_item_id ORDER BY units DESC, name, item.menu_item_id
                """).param("id", establishment).param("start", start).param("end", end)
                .query((rs, row) -> new Product(rs.getObject("menu_item_id", UUID.class), rs.getString("name"), rs.getLong("units"))).list();
    }

    public List<Entry> entries(UUID establishment, String zone, OffsetDateTime start, OffsetDateTime end) {
        return jdbc.sql("""
                SELECT (payment.paid_at AT TIME ZONE :zone)::date AS day, sum(payment.amount) AS total
                FROM tb_external_payment payment JOIN tb_tab tab USING (tab_id)
                LEFT JOIN tb_occupancy occupancy USING (occupancy_id)
                WHERE coalesce(tab.establishment_id, occupancy.establishment_id) = :id
                    AND tab.cancelled_at IS NULL AND payment.paid_at >= :start AND payment.paid_at < :end
                GROUP BY 1 ORDER BY 1
                """).param("zone", zone).param("id", establishment).param("start", start).param("end", end)
                .query((rs, row) -> new Entry(rs.getObject("day", LocalDate.class), rs.getBigDecimal("total"))).list();
    }

    public record Hour(int hour, long total) {}
    public record Product(UUID menuItemId, String name, long units) {}
    public record Entry(LocalDate date, BigDecimal total) {}
}
