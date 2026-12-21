package br.com.yourmenu.order.integration;

import org.junit.jupiter.api.*;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static br.com.yourmenu.order.integration.IntegrationSupport.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class OrderFlowIT {
    private IntegrationSupport app;

    @BeforeAll void start() throws Exception { app = new IntegrationSupport(); }
    @AfterAll void stop() { if (app != null) app.close(); }
    @BeforeEach void reset() { app.reset(); }

    @Test
    void opensTabForRegisteredCustomerAndReturnsItsLocationAndEmptyOrders() {
        var tabId = app.http().body(Map.of("customerId", CUSTOMER_ID, "tableNumber", 12))
                .post("/tabs").then().statusCode(201).header("Location", startsWith("/tabs/"))
                .body("customerId", equalTo(CUSTOMER_ID.toString())).body("tableNumber", equalTo(12))
                .body("orders", empty()).extract().path("tabId");
        app.http().get("/tabs/{id}", tabId).then().statusCode(200)
                .body("tabId", equalTo(tabId)).body("orders", empty());
    }

    @Test
    void distinguishesUnknownCustomerInvalidRequestAndUnavailableDirectory() {
        var body = Map.of("customerId", CUSTOMER_ID, "tableNumber", 12);
        app.http().body(Map.of("customerId", UUID.randomUUID(), "tableNumber", 12)).post("/tabs")
                .then().statusCode(404).body("code", equalTo("CUSTOMER_NOT_FOUND"));
        app.customerFailure(503, "{}");
        app.http().body(body).post("/tabs").then().statusCode(503)
                .body("code", equalTo("CUSTOMER_SERVICE_UNAVAILABLE"));
        app.customerFailure(200, "{invalid");
        app.http().body(body).post("/tabs").then().statusCode(503)
                .body("code", equalTo("CUSTOMER_SERVICE_UNAVAILABLE"));
        app.http().body(Map.of("customerId", CUSTOMER_ID)).post("/tabs")
                .then().statusCode(400).body("code", equalTo("INVALID_REQUEST"));
        app.http().body(Map.of("customerId", CUSTOMER_ID, "tableNumber", 12.5)).post("/tabs")
                .then().statusCode(400).body("code", equalTo("INVALID_REQUEST"));
        assertEquals(0, app.count("tb_tab"));
    }

    @Test
    void returnsIndependentOrdersAndTheirLinesForTheSameTab() {
        app.http().get("/menu-items").then().statusCode(200)
                .body("find { it.menuItemId == '%s' }.alcoholic".formatted(BEER), equalTo(true));
        var tabId = app.createTab();
        var first = app.createOrder(tabId, BURGER);
        var second = app.http().body(Map.of("items", List.of(Map.of("menuItemId", FRIES, "quantity", 2),
                        Map.of("menuItemId", FRIES, "quantity", 3))))
                .post("/tabs/{id}/orders", tabId).then().statusCode(201)
                .body("items.quantity", contains(2, 3)).extract().<String>path("orderId");
        app.http().get("/tabs/{id}", tabId).then().statusCode(200)
                .body("orders.orderId", containsInAnyOrder(first, second));
        app.order(first).then().statusCode(200).body("items.menuItemId", contains(BURGER));
        app.order(second).then().statusCode(200).body("items.quantity", contains(2, 3));
    }

    @Test
    void rejectsInvalidOrderInputsWithNoPartialPersistence() {
        var tabId = app.createTab();
        var item = Map.of("menuItemId", BURGER, "quantity", 1);
        app.http().body(Map.of("items", List.of(item))).post("/tabs/{id}/orders", UUID.randomUUID())
                .then().statusCode(404).body("code", equalTo("TAB_NOT_FOUND"));
        app.http().body(Map.of("items", List.of())).post("/tabs/{id}/orders", tabId)
                .then().statusCode(400).body("code", equalTo("INVALID_REQUEST"));
        app.http().body(Map.of("items", List.of(Map.of("menuItemId", BURGER, "quantity", 0))))
                .post("/tabs/{id}/orders", tabId).then().statusCode(400).body("code", equalTo("INVALID_REQUEST"));
        app.http().body(Map.of("items", List.of(Map.of("menuItemId", BURGER, "quantity", 1.5))))
                .post("/tabs/{id}/orders", tabId).then().statusCode(400).body("code", equalTo("INVALID_REQUEST"));
        app.http().body(Map.of("items", List.of(item, Map.of("menuItemId", UUID.randomUUID(), "quantity", 1))))
                .post("/tabs/{id}/orders", tabId).then().statusCode(422).body("code", equalTo("MENU_ITEM_NOT_FOUND"));
        assertEquals(0, app.count("tb_order"));
        assertEquals(0, app.count("tb_order_item"));
        assertEquals(0, app.count("tb_order_outbox"));
        app.http().get("/kitchen/orders").then().statusCode(200).body("$", empty());
    }

    @Test
    void refusesWholeMixedOrderWhenAgeIsUnderThresholdOrUnverified() {
        var orderId = app.createOrder(app.createTab(), BURGER, BEER);
        app.customerBirthDate("2008-06-05");
        app.submit(orderId).then().statusCode(422).body("code", equalTo("AGE_REQUIREMENT_NOT_MET"));
        app.customerBirthDate("unknown");
        app.submit(orderId).then().statusCode(422).body("code", equalTo("CUSTOMER_AGE_UNVERIFIED"));
        app.customerFailure(404, "{}");
        app.submit(orderId).then().statusCode(422).body("code", equalTo("CUSTOMER_AGE_UNVERIFIED"));
        app.customerFailure(503, "{}");
        app.submit(orderId).then().statusCode(503).body("code", equalTo("CUSTOMER_SERVICE_UNAVAILABLE"));
        app.order(orderId).then().statusCode(200).body("status", equalTo("DRAFT"))
                .body("items.status", contains("PENDING", "PENDING"));
        assertEquals(0, app.count("tb_order_outbox"));
    }

    @Test
    void acceptsAlcoholAtLocalBirthdayAndNonAlcoholicOrderBeforeIt() {
        var tabId = app.createTab();
        app.customerBirthDate("2008-06-04");
        var alcoholic = app.createOrder(tabId, BEER);
        var nonAlcoholic = app.createOrder(tabId, BURGER);
        app.clock.set(Instant.parse("2026-06-04T02:59:59Z"));
        app.submit(alcoholic).then().statusCode(422).body("code", equalTo("AGE_REQUIREMENT_NOT_MET"));
        app.submit(nonAlcoholic).then().statusCode(202).body("status", equalTo("QUEUED"));
        app.clock.set(Instant.parse("2026-06-04T03:00:00Z"));
        app.submit(alcoholic).then().statusCode(202).body("status", equalTo("QUEUED"));
        assertEquals(2, app.count("tb_order_outbox"));
    }
}
