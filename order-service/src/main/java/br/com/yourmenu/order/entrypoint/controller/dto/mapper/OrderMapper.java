package br.com.yourmenu.order.entrypoint.controller.dto.mapper;

import br.com.yourmenu.order.core.domain.OrderDomain;
import br.com.yourmenu.order.core.domain.OrderItemDomain;
import br.com.yourmenu.order.core.usecase.InsertOrderUseCase;
import br.com.yourmenu.order.entrypoint.controller.dto.requests.PostOrderRequestDTO;
import br.com.yourmenu.order.entrypoint.controller.dto.responses.GetOrderResponseDTO;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderMapper {
    public List<InsertOrderUseCase.Item> toSave(PostOrderRequestDTO request) {
        return request.items().stream()
                .map(item -> new InsertOrderUseCase.Item(item.menuItemId(), item.quantity())).toList();
    }

    public GetOrderResponseDTO toResponse(OrderDomain order) {
        return new GetOrderResponseDTO(order.orderId(), order.tabId(), order.tableNumber(), order.status(),
                order.createdAt(), order.queuedAt(), order.kitchenReceivedAt(), order.closedAt(),
                order.items().stream().map(this::toResponse).toList(),
                order.total() == null ? null : order.total().toPlainString());
    }

    private GetOrderResponseDTO.Item toResponse(OrderItemDomain item) {
        return new GetOrderResponseDTO.Item(item.orderItemId(), item.menuItemId(), item.name(), item.alcoholic(),
                item.quantity(), item.status(), item.preparingAt(), item.preparedAt(), item.deliveredAt(),
                item.unitPrice() == null ? null : item.unitPrice().toPlainString());
    }
}
