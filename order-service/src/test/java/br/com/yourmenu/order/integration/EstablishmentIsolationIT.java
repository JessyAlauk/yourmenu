package br.com.yourmenu.order.integration;

import org.junit.jupiter.api.Test;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.*;

class EstablishmentIsolationIT {
    @Test
    void overlappingTablesAndPhonesStayIsolatedThroughClosureAndPayment() throws Exception {
        try (var app = new IntegrationSupport()) {
            app.jdbc.update("INSERT INTO tb_staff_account (staff_id, username, password_hash, role, establishment_id) VALUES (?, ?, ?, ?, ?)",
                    UUID.randomUUID(), "admin-b", "{noop}integration-secret", "ADMIN", IntegrationSupport.OTHER);
            var a = app.administrator();
            var b = app.staff("admin-b", "test-b");
            a.csrf();
            b.csrf();
            String aTable = a.request().body(Map.of("tableNumber", 7)).post("/occupancies").then().statusCode(201)
                    .extract().path("occupancyId");
            String bTable = b.request().body(Map.of("tableNumber", 7)).post("/occupancies").then().statusCode(201)
                    .extract().path("occupancyId");
            b.request().get("/occupancies/{id}", aTable).then().statusCode(404);
            b.request().put("/occupancies/{id}/closure", aTable).then().statusCode(404);

            var aCustomer = app.new Client();
            var bCustomer = app.new Client("test-b");
            var aTab = aCustomer.join(aTable, "+5511912345678", "1990-06-04").then().statusCode(201).extract();
            bCustomer.join(bTable, "(11) 91234-5678", "1990-06-04").then().statusCode(201);
            bCustomer.request().get("/tabs/{id}", aTab.<String>path("tabId")).then().statusCode(404);
            a.request().put("/occupancies/{id}/closure", aTable).then().statusCode(200);
            aCustomer.request().get("/session?profile=CUSTOMER").then().statusCode(401);
            bCustomer.request().get("/session?profile=CUSTOMER").then().statusCode(200);
            Number number = aTab.path("tabNumber");
            b.request().put("/admin/tabs/{number}/payment", number).then().statusCode(404);
            a.request().put("/admin/tabs/{number}/payment", number).then().statusCode(200)
                    .body("payment", notNullValue());
        }
    }
}
