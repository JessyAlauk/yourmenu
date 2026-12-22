package br.com.yourmenu.order.integration;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

class OrderFlowIT {
    @Test
    void createsDistinctTabsPurgesOldSessionAndSettlesByPermanentNumber() throws Exception {
        try (var app = new IntegrationSupport()) {
            var admin = app.administrator();
            admin.csrf();
            String occupancy = admin.request().body(Map.of("tableNumber", 12)).post("/occupancies")
                    .then().statusCode(201).extract().path("occupancyId");
            var first = app.new Client();
            var firstTab = first.join(occupancy, "(11) 91234-5678", "1990-06-04")
                    .then().statusCode(201).extract();
            var second = app.new Client();
            second.join(occupancy, "+5511912345678", "1990-06-04").then().statusCode(409);
            var secondTab = second.join(occupancy, "+5511987654321", "2000-06-04")
                    .then().statusCode(201).extract();
            assertNotEquals(firstTab.<Integer>path("tabNumber"), secondTab.<Integer>path("tabNumber"));
            first.request().get("/tabs/{id}", secondTab.<String>path("tabId")).then().statusCode(404);

            first.csrf();
            first.request().body(Map.of("items", List.of(Map.of("menuItemId", IntegrationSupport.BURGER, "quantity", 2))))
                    .post("/tabs/{id}/orders", firstTab.<String>path("tabId"))
                    .then().statusCode(201).body("total", equalTo("25.00"));
            admin.request().put("/occupancies/{id}/closure", occupancy)
                    .then().statusCode(200).body("closedAt", notNullValue());
            assertEquals(0, app.jdbc.queryForObject("SELECT count(*) FROM tb_temporary_customer", Integer.class));
            assertEquals(0, app.jdbc.queryForObject("SELECT count(*) FROM tb_customer_session", Integer.class));
            assertEquals(0, app.jdbc.queryForObject("SELECT count(*) FROM tb_order", Integer.class));
            first.request().get("/session").then().statusCode(401);
            Number number = firstTab.path("tabNumber");
            var secondAdminSession = app.administrator();
            secondAdminSession.csrf();
            try (var threads = Executors.newVirtualThreadPerTaskExecutor()) {
                var firstSettlement = threads.submit(() -> admin.request().put("/admin/tabs/{number}/payment", number)
                        .then().statusCode(200).extract().<String>path("payment.paidAt"));
                var competingSettlement = threads.submit(() -> secondAdminSession.request()
                        .put("/admin/tabs/{number}/payment", number).then().statusCode(200)
                        .extract().<String>path("payment.paidAt"));
                assertEquals(firstSettlement.get(), competingSettlement.get());
            }
            assertEquals(1, app.jdbc.queryForObject("SELECT count(*) FROM tb_external_payment", Integer.class));
            String reopened = admin.request().body(Map.of("tableNumber", 12)).post("/occupancies")
                    .then().statusCode(201).extract().path("occupancyId");
            assertNotEquals(occupancy, reopened);
            var freshClient = app.new Client();
            freshClient.join(reopened, "+5511912345678", "1990-06-04").then().statusCode(201);
            freshClient.request().get("/tabs/{id}", firstTab.<String>path("tabId")).then().statusCode(404);
        }
    }
}
