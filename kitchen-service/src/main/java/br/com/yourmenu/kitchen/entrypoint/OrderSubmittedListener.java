package br.com.yourmenu.kitchen.entrypoint;

import br.com.yourmenu.kitchen.core.KitchenService;
import br.com.yourmenu.kitchen.core.OrderSubmitted;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class OrderSubmittedListener {
    private final KitchenService kitchen;
    private final JsonMapper json;

    public OrderSubmittedListener(KitchenService kitchen, JsonMapper json) {
        this.kitchen = kitchen;
        this.json = json;
    }

    @KafkaListener(topics = "${kitchen.submission-topic}")
    public void receive(ConsumerRecord<String, String> record) {
        OrderSubmitted message;
        try {
            message = json.readValue(record.value(), OrderSubmitted.class);
        } catch (tools.jackson.core.JacksonException error) {
            throw new IllegalArgumentException("Invalid event payload", error);
        }
        if (message == null) {
            throw new IllegalArgumentException("Missing event payload");
        }
        if (message.orderId() == null || !message.orderId().toString().equals(record.key())) {
            throw new IllegalArgumentException("Invalid submission key");
        }
        kitchen.receive(message);
    }
}
