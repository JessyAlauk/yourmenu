package br.com.yourmenu.order.entrypoint.controller.dto.mapper;

import br.com.yourmenu.order.core.domain.TabDomain;
import br.com.yourmenu.order.entrypoint.controller.dto.responses.GetTabResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class TabMapper {
    private final OrderMapper orderMapper;

    public TabMapper(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }

    public GetTabResponseDTO toResponse(TabDomain tab) {
        return new GetTabResponseDTO(tab.tabId(), tab.customerId(), tab.tableNumber(), tab.createdAt(),
                tab.orders().stream().map(orderMapper::toResponse).toList());
    }
}
