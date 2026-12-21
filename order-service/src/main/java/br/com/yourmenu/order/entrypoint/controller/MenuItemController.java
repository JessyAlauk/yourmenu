package br.com.yourmenu.order.entrypoint.controller;

import br.com.yourmenu.order.core.usecase.FindAllMenuItemsUseCase;
import br.com.yourmenu.order.entrypoint.controller.dto.mapper.MenuItemMapper;
import br.com.yourmenu.order.entrypoint.controller.dto.responses.GetMenuItemResponseDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/menu-items")
public class MenuItemController {
    private final FindAllMenuItemsUseCase findAll;
    private final MenuItemMapper mapper;

    public MenuItemController(FindAllMenuItemsUseCase findAll, MenuItemMapper mapper) {
        this.findAll = findAll;
        this.mapper = mapper;
    }

    @GetMapping
    public List<GetMenuItemResponseDTO> findAll() {
        return findAll.execute().stream().map(mapper::toResponse).toList();
    }
}
