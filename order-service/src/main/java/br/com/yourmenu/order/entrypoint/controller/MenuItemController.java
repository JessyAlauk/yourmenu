package br.com.yourmenu.order.entrypoint.controller;

import br.com.yourmenu.order.core.domain.Establishment;
import br.com.yourmenu.order.core.domain.MenuItemDomain;
import br.com.yourmenu.order.core.usecase.FindAllMenuItemsUseCase;
import br.com.yourmenu.order.entrypoint.controller.dto.mapper.MenuItemMapper;
import br.com.yourmenu.order.entrypoint.controller.dto.responses.GetMenuItemResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/establishments/{slug}")
public class MenuItemController {
    private final FindAllMenuItemsUseCase catalogue;
    private final MenuItemMapper mapper;
    @org.springframework.beans.factory.annotation.Autowired
    private br.com.yourmenu.order.dataprovider.database.gateway.MenuItemGatewayImpl catalogueWrites;
    public MenuItemController(FindAllMenuItemsUseCase catalogue, MenuItemMapper mapper) {
        this.catalogue = catalogue;
        this.mapper = mapper;
    }

    @GetMapping("/menu-items")
    @Operation(summary = "Lista os itens publicados no cardápio deste estabelecimento")
    public List<GetMenuItemResponseDTO> published(@RequestAttribute Establishment establishment) {
        return catalogue.execute(establishment.establishmentId(), true).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/admin/menu-items")
    public List<GetMenuItemResponseDTO> inventory(@RequestAttribute Establishment establishment) {
        return catalogue.execute(establishment.establishmentId(), false).stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/admin/menu-items")
    @ApiResponse(responseCode = "201", description = "Produto criado", useReturnTypeSchema = true,
            headers = @Header(name = "Location", description = "URI do produto", schema = @Schema(type = "string")))
    public ResponseEntity<GetMenuItemResponseDTO> create(@RequestAttribute Establishment establishment,
                                                         @Valid @RequestBody Product input) {
        var output = mapper.toResponse(catalogue.create(establishment.establishmentId(), input.domain()));
        return ResponseEntity.created(URI.create("/establishments/" + establishment.slug() + "/admin/menu-items/"
                + output.menuItemId())).body(output);
    }

    @PatchMapping("/admin/menu-items/{id}")
    public GetMenuItemResponseDTO update(@RequestAttribute Establishment establishment,
                                          @PathVariable UUID id, @Valid @RequestBody ProductPatch input) {
        return mapper.toResponse(catalogueWrites.patchCatalog(establishment.establishmentId(), id,
                input.name() == null ? null : input.name().strip(), input.alcoholic(),
                input.unitPrice() == null ? null : new BigDecimal(input.unitPrice()), input.available(), input.description(), input.categoryId()));
    }

    @DeleteMapping("/admin/menu-items/{id}")
    public ResponseEntity<Void> deactivate(@RequestAttribute Establishment establishment, @PathVariable UUID id) {
        catalogue.patch(establishment.establishmentId(), id, null, null, null, false);
        return ResponseEntity.noContent().build();
    }

    public record ProductPatch(@Size(max = 120) @Pattern(regexp = ".*\\S.*") String name, Boolean alcoholic,
                               @Pattern(regexp = "[0-9]{1,17}(?:\\.[0-9]{1,2})?") String unitPrice,
                               Boolean available, @Size(max = 400) String description, UUID categoryId) {}

    public record Product(@NotBlank @Size(max = 120) String name, @NotNull Boolean alcoholic,
                          @NotBlank @Pattern(regexp = "[0-9]{1,17}(?:\\.[0-9]{1,2})?") String unitPrice,
                          @NotNull Boolean available, @Size(max = 400) String description, UUID categoryId) {
        MenuItemDomain domain() {
            return new MenuItemDomain(null, name.strip(), alcoholic, new BigDecimal(unitPrice), available, description, categoryId, null);
        }
    }
}
