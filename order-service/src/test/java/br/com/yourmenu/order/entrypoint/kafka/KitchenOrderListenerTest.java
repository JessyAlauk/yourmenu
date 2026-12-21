package br.com.yourmenu.order.entrypoint.kafka;

import br.com.yourmenu.order.core.domain.OrderSubmittedDomain;
import br.com.yourmenu.order.core.usecase.ReceiveOrderSubmittedUseCase;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.Acknowledgment;
import tools.jackson.databind.json.JsonMapper;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class KitchenOrderListenerTest {
    private final String key = UUID.randomUUID().toString();
    private final ConsumerRecord<String, String> record = new ConsumerRecord<>("orders", 0, 0, key, "{}");
    private final ReceiveOrderSubmittedUseCase receive = mock(ReceiveOrderSubmittedUseCase.class);
    private final Acknowledgment acknowledgment = mock(Acknowledgment.class);
    private final KitchenOrderListener listener = new KitchenOrderListener(receive, JsonMapper.builder().build());

    @Test
    void acknowledgesAfterProcessingAndAfterSuccessfulDuplicateHandling() {
        listener.onOrderSubmitted(record, acknowledgment);
        listener.onOrderSubmitted(record, acknowledgment);
        var ordered = inOrder(receive, acknowledgment);
        ordered.verify(receive).execute(eq(key), any(OrderSubmittedDomain.class));
        ordered.verify(acknowledgment).acknowledge();
        ordered.verify(receive).execute(eq(key), any(OrderSubmittedDomain.class));
        ordered.verify(acknowledgment).acknowledge();
    }

    @Test
    void propagatesProcessingFailureWithoutAcknowledging() {
        doThrow(new IllegalStateException("Commit failed")).when(receive).execute(eq(key), any());
        assertThrows(IllegalStateException.class, () -> listener.onOrderSubmitted(record, acknowledgment));
        verifyNoInteractions(acknowledgment);
    }
}
