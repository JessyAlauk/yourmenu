package br.com.yourmenu.order.entrypoint.kafka;

import br.com.yourmenu.order.core.domain.OrderSubmittedDomain;
import br.com.yourmenu.order.core.usecase.ReceiveOrderSubmittedUseCase;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class KitchenOrderListener {
    private static final Logger LOGGER = LoggerFactory.getLogger(KitchenOrderListener.class);
    private final ReceiveOrderSubmittedUseCase receive;
    private final JsonMapper json;

    public KitchenOrderListener(ReceiveOrderSubmittedUseCase receive, JsonMapper json) {
        this.receive = receive;
        this.json = json;
    }

    @KafkaListener(id = "kitchen-order-listener", topics = "${order.kafka.topic}",
            groupId = "${order.kafka.consumer-group}", autoStartup = "${order.kafka.listener-enabled:true}")
    public void onOrderSubmitted(ConsumerRecord<String, String> record, Acknowledgment acknowledgment) {
        try {
            receive.execute(record.key(), json.readValue(record.value(), OrderSubmittedDomain.class));
        } catch (RuntimeException failure) {
            LOGGER.warn("Kitchen event failed at {} partition {} offset {} ({})",
                    record.topic(), record.partition(), record.offset(), failure.getClass().getSimpleName());
            throw failure;
        }
        acknowledgment.acknowledge();
    }
}
