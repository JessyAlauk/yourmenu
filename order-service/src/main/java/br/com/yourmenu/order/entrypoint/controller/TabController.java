package br.com.yourmenu.order.entrypoint.controller;

import br.com.yourmenu.order.core.usecase.FindTabByIdUseCase;
import br.com.yourmenu.order.core.usecase.InsertOrderUseCase;
import br.com.yourmenu.order.core.usecase.InsertTabUseCase;
import br.com.yourmenu.order.entrypoint.controller.dto.mapper.OrderMapper;
import br.com.yourmenu.order.entrypoint.controller.dto.mapper.TabMapper;
import br.com.yourmenu.order.entrypoint.controller.dto.requests.PostOrderRequestDTO;
import br.com.yourmenu.order.entrypoint.controller.dto.requests.PostTabRequestDTO;
import br.com.yourmenu.order.entrypoint.controller.dto.responses.GetOrderResponseDTO;
import br.com.yourmenu.order.entrypoint.controller.dto.responses.GetTabResponseDTO;
import jakarta.validation.Valid;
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
@RequestMapping("/tabs")
public class TabController {
    private final InsertTabUseCase insertTab;
    private final FindTabByIdUseCase findTab;
    private final InsertOrderUseCase insertOrder;
    private final TabMapper tabMapper;
    private final OrderMapper orderMapper;

    public TabController(InsertTabUseCase insertTab, FindTabByIdUseCase findTab, InsertOrderUseCase insertOrder,
                         TabMapper tabMapper, OrderMapper orderMapper) {
        this.insertTab = insertTab;
        this.findTab = findTab;
        this.insertOrder = insertOrder;
        this.tabMapper = tabMapper;
        this.orderMapper = orderMapper;
    }

    @PostMapping
    public ResponseEntity<GetTabResponseDTO> insert(@RequestBody @Valid PostTabRequestDTO request) {
        var response = tabMapper.toResponse(insertTab.execute(request.customerId(), request.tableNumber()));
        return ResponseEntity.created(URI.create("/tabs/" + response.tabId())).body(response);
    }

    @GetMapping("/{tabId}")
    public GetTabResponseDTO findById(@PathVariable UUID tabId) {
        return tabMapper.toResponse(findTab.execute(tabId));
    }

    @PostMapping("/{tabId}/orders")
    public ResponseEntity<GetOrderResponseDTO> insertOrder(@PathVariable UUID tabId,
                                                           @RequestBody @Valid PostOrderRequestDTO request) {
        var response = orderMapper.toResponse(insertOrder.execute(tabId, orderMapper.toSave(request)));
        return ResponseEntity.created(URI.create("/orders/" + response.orderId())).body(response);
    }
}
