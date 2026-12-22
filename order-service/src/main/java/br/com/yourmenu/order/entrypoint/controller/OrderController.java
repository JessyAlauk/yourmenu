package br.com.yourmenu.order.entrypoint.controller;

import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.core.usecase.FindOrderByIdUseCase;
import br.com.yourmenu.order.core.usecase.SubmitOrderUseCase;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore.CustomerSession;
import br.com.yourmenu.order.entrypoint.controller.dto.mapper.OrderMapper;
import br.com.yourmenu.order.entrypoint.controller.dto.responses.GetOrderResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/establishments/{slug}/orders")
public class OrderController {
    private final FindOrderByIdUseCase findOrder;
    private final SubmitOrderUseCase submitOrder;
    private final OrderMapper mapper;

    public OrderController(FindOrderByIdUseCase findOrder, SubmitOrderUseCase submitOrder, OrderMapper mapper) {
        this.findOrder = findOrder;
        this.submitOrder = submitOrder;
        this.mapper = mapper;
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Consulta um pedido da comanda da sessão atual")
    public GetOrderResponseDTO findById(@PathVariable UUID orderId, @AuthenticationPrincipal CustomerSession customer) {
        var order = findOrder.execute(customer.establishmentId(), orderId);
        if (!order.tabId().equals(customer.tabId())) {
            throw new OrderException(OrderException.Code.ORDER_NOT_FOUND, "The order was not found");
        }
        return mapper.toResponse(order);
    }

    @PostMapping("/{orderId}/submit")
    @Operation(summary = "Aceita o pedido para envio assíncrono à cozinha")
    @ApiResponse(responseCode = "202", description = "Envio aceito. O estado retornado reflete o progresso registrado.",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = GetOrderResponseDTO.class)))
    public ResponseEntity<GetOrderResponseDTO> submit(@PathVariable UUID orderId,
                                                      @AuthenticationPrincipal CustomerSession customer) {
        return ResponseEntity.accepted().body(mapper.toResponse(submitOrder.execute(orderId, customer)));
    }
}
