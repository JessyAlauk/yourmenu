package br.com.yourmenu.order.entrypoint.controller.dto.mapper;

import br.com.yourmenu.order.core.domain.MenuItemDomain;
import br.com.yourmenu.order.entrypoint.controller.dto.responses.GetMenuItemResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class MenuItemMapper {
    public GetMenuItemResponseDTO toResponse(MenuItemDomain item) {
        return new GetMenuItemResponseDTO(item.menuItemId(), item.name(), item.alcoholic(),
                item.unitPrice() == null ? null : item.unitPrice().toPlainString(), item.available(), item.description(), item.categoryId(), item.photoId());
    }
}
