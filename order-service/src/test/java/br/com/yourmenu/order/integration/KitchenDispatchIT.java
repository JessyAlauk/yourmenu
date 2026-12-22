package br.com.yourmenu.order.integration;

import br.com.yourmenu.order.core.domain.KitchenProgressDomain;
import br.com.yourmenu.order.core.domain.OrderItemDomain;
import br.com.yourmenu.order.core.usecase.ApplyKitchenProgressUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.fail;

class KitchenDispatchIT {
    @Test
    void closesOnlyAfterKafkaDeliveryIsReflectedFromTheSeparateKitchen() throws Exception {
        var broker = IntegrationSupport.environment("ORDER_TEST_KAFKA_BOOTSTRAP_SERVERS");
        var kitchen = IntegrationSupport.environment("ORDER_TEST_KITCHEN_URL");
        try (var app = new IntegrationSupport("--spring.kafka.listener.auto-startup=true",
                "--spring.kafka.bootstrap-servers=" + broker, "--order.kitchen.base-url=" + kitchen,
                "--order.outbox.relay-enabled=true")) {
            var admin = app.administrator();
            admin.csrf();
            String occupancy = admin.request().body(Map.of("tableNumber", 12)).post("/occupancies")
                    .then().statusCode(201).extract().path("occupancyId");
            var customer = app.new Client();
            var joined = customer.join(occupancy, "+5511912345678", "1990-06-04")
                    .then().statusCode(201).extract();
            String tab = joined.path("tabId");
            customer.csrf();
            var draft = customer.request().body(Map.of("items", List.of(Map.of("menuItemId", IntegrationSupport.BURGER, "quantity", 2))))
                    .post("/tabs/{id}/orders", tab).then().statusCode(201).extract();
            String order = draft.path("orderId");
            String item = draft.path("items[0].orderItemId");
            app.jdbc.update("UPDATE tb_menu_item SET unit_price = 99.99 WHERE menu_item_id = ?",
                    java.util.UUID.fromString(IntegrationSupport.BURGER));
            customer.request().post("/orders/{id}/submit", order).then().statusCode(202)
                    .body("total", org.hamcrest.Matchers.equalTo("25.00"));
            await(() -> "IN_KITCHEN".equals(customer.request().get("/orders/{id}", order).path("status")));
            admin.request().put("/occupancies/{id}/closure", occupancy).then().statusCode(409);
            var cook = app.kitchen();
            cook.csrf();
            admin.request().get("/kitchen/orders").then().statusCode(403);
            cook.request().get("/kitchen/orders").then().statusCode(200);
            var consumer = app.context.getBean(KafkaListenerEndpointRegistry.class)
                    .getListenerContainers().iterator().next();
            consumer.stop();
            for (var phase : List.of("PREPARING", "PREPARED", "DELIVERED", "DELIVERED")) {
                cook.request().body(Map.of("status", phase))
                        .patch("/orders/{id}/items/{itemId}/status", order, item)
                        .then().statusCode(200);
            }
            admin.request().put("/occupancies/{id}/closure", occupancy).then().statusCode(409);
            customer.request().get("/orders/{id}", order).then().statusCode(200)
                    .body("status", org.hamcrest.Matchers.equalTo("IN_KITCHEN"));
            consumer.start();
            await(() -> "CLOSED".equals(customer.request().get("/orders/{id}", order).path("status")));
            admin.request().put("/occupancies/{id}/closure", occupancy).then().statusCode(200);
            var orderId = UUID.fromString(order);
            var submission = app.jdbc.queryForObject("SELECT event_id FROM tb_order_outbox WHERE order_id = ?",
                    UUID.class, orderId);
            var received = app.jdbc.queryForObject("SELECT kitchen_received_at FROM tb_order WHERE order_id = ?",
                    java.time.OffsetDateTime.class, orderId).toInstant();
            var stale = new KitchenProgressDomain(UUID.randomUUID(), 2, "KitchenOrderProgressed",
                    submission, IntegrationSupport.SCOPE, orderId, 1, received, received, List.of(new KitchenProgressDomain.Item(
                    UUID.fromString(item), OrderItemDomain.Status.PENDING, null, null, null)));
            app.context.getBean(ApplyKitchenProgressUseCase.class).execute(stale);
            var mismatched = new KitchenProgressDomain(UUID.randomUUID(), 2, "KitchenOrderProgressed",
                    submission, IntegrationSupport.OTHER, orderId, 5, received, received, stale.items());
            var json = app.context.getBean(tools.jackson.databind.json.JsonMapper.class);
            verifyRejectedProgress(broker, json.writeValueAsString(mismatched), order);
            org.junit.jupiter.api.Assertions.assertEquals(0, app.jdbc.queryForObject(
                    "SELECT count(*) FROM tb_order_kitchen_progress_inbox WHERE event_id = ?",
                    Integer.class, mismatched.eventId()));
            org.junit.jupiter.api.Assertions.assertEquals("CLOSED", app.jdbc.queryForObject(
                    "SELECT status FROM tb_order WHERE order_id = ?", String.class, orderId));

            Number number = joined.path("tabNumber");
            admin.request().get("/admin/tabs/{number}", number).then().statusCode(200)
                    .body("tab.closedTotal", org.hamcrest.Matchers.equalTo("25.00"))
                    .body("items[0].unitPrice", org.hamcrest.Matchers.equalTo("12.50"));
            admin.request().put("/admin/tabs/{number}/payment", number).then().statusCode(200)
                    .body("payment.amount", org.hamcrest.Matchers.equalTo("25.00"));
        }
    }

    private void verifyRejectedProgress(String broker, String payload, String key) throws Exception {
        var serializer = new org.apache.kafka.common.serialization.StringSerializer();
        var deserializer = new org.apache.kafka.common.serialization.StringDeserializer();
        var topic = "yourmenu.kitchen.order-progress.v2";
        try (var producer = new org.apache.kafka.clients.producer.KafkaProducer<String, String>(
                     Map.of("bootstrap.servers", broker), serializer, serializer);
             var consumer = new org.apache.kafka.clients.consumer.KafkaConsumer<String, String>(
                     Map.of("bootstrap.servers", broker, "group.id", "dlt-test-" + UUID.randomUUID(),
                             "auto.offset.reset", "earliest"), deserializer, deserializer)) {
            consumer.subscribe(List.of(topic + ".DLT"));
            producer.send(new org.apache.kafka.clients.producer.ProducerRecord<>(topic, key, payload))
                    .get(10, java.util.concurrent.TimeUnit.SECONDS);
            await(() -> java.util.stream.StreamSupport.stream(consumer.poll(Duration.ofMillis(300)).spliterator(), false)
                    .anyMatch(record -> key.equals(record.key()) && payload.equals(record.value())));
        }
    }

    private void await(BooleanSupplier condition) throws InterruptedException {
        var deadline = Instant.now().plus(Duration.ofSeconds(25));
        do {
            if (condition.getAsBoolean()) {
                return;
            }
            Thread.sleep(150);
        } while (Instant.now().isBefore(deadline));
        fail("Expected kitchen progress was not reflected before the deadline");
    }
}
