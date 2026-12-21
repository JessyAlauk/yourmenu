package br.com.yourmenu.order.integration;

import br.com.yourmenu.order.OrderServiceApplication;
import com.sun.net.httpserver.HttpServer;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

final class IntegrationSupport implements AutoCloseable {
    static final Instant NOW = Instant.parse("2026-06-04T12:00:00Z");
    static final String BURGER = "a49a137b-2e09-4f6e-bf45-135020b91101";
    static final String FRIES = "a49a137b-2e09-4f6e-bf45-135020b91102";
    static final String BEER = "a49a137b-2e09-4f6e-bf45-135020b91104";
    static final UUID CUSTOMER_ID = UUID.fromString("857226d9-068c-4a29-8102-2f9db57c310f");

    final ConfigurableApplicationContext context;
    final JdbcTemplate jdbc;
    final TestClock clock;
    private final HttpServer customer;
    private final AtomicReference<CustomerResponse> customerResponse = new AtomicReference<>(validCustomer("1990-06-04"));
    private final int port;

    IntegrationSupport(String... overrides) throws Exception {
        customer = startCustomer();
        var url = "jdbc:h2:mem:order-integration-" + UUID.randomUUID()
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1";
        var args = new ArrayList<>(List.of("--spring.profiles.active=integration",
                "--server.port=0", "--spring.datasource.url=" + url,
                "--spring.datasource.driver-class-name=org.h2.Driver", "--spring.datasource.username=sa",
                "--spring.datasource.password=", "--spring.flyway.url=" + url,
                "--spring.flyway.user=sa", "--spring.flyway.password=",
                "--order.customer-service-base-url=http://127.0.0.1:" + customer.getAddress().getPort()));
        args.addAll(List.of(overrides));
        ConfigurableApplicationContext started = null;
        try {
            started = new SpringApplicationBuilder(OrderServiceApplication.class, ClockConfig.class)
                    .run(args.toArray(String[]::new));
            context = started;
            port = ((WebServerApplicationContext) context).getWebServer().getPort();
            var dataSource = context.getBean(DataSource.class);
            try (var connection = dataSource.getConnection()) {
                var metadata = connection.getMetaData();
                assertEquals("H2", metadata.getDatabaseProductName());
                assertTrue(metadata.getDatabaseProductVersion().startsWith("2.4.240"));
                assertTrue(metadata.getURL().startsWith("jdbc:h2:mem:order-integration-"));
                System.out.printf("Integration database: %s %s in memory%n",
                        metadata.getDatabaseProductName(), metadata.getDatabaseProductVersion());
            }
            jdbc = new JdbcTemplate(dataSource);
            assertEquals(3, jdbc.queryForObject("select count(*) from flyway_schema_history where success and version is not null", Integer.class));
            assertEquals(4, count("tb_menu_item"));
            clock = context.getBean(TestClock.class);
        } catch (Exception | AssertionError failure) {
            if (started != null) {
                started.close();
            }
            customer.stop(0);
            throw failure;
        }
    }

    RequestSpecification http() {
        return given().baseUri("http://127.0.0.1").port(port).contentType(ContentType.JSON);
    }

    void reset() {
        for (var table : List.of("tb_kitchen_inbox", "tb_order_outbox", "tb_order_item", "tb_order", "tb_tab")) {
            jdbc.update("delete from " + table);
        }
        clock.set(NOW);
        customerResponse.set(validCustomer("1990-06-04"));
    }

    int count(String table) {
        return jdbc.queryForObject("select count(*) from " + table, Integer.class);
    }

    void customerBirthDate(String date) {
        customerResponse.set(validCustomer(date));
    }

    void customerFailure(int status, String body) {
        customerResponse.set(new CustomerResponse(status, body));
    }

    String createTab() {
        return http().body(Map.of("customerId", CUSTOMER_ID, "tableNumber", 12))
                .post("/tabs").then().statusCode(201).extract().path("tabId");
    }

    String createOrder(String tabId, String... menuItems) {
        var items = List.of(menuItems).stream().map(item -> Map.of("menuItemId", item, "quantity", 1)).toList();
        return http().body(Map.of("items", items)).post("/tabs/{id}/orders", tabId)
                .then().statusCode(201).extract().path("orderId");
    }

    Response submit(String orderId) {
        return http().post("/orders/{id}/submit", orderId);
    }

    Response order(String orderId) {
        return http().get("/orders/{id}", orderId);
    }

    Response transition(String orderId, String itemId, String status) {
        return http().body(Map.of("status", status)).patch("/orders/{order}/items/{item}/status", orderId, itemId);
    }

    @Override
    public void close() {
        try {
            context.close();
        } finally {
            customer.stop(0);
        }
    }

    private HttpServer startCustomer() {
        try {
            var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/customers/", exchange -> {
                var response = exchange.getRequestURI().getPath().equals("/customers/" + CUSTOMER_ID)
                        ? customerResponse.get() : new CustomerResponse(404, "{}");
                var bytes = response.body().getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(response.status(), bytes.length);
                try (var output = exchange.getResponseBody()) {
                    output.write(bytes);
                }
            });
            server.start();
            return server;
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    private static CustomerResponse validCustomer(String date) {
        return new CustomerResponse(200, """
                {"customerId":"%s","dateOfBirth":"%s"}
                """.formatted(CUSTOMER_ID, date));
    }

    private record CustomerResponse(int status, String body) {}

    static final class TestClock extends Clock {
        private final AtomicReference<Instant> now = new AtomicReference<>(NOW);

        void set(Instant instant) {
            now.set(instant);
        }

        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return Clock.fixed(instant(), zone); }
        @Override public Instant instant() { return now.get(); }
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class ClockConfig {
        @Bean @Primary
        TestClock integrationClock() {
            return new TestClock();
        }
    }
}
