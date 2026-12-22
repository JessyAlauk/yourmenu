package br.com.yourmenu.order.integration;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;

import java.sql.DriverManager;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EstablishmentMigrationIT {
    @Test
    void v6PreservesAnUnassignedLegacyOccupancy() throws Exception {
        var url = IntegrationSupport.environment("ORDER_TEST_DB_URL");
        var user = IntegrationSupport.environment("ORDER_TEST_DB_USER");
        var password = IntegrationSupport.environment("ORDER_TEST_DB_PASSWORD");
        var schema = "migration_" + UUID.randomUUID().toString().replace("-", "");
        var configuration = Flyway.configure().dataSource(url, user, password).schemas(schema);
        try (var connection = DriverManager.getConnection(url, user, password); var sql = connection.createStatement()) {
            try {
                configuration.target("5").load().migrate();
                sql.executeUpdate("INSERT INTO " + schema + ".tb_occupancy(occupancy_id,table_number,opened_at) "
                        + "VALUES (gen_random_uuid(),7,now())");
                configuration.target("6").load().migrate();
                try (var rows = sql.executeQuery("SELECT table_number, establishment_id FROM " + schema + ".tb_occupancy")) {
                    assertTrue(rows.next());
                    assertEquals(7, rows.getInt(1));
                    assertNull(rows.getObject(2));
                    assertFalse(rows.next());
                }
            } finally {
                sql.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
            }
        }
    }
}
