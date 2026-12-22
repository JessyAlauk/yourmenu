package br.com.yourmenu.order.entrypoint.controller;

import br.com.yourmenu.order.core.usecase.FindTabByIdUseCase;
import br.com.yourmenu.order.core.usecase.InsertOrderUseCase;
import br.com.yourmenu.order.entrypoint.controller.dto.mapper.OrderMapper;
import br.com.yourmenu.order.entrypoint.controller.dto.mapper.TabMapper;
import br.com.yourmenu.order.entrypoint.controller.dto.requests.PostOrderRequestDTO;
import br.com.yourmenu.order.entrypoint.controller.dto.responses.ErrorResponseDTO;
import br.com.yourmenu.order.entrypoint.controller.dto.responses.GetOrderResponseDTO;
import br.com.yourmenu.order.entrypoint.controller.dto.responses.GetTabResponseDTO;
import jakarta.validation.Valid;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore.CustomerSession;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.headers.Header;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/establishments/{slug}/tabs")
public class TabController {
    private final FindTabByIdUseCase findTab;
    private final InsertOrderUseCase insertOrder;
    private final TabMapper tabMapper;
    private final OrderMapper orderMapper;

    public TabController(FindTabByIdUseCase findTab, InsertOrderUseCase insertOrder,
                         TabMapper tabMapper, OrderMapper orderMapper) {
        this.findTab = findTab;
        this.insertOrder = insertOrder;
        this.tabMapper = tabMapper;
        this.orderMapper = orderMapper;
    }

    @GetMapping("/{tabId}")
    @Operation(summary = "Consulta a comanda da própria sessão")
    public GetTabResponseDTO findById(@PathVariable UUID tabId, @AuthenticationPrincipal CustomerSession customer) {
        if (!tabId.equals(customer.tabId())) {
            throw new OrderException(OrderException.Code.TAB_NOT_FOUND, "The tab was not found");
        }
        return tabMapper.toResponse(findTab.execute(customer.establishmentId(), tabId));
    }

    @PostMapping("/{tabId}/orders")
    @Operation(summary = "Cria rascunho com os preços atuais do cardápio")
    @ApiResponse(responseCode = "201", description = "Rascunho criado com itens e total",
            headers = @Header(name = "Location", description = "URI do pedido criado",
                    schema = @Schema(type = "string")),
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = GetOrderResponseDTO.class)))
    @ApiResponse(responseCode = "409", description = "Ocupação fechada durante a solicitação",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponseDTO.class)))
    public ResponseEntity<GetOrderResponseDTO> insertOrder(@PathVariable String slug, @PathVariable UUID tabId,
                                                           @RequestBody @Valid PostOrderRequestDTO request,
                                                           @AuthenticationPrincipal CustomerSession customer) {
        var response = orderMapper.toResponse(insertOrder.execute(tabId, orderMapper.toSave(request), customer));
        return ResponseEntity.created(URI.create("/establishments/" + slug + "/orders/" + response.orderId())).body(response);
    }
}
