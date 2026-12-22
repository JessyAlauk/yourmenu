package br.com.yourmenu.order.integration;

import br.com.yourmenu.order.OrderServiceApplication;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;

final class IntegrationSupport implements AutoCloseable {
    static final UUID SCOPE = UUID.fromString("cc814d61-c8f0-4b6c-8547-039be2a41532");
    static final UUID OTHER = UUID.fromString("fe8a689b-60f3-4e70-924e-1e1e96bc60c7");
    static final String BURGER = "a49a137b-2e09-4f6e-bf45-135020b91101";
    static final String BEER = "a49a137b-2e09-4f6e-bf45-135020b91104";

    private final String url = environment("ORDER_TEST_DB_URL");
    private final String user = environment("ORDER_TEST_DB_USER");
    private final String password = environment("ORDER_TEST_DB_PASSWORD");
    private final String schema = "testing_" + UUID.randomUUID().toString().replace("-", "");
    final ConfigurableApplicationContext context;
    final JdbcTemplate jdbc;
    final int port;

    IntegrationSupport(String... options) throws SQLException {
        executeAdminSql("CREATE SCHEMA " + schema);
        var args = new ArrayList<>(List.of("--spring.profiles.active=integration", "--server.port=0",
                "--spring.datasource.url=" + url + (url.contains("?") ? "&" : "?") + "currentSchema=" + schema,
                "--spring.datasource.username=" + user, "--spring.datasource.password=" + password));
        args.addAll(List.of(options));
        try {
            context = new SpringApplicationBuilder(OrderServiceApplication.class).run(args.toArray(String[]::new));
        } catch (RuntimeException failure) {
            executeAdminSql("DROP SCHEMA " + schema + " CASCADE");
            throw failure;
        }
        port = ((WebServerApplicationContext) context).getWebServer().getPort();
        jdbc = context.getBean(JdbcTemplate.class);
        jdbc.update("INSERT INTO tb_establishment (establishment_id,slug,public_name,active) VALUES (?,?,?,true),(?,?,?,true)",
                SCOPE, "test-a", "A", OTHER, "test-b", "B");
        jdbc.update("UPDATE tb_menu_item SET unit_price = 12.50, establishment_id = ?, available = true", SCOPE);
        jdbc.update("INSERT INTO tb_staff_account (staff_id, username, password_hash, role, establishment_id) VALUES (?, ?, ?, ?, ?)",
                UUID.randomUUID(), "admin-test", "{noop}integration-secret", "ADMIN", SCOPE);
        jdbc.update("INSERT INTO tb_staff_account (staff_id, username, password_hash, role, establishment_id) VALUES (?, ?, ?, ?, ?)",
                UUID.randomUUID(), "kitchen-test", "{noop}integration-secret", "KITCHEN", SCOPE);
    }

    private void executeAdminSql(String sql) throws SQLException {
        try (var connection = DriverManager.getConnection(url, user, password);
             var statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    static String environment(String name) {
        var value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set " + name + " to an isolated integration service");
        }
        return value;
    }

    Client administrator() {
        return staff("admin-test", "test-a");
    }

    Client kitchen() {
        return staff("kitchen-test", "test-a");
    }

    Client staff(String username, String slug) {
        var client = new Client(slug);
        client.csrf();
        client.capture(client.request().contentType(ContentType.URLENC)
                .formParam("username", username).formParam("password", "integration-secret")
                .post("/login")).then().statusCode(204);
        return client;
    }

    @Override
    public void close() throws SQLException {
        context.close();
        executeAdminSql("DROP SCHEMA " + schema + " CASCADE");
    }

    final class Client {
        private final String slug;
        Client() { this("test-a"); }
        Client(String slug) { this.slug = slug; }
        private final Map<String, String> cookies = new LinkedHashMap<>();

        RequestSpecification request() {
            var request = given().baseUri("http://127.0.0.1").port(port).basePath("/establishments/" + slug).cookies(cookies).contentType(ContentType.JSON);
            return cookies.containsKey("XSRF-TOKEN")
                    ? request.header("X-XSRF-TOKEN", cookies.get("XSRF-TOKEN")) : request;
        }

        Response capture(Response response) {
            response.getDetailedCookies().forEach(cookie -> {
                if (cookie.getValue().isEmpty()) {
                    cookies.remove(cookie.getName());
                } else {
                    cookies.put(cookie.getName(), cookie.getValue());
                }
            });
            return response;
        }

        void csrf() {
            capture(request().get("/csrf")).then().statusCode(204);
        }

        Response join(String occupancy, String phone, String birth) {
            csrf();
            return capture(request().body(Map.of("phone", phone, "dateOfBirth", birth))
                    .post("/occupancies/{id}/customers", occupancy));
        }
    }
}
