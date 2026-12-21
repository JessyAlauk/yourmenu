package br.com.yourmenu.order.entrypoint.controller;

import br.com.yourmenu.order.core.usecase.FindAllKitchenOrdersUseCase;
import br.com.yourmenu.order.entrypoint.controller.dto.mapper.OrderMapper;
import br.com.yourmenu.order.entrypoint.controller.dto.responses.GetOrderResponseDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/kitchen/orders")
public class KitchenOrderController {
    private final FindAllKitchenOrdersUseCase findAll;
    private final OrderMapper mapper;

    public KitchenOrderController(FindAllKitchenOrdersUseCase findAll, OrderMapper mapper) {
        this.findAll = findAll;
        this.mapper = mapper;
    }

    @GetMapping
    public List<GetOrderResponseDTO> findAll() {
        return findAll.execute().stream().map(mapper::toResponse).toList();
    }
}
