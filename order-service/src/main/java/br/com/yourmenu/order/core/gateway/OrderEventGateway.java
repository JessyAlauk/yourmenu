package br.com.yourmenu.order.core.gateway;

import java.util.UUID;

public interface OrderEventGateway {
    void publish(UUID orderId, String payload);
}
