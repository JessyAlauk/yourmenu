package br.com.yourmenu.kitchen.integration;

import br.com.yourmenu.kitchen.KitchenServiceApplication;
import br.com.yourmenu.kitchen.core.KitchenService;
import br.com.yourmenu.kitchen.core.OrderSubmitted;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.DriverManager;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class KitchenPersistenceIT {
    @Test
    void deduplicatesSubmissionsInPostgresAndProtectsTheInternalQueue() throws Exception {
        var url = environment("KITCHEN_TEST_DB_URL");
        var user = environment("KITCHEN_TEST_DB_USER");
        var password = environment("KITCHEN_TEST_DB_PASSWORD");
        var schema = "testing_" + UUID.randomUUID().toString().replace("-", "");
        try (var sql = DriverManager.getConnection(url, user, password); var statement = sql.createStatement()) {
            statement.execute("CREATE SCHEMA " + schema);
            try (var app = new SpringApplicationBuilder(KitchenServiceApplication.class).run(
                    "--spring.profiles.active=integration", "--server.port=0",
                    "--spring.datasource.url=" + url + (url.contains("?") ? "&" : "?") + "currentSchema=" + schema,
                    "--spring.datasource.username=" + user, "--spring.datasource.password=" + password)) {
                var scope = UUID.randomUUID();
                var order = UUID.randomUUID();
                var event = new OrderSubmitted(UUID.randomUUID(), "OrderSubmitted", 2, Instant.now(), scope, order,
                        UUID.randomUUID(), 12, List.of(new OrderSubmitted.Item(UUID.randomUUID(), UUID.randomUUID(),
                        "Prato", false, 1)));
                var service = app.getBean(KitchenService.class);
                service.receive(event);
                service.receive(event);
                var jdbc = app.getBean(JdbcTemplate.class);
                assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM tb_kitchen_order", Integer.class));
                assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM tb_kitchen_outbox", Integer.class));

                int port = ((WebServerApplicationContext) app).getWebServer().getPort();
                var endpoint = URI.create("http://127.0.0.1:" + port + "/internal/establishments/" + scope + "/kitchen/orders");
                try (var client = HttpClient.newHttpClient()) {
                    var denied = client.send(HttpRequest.newBuilder(endpoint).build(), HttpResponse.BodyHandlers.ofString());
                    assertEquals(401, denied.statusCode());
                    var allowed = client.send(HttpRequest.newBuilder(endpoint)
                            .header("Authorization", "Bearer integration-only-bearer").build(), HttpResponse.BodyHandlers.ofString());
                    assertEquals(200, allowed.statusCode());
                    assertTrue(allowed.body().contains(order.toString()));
                    var other = URI.create(endpoint.toString().replace(scope.toString(), UUID.randomUUID().toString()));
                    var isolated = client.send(HttpRequest.newBuilder(other)
                            .header("Authorization", "Bearer integration-only-bearer").build(), HttpResponse.BodyHandlers.ofString());
                    assertEquals(200, isolated.statusCode());
                    assertEquals("[]", isolated.body());
                }
            } finally {
                statement.execute("DROP SCHEMA " + schema + " CASCADE");
            }
        }
    }

    private String environment(String name) {
        var value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set " + name + " to an isolated integration service");
        }
        return value;
    }
}
