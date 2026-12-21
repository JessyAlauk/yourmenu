package br.com.yourmenu.order.dataprovider.kafka.gateway;

import br.com.yourmenu.order.core.gateway.OrderEventGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class OrderEventGatewayImpl implements OrderEventGateway {
    private final KafkaTemplate<Object, Object> kafka;
    private final String topic;

    public OrderEventGatewayImpl(KafkaTemplate<Object, Object> kafka, @Value("${order.kafka.topic}") String topic) {
        this.kafka = kafka;
        this.topic = topic;
    }

    @Override
    public void publish(UUID orderId, String payload) {
        try {
            kafka.send(topic, orderId.toString(), payload).get(12, TimeUnit.SECONDS);
        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Kafka publication interrupted", failure);
        } catch (ExecutionException | TimeoutException failure) {
            throw new IllegalStateException("Kafka publication was not confirmed", failure);
        }
    }
}
