package br.com.yourmenu.order.dataprovider.kitchen;

import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.entrypoint.controller.dto.requests.PatchOrderItemStatusRequestDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import br.com.yourmenu.order.core.domain.OrderItemDomain;
import java.time.Instant;
import java.util.List;

import java.util.UUID;

import static br.com.yourmenu.order.core.exception.OrderException.Code.*;

@Component
public class KitchenHttpClient {
    private final RestClient client;

    public KitchenHttpClient(RestClient client, @Value("${order.kitchen.bearer}") String bearer) {
        if (bearer.isBlank()) {
            throw new IllegalArgumentException("KITCHEN_SERVICE_BEARER must be configured");
        }
        this.client = client.mutate().defaultHeaders(headers -> headers.setBearerAuth(bearer)).build();
    }

    public List<KitchenOrder> queue(UUID scope) {
        return exchange(client.get().uri("/internal/establishments/{scope}/kitchen/orders", scope),
                new ParameterizedTypeReference<List<KitchenOrder>>() {});
    }

    public KitchenOrder update(UUID scope, UUID orderId, UUID itemId, PatchOrderItemStatusRequestDTO input) {
        return exchange(client.patch().uri("/internal/establishments/{scope}/kitchen/orders/{id}/items/{itemId}/status", scope, orderId, itemId)
                .body(input), new ParameterizedTypeReference<KitchenOrder>() {});
    }

    private <T> T exchange(RestClient.RequestHeadersSpec<?> request, ParameterizedTypeReference<T> type) {
        try {
            var response = request.retrieve().body(type);
            if (response == null) {
                throw unavailable();
            }
            return response;
        } catch (RestClientResponseException failure) {
            throw switch (failure.getStatusCode().value()) {
                case 400 -> new OrderException(INVALID_REQUEST, "Invalid kitchen request");
                case 404 -> new OrderException(ORDER_ITEM_NOT_FOUND, "Kitchen order or item was not found");
                case 409 -> new OrderException(INVALID_STATUS_TRANSITION, "The item cannot transition to the requested status");
                default -> unavailable();
            };
        } catch (RestClientException failure) {
            throw unavailable();
        }
    }

    private OrderException unavailable() {
        return new OrderException(KITCHEN_UNAVAILABLE, "The kitchen service is temporarily unavailable");
    }
    public record KitchenOrder(UUID orderId, UUID establishmentId, UUID submissionEventId, int tableNumber, Instant kitchenReceivedAt,
                               long revision, List<Item> items) {}

    public record Item(UUID orderItemId, String name, int quantity, OrderItemDomain.Status status,
                       Instant preparingAt, Instant preparedAt, Instant deliveredAt) {}
}
