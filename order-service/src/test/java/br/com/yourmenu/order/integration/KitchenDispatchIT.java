package br.com.yourmenu.order.integration;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import br.com.yourmenu.order.core.usecase.PublishPendingOrderEventsUseCase;
import br.com.yourmenu.order.entrypoint.kafka.KitchenOrderListener;
import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;

import static br.com.yourmenu.order.integration.IntegrationSupport.*;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

class KitchenDispatchIT {
    @Test
    void publishesTheOriginalSnapshotAfterTheHttpCommit() throws Exception {
        try (var flow = new KafkaFlow(true, false)) {
            var app = flow.app;
            var tab = app.createTab();
            var id = app.createOrder(tab, BURGER, FRIES);
            app.submit(id).then().statusCode(202).body("status", equalTo("QUEUED"));
            assertEquals(1, app.count("tb_order_outbox"));
            assertEquals(0, app.count("tb_kitchen_inbox"));
            app.http().get("/kitchen/orders").then().statusCode(200).body("$", empty());

            flow.relay();
            var event = flow.readOriginal();
            var snapshot = JsonMapper.builder().build().readTree(event.value());
            assertEquals(id, event.key());
            assertEquals(id, snapshot.path("orderId").asString());
            assertEquals(tab, snapshot.path("tabId").asString());
            assertEquals(12, snapshot.path("tableNumber").asInt());
            assertEquals(2, snapshot.path("items").size());
            assertEquals(BURGER, snapshot.path("items").get(0).path("menuItemId").asString());
            flow.awaitOffset(event.offset());

            app.http().get("/kitchen/orders").then().statusCode(200).body("orderId", contains(id))
                    .body("[0].items.status", contains("PENDING", "PENDING"));
        }
    }

    @Test
    void schedulerDispatchesAnAcceptedOrder() throws Exception {
        try (var flow = new KafkaFlow(true, true)) {
            var app = flow.app;
            var id = app.createOrder(app.createTab(), BURGER);
            app.submit(id).then().statusCode(202);
            await("automatic dispatch", () -> flow.inKitchen(id));
            assertEquals(1, app.count("tb_kitchen_inbox"));
        }
    }

    @Test
    void retriesSameOutboxEventAfterRealKafkaPublicationFailure() throws Exception {
        try (var flow = new KafkaFlow(false, false)) {
            var app = flow.app;
            var id = app.createOrder(app.createTab(), BURGER);
            app.submit(id).then().statusCode(202).body("status", equalTo("QUEUED"));
            var eventId = app.jdbc.queryForObject("select event_id from tb_order_outbox", UUID.class);
            flow.relay();

            assertEquals(1, app.jdbc.queryForObject("select attempt_count from tb_order_outbox", Integer.class));
            assertEquals(1, app.jdbc.queryForObject("""
                    select count(*) from tb_order_outbox
                    where published_at is null and claim_token is null and next_attempt_at > created_at
                    """, Integer.class));
            assertEquals(0, app.count("tb_kitchen_inbox"));
            app.order(id).then().statusCode(200).body("status", equalTo("QUEUED"));
            app.http().get("/kitchen/orders").then().statusCode(200).body("$", empty());

            flow.createTopic();
            app.clock.set(NOW.plusSeconds(2));
            flow.relay();
            var event = flow.readOriginal();
            flow.awaitOffset(event.offset());
            app.submit(id).then().statusCode(202).body("status", equalTo("IN_KITCHEN"));
            assertEquals(eventId, app.jdbc.queryForObject("select event_id from tb_kitchen_inbox", UUID.class));
            assertEquals(1, app.jdbc.queryForObject(
                    "select count(*) from tb_order_outbox where published_at is not null", Integer.class));
            assertEquals(1, app.count("tb_order_outbox"));
            app.http().get("/kitchen/orders").then().statusCode(200).body("orderId", contains(id));
        }
    }

    @Test
    void rollsBackFailedConsumerTransactionAndRetriesWithoutCommittingOffset() throws Exception {
        try (var flow = new KafkaFlow(true, false)) {
            var app = flow.app;
            var id = app.createOrder(app.createTab(), BURGER);
            app.submit(id).then().statusCode(202);
            app.jdbc.execute("alter table tb_order add constraint reject_received check (status <> 'IN_KITCHEN')");
            var logger = (Logger) LoggerFactory.getLogger(KitchenOrderListener.class);
            var failures = new CopyOnWriteArrayList<String>();
            var appender = new AppenderBase<ILoggingEvent>() {
                @Override protected void append(ILoggingEvent event) { failures.add(event.getFormattedMessage()); }
            };
            appender.start();
            logger.addAppender(appender);
            ConsumerRecord<String, String> event;
            try {
                flow.relay();
                event = flow.readOriginal();
                await("listener exception before offset commit",
                        () -> failures.stream().anyMatch(line -> line.contains("Kitchen event failed at " + flow.topic)));
                assertEquals(0, app.count("tb_kitchen_inbox"));
                assertTrue(flow.committedOffset() <= event.offset());
                app.order(id).then().statusCode(200).body("status", equalTo("QUEUED"));
            } finally {
                logger.detachAppender(appender);
                appender.stop();
                app.jdbc.execute("alter table tb_order drop constraint reject_received");
            }
            flow.awaitOffset(event.offset());
            assertEquals(1, app.count("tb_kitchen_inbox"));
            app.http().get("/kitchen/orders").then().statusCode(200).body("orderId", contains(id));
        }
    }

    @Test
    void duplicateEventsNeverDuplicateOrReopenKitchenOrders() throws Exception {
        try (var flow = new KafkaFlow(true, false)) {
            var app = flow.app;
            var tab = app.createTab();
            var id = app.createOrder(tab, BURGER, FRIES);
            app.submit(id).then().statusCode(202);
            flow.relay();
            var original = flow.readOriginal();
            flow.awaitOffset(original.offset());
            var received = app.order(id).then().statusCode(200).extract().jsonPath();
            var receivedTime = received.<String>get("kitchenReceivedAt");
            List<String> lineIds = received.getList("items.orderItemId");
            flow.repeat(original);
            app.http().get("/kitchen/orders").then().statusCode(200)
                    .body("orderId", contains(id)).body("[0].items.orderItemId", equalTo(lineIds));

            var first = lineIds.get(0);
            var second = lineIds.get(1);
            app.transition(id, first, "DELIVERED").then().statusCode(409)
                    .body("code", equalTo("INVALID_STATUS_TRANSITION"));
            var another = app.createOrder(tab, BURGER);
            var foreignLine = app.order(another).then().statusCode(200).extract().<String>path("items[0].orderItemId");
            app.transition(id, foreignLine, "PREPARING").then().statusCode(404).body("code", equalTo("ORDER_ITEM_NOT_FOUND"));
            var started = app.transition(id, first, "PREPARING").then().statusCode(200)
                    .body("items.status", contains("PREPARING", "PENDING")).extract().<String>path("items[0].preparingAt");
            app.clock.set(NOW.plusSeconds(5));
            flow.repeat(original);
            app.order(id).then().statusCode(200).body("items.orderItemId", equalTo(lineIds))
                    .body("kitchenReceivedAt", equalTo(receivedTime))
                    .body("items[0].preparingAt", equalTo(started)).body("items[1].preparingAt", nullValue());

            app.transition(id, first, "PREPARED").then().statusCode(200);
            app.transition(id, first, "DELIVERED").then().statusCode(200).body("status", equalTo("IN_KITCHEN"))
                    .body("items.status", contains("DELIVERED", "PENDING"));
            app.transition(id, second, "PREPARING").then().statusCode(200);
            app.transition(id, second, "PREPARED").then().statusCode(200);
            var closedAt = app.transition(id, second, "DELIVERED").then().statusCode(200)
                    .body("status", equalTo("CLOSED")).extract().<String>path("closedAt");
            app.clock.set(NOW.plusSeconds(10));
            flow.repeat(original);
            app.order(id).then().statusCode(200).body("status", equalTo("CLOSED"))
                    .body("closedAt", equalTo(closedAt)).body("items.orderItemId", equalTo(lineIds))
                    .body("items.status", contains("DELIVERED", "DELIVERED"));
            app.http().get("/kitchen/orders").then().statusCode(200).body("$", empty());
            assertEquals(1, app.count("tb_kitchen_inbox"));
            assertEquals(1, app.count("tb_order_outbox"));
            assertEquals(2, app.count("tb_order"));
            assertEquals(3, app.count("tb_order_item"));
            app.createOrder(tab, FRIES);
        }
    }

    @Test
    void failedOutboxInsertDoesNotAcceptTheOrder() throws Exception {
        try (var flow = new KafkaFlow(true, false)) {
            var app = flow.app;
            var id = app.createOrder(app.createTab(), BURGER);
            app.jdbc.execute("alter table tb_order_outbox add constraint reject_new_event check (attempt_count > 0)");
            try {
                assertNotEquals(202, app.submit(id).statusCode());
                app.order(id).then().statusCode(200).body("status", equalTo("DRAFT"));
                assertEquals(0, app.count("tb_order_outbox"));
            } finally {
                app.jdbc.execute("alter table tb_order_outbox drop constraint reject_new_event");
            }
        }
    }

    @Test
    void concurrentRelaysReserveOnceAndConcurrentDeliveriesCloseTheOrder() throws Exception {
        try (var flow = new KafkaFlow(true, false)) {
            var app = flow.app;
            var id = app.createOrder(app.createTab(), BURGER, FRIES);
            app.submit(id).then().statusCode(202);
            concurrent(flow::relay, flow::relay);
            var event = flow.readOriginal();
            flow.awaitOffset(event.offset());
            assertEquals(1, flow.endOffset());
            assertEquals(1, app.count("tb_kitchen_inbox"));
            assertEquals(1, app.jdbc.queryForObject("select attempt_count from tb_order_outbox", Integer.class));

            var lines = app.order(id).then().statusCode(200).extract().jsonPath().getList("items.orderItemId", String.class);
            for (var line : lines) {
                app.transition(id, line, "PREPARING").then().statusCode(200);
                app.transition(id, line, "PREPARED").then().statusCode(200);
            }
            concurrent(() -> app.transition(id, lines.get(0), "DELIVERED").then().statusCode(200),
                    () -> app.transition(id, lines.get(1), "DELIVERED").then().statusCode(200));
            app.order(id).then().statusCode(200).body("status", equalTo("CLOSED"))
                    .body("closedAt", notNullValue()).body("items.status", contains("DELIVERED", "DELIVERED"));
        }
    }

    private static void concurrent(Runnable first, Runnable second) throws Exception {
        var barrier = new java.util.concurrent.CyclicBarrier(2);
        try (var pool = java.util.concurrent.Executors.newFixedThreadPool(2)) {
            var one = pool.submit(() -> { barrier.await(5, SECONDS); first.run(); return null; });
            var two = pool.submit(() -> { barrier.await(5, SECONDS); second.run(); return null; });
            one.get(20, SECONDS);
            two.get(20, SECONDS);
        }
    }

    private static void await(String description, BooleanSupplier condition) throws InterruptedException {
        long deadline = System.nanoTime() + SECONDS.toNanos(25);
        do {
            if (condition.getAsBoolean()) return;
            Thread.sleep(100);
        } while (System.nanoTime() < deadline);
        fail("Timed out waiting for " + description);
    }

    private static final class KafkaFlow implements AutoCloseable {
        final String topic = "order-submitted-it-" + UUID.randomUUID();
        final String group = "kitchen-it-" + UUID.randomUUID();
        final TopicPartition partition = new TopicPartition(topic, 0);
        final String bootstrap;
        final Admin admin;
        final IntegrationSupport app;
        boolean topicCreated;

        KafkaFlow(boolean createTopic, boolean scheduler) throws Exception {
            bootstrap = System.getenv("ORDER_TEST_KAFKA_BOOTSTRAP_SERVERS");
            assertNotNull(bootstrap, "ORDER_TEST_KAFKA_BOOTSTRAP_SERVERS is required for Kafka integrations");
            assertFalse(bootstrap.isBlank(), "Provide an isolated Kafka broker for tests");
            admin = Admin.create(Map.of("bootstrap.servers", bootstrap, "request.timeout.ms", 3000));
            try {
                assertFalse(admin.describeCluster().nodes().get(10, SECONDS).isEmpty());
                if (createTopic) createTopic();
                app = new IntegrationSupport("--spring.kafka.bootstrap-servers=" + bootstrap,
                        "--order.kafka.topic=" + topic, "--order.kafka.consumer-group=" + group,
                        "--order.kafka.listener-enabled=true", "--order.outbox.relay-enabled=" + scheduler,
                        "--order.outbox.relay-interval-ms=100");
            } catch (Exception | AssertionError failure) {
                admin.close(Duration.ofSeconds(2));
                throw failure;
            }
        }

        void createTopic() throws Exception {
            admin.createTopics(List.of(new NewTopic(topic, 1, (short) 1))).all().get(10, SECONDS);
            topicCreated = true;
        }

        void relay() { app.context.getBean(PublishPendingOrderEventsUseCase.class).execute(); }

        boolean inKitchen(String orderId) {
            return "IN_KITCHEN".equals(app.order(orderId).jsonPath().getString("status"));
        }

        long committedOffset() {
            try {
                var offsets = admin.listConsumerGroupOffsets(group).partitionsToOffsetAndMetadata().get(5, SECONDS);
                return offsets.containsKey(partition) ? offsets.get(partition).offset() : -1;
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }

        void awaitOffset(long offset) throws InterruptedException {
            await("consumer group commit after offset " + offset, () -> committedOffset() > offset);
        }

        long endOffset() throws Exception {
            return admin.listOffsets(Map.of(partition, org.apache.kafka.clients.admin.OffsetSpec.latest()))
                    .partitionResult(partition).get(5, SECONDS).offset();
        }

        ConsumerRecord<String, String> readOriginal() {
            try (var consumer = new KafkaConsumer<>(Map.of("bootstrap.servers", bootstrap),
                    new StringDeserializer(), new StringDeserializer())) {
                consumer.assign(List.of(partition));
                consumer.seekToBeginning(List.of(partition));
                long deadline = System.nanoTime() + SECONDS.toNanos(15);
                do {
                    var records = consumer.poll(Duration.ofMillis(300)).records(partition);
                    if (!records.isEmpty()) return records.getFirst();
                } while (System.nanoTime() < deadline);
                return fail("No Kafka record published on " + topic);
            }
        }

        void repeat(ConsumerRecord<String, String> original) throws Exception {
            try (var producer = new KafkaProducer<>(Map.of("bootstrap.servers", bootstrap, "acks", "all"),
                    new StringSerializer(), new StringSerializer())) {
                var metadata = producer.send(new ProducerRecord<>(topic, original.key(), original.value())).get(8, SECONDS);
                awaitOffset(metadata.offset());
            }
        }

        @Override public void close() throws Exception {
            try {
                app.close();
                if (topicCreated) admin.deleteTopics(List.of(topic)).all().get(10, SECONDS);
            } finally {
                admin.close(Duration.ofSeconds(2));
            }
        }
    }
}
