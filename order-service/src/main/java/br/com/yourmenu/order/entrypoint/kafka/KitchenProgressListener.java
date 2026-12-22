package br.com.yourmenu.order.entrypoint.kafka;

import br.com.yourmenu.order.core.domain.KitchenProgressDomain;
import br.com.yourmenu.order.core.usecase.ApplyKitchenProgressUseCase;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class KitchenProgressListener {
    private final ApplyKitchenProgressUseCase apply;
    private final JsonMapper json;

    public KitchenProgressListener(ApplyKitchenProgressUseCase apply, JsonMapper json) {
        this.apply = apply;
        this.json = json;
    }

    @KafkaListener(topics = "${order.kafka.progress-topic}", groupId = "${order.kafka.consumer-group}")
    public void receive(ConsumerRecord<String, String> record) {
        KitchenProgressDomain message;
        try {
            message = json.readValue(record.value(), KitchenProgressDomain.class);
        } catch (tools.jackson.core.JacksonException error) {
            throw new IllegalArgumentException("Invalid event payload", error);
        }
        if (message == null) {
            throw new IllegalArgumentException("Missing event payload");
        }
        if (message.orderId() == null || !message.orderId().toString().equals(record.key())) {
            throw new IllegalArgumentException("Invalid kitchen progress key");
        }
        apply.execute(message);
    }
}
