package br.com.yourmenu.order.entrypoint.controller;

import br.com.yourmenu.order.core.usecase.FindOrderByIdUseCase;
import br.com.yourmenu.order.core.usecase.SubmitOrderUseCase;
import br.com.yourmenu.order.core.usecase.UpdateOrderItemStatusUseCase;
import br.com.yourmenu.order.entrypoint.controller.dto.mapper.OrderMapper;
import br.com.yourmenu.order.entrypoint.controller.dto.requests.PatchOrderItemStatusRequestDTO;
import br.com.yourmenu.order.entrypoint.controller.dto.responses.GetOrderResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final FindOrderByIdUseCase findOrder;
    private final SubmitOrderUseCase submitOrder;
    private final UpdateOrderItemStatusUseCase updateItem;
    private final OrderMapper mapper;

    public OrderController(FindOrderByIdUseCase findOrder, SubmitOrderUseCase submitOrder,
                           UpdateOrderItemStatusUseCase updateItem, OrderMapper mapper) {
        this.findOrder = findOrder;
        this.submitOrder = submitOrder;
        this.updateItem = updateItem;
        this.mapper = mapper;
    }

    @GetMapping("/{orderId}")
    public GetOrderResponseDTO findById(@PathVariable UUID orderId) {
        return mapper.toResponse(findOrder.execute(orderId));
    }

    @PostMapping("/{orderId}/submit")
    public ResponseEntity<GetOrderResponseDTO> submit(@PathVariable UUID orderId) {
        return ResponseEntity.accepted().body(mapper.toResponse(submitOrder.execute(orderId)));
    }

    @PatchMapping("/{orderId}/items/{orderItemId}/status")
    public GetOrderResponseDTO updateStatus(@PathVariable UUID orderId, @PathVariable UUID orderItemId,
                                            @RequestBody @Valid PatchOrderItemStatusRequestDTO request) {
        return mapper.toResponse(updateItem.execute(orderId, orderItemId, request.status().toDomainStatus()));
    }
}
