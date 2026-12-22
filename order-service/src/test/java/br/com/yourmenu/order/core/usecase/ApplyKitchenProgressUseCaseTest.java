package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.KitchenProgressDomain;
import br.com.yourmenu.order.core.domain.OrderItemDomain.Status;
import br.com.yourmenu.order.core.gateway.OrderGateway;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ApplyKitchenProgressUseCaseTest {
    @Test
    void forwardsValidCumulativeRevisionsToTheTransactionalProjection() {
        var orders = mock(OrderGateway.class);
        var useCase = new ApplyKitchenProgressUseCase(orders);
        var now = Instant.parse("2026-06-04T12:00:00Z");
        var order = UUID.randomUUID();
        var submission = UUID.randomUUID();
        var item = UUID.randomUUID();
        var later = new KitchenProgressDomain(UUID.randomUUID(), 2, "KitchenOrderProgressed",
                submission, order, order, 4, now, now.plusSeconds(3), List.of(new KitchenProgressDomain.Item(
                item, Status.DELIVERED, now.plusSeconds(1), now.plusSeconds(2), now.plusSeconds(3))));
        useCase.execute(later);
        verify(orders).apply(later);
        var invalid = new KitchenProgressDomain(UUID.randomUUID(), 1, "KitchenOrderProgressed",
                submission, order, order, 1, now, now, later.items());
        assertThrows(IllegalArgumentException.class, () -> useCase.execute(invalid));
        verifyNoMoreInteractions(orders);
    }
}
