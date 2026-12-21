package br.com.yourmenu.order.dataprovider.customer.gateway;

import br.com.yourmenu.order.core.domain.CustomerDomain;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.core.gateway.CustomerGateway;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.UUID;

import static br.com.yourmenu.order.core.exception.OrderException.Code.CUSTOMER_SERVICE_UNAVAILABLE;

@Component
public class CustomerGatewayImpl implements CustomerGateway {
    private final RestClient restClient;

    public CustomerGatewayImpl(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public Optional<CustomerDomain> findById(UUID customerId) {
        try {
            var body = restClient.get().uri("/customers/{id}", customerId).retrieve().toEntity(JsonNode.class);
            if (body.getStatusCode().value() != 200 || body.getBody() == null
                    || !body.getBody().isObject() || !matchesCustomer(body.getBody().path("customerId"), customerId)) {
                throw unavailable();
            }
            return Optional.of(new CustomerDomain(customerId, parseDate(body.getBody().path("dateOfBirth"))));
        } catch (RestClientResponseException failure) {
            if (failure.getStatusCode().value() == 404) {
                return Optional.empty();
            }
            throw unavailable();
        } catch (RestClientException failure) {
            throw unavailable();
        }
    }

    private boolean matchesCustomer(JsonNode id, UUID customerId) {
        return id.isString() && customerId.toString().equalsIgnoreCase(id.asString());
    }

    private LocalDate parseDate(JsonNode value) {
        if (!value.isString() || !value.asString().matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            return null;
        }
        try {
            return LocalDate.parse(value.asString());
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }

    private OrderException unavailable() {
        return new OrderException(CUSTOMER_SERVICE_UNAVAILABLE, "The customer service is temporarily unavailable");
    }
}
