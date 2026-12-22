package br.com.yourmenu.kitchen.entrypoint;

import br.com.yourmenu.kitchen.core.KitchenOrder;
import br.com.yourmenu.kitchen.core.KitchenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/internal/establishments/{establishmentId}/kitchen/orders")
@SecurityRequirement(name = "serviceBearer")
public class KitchenController {
    private final KitchenService service;

    public KitchenController(KitchenService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista a fila de preparo")
    @ApiResponse(responseCode = "200", description = "Fila atual, vazia quando não há itens em aberto",
            content = @Content(mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = KitchenOrder.class))))
    @ApiResponse(responseCode = "401", description = "Credencial de serviço ausente ou inválida",
            content = @Content)
    public List<KitchenOrder> queue(@PathVariable UUID establishmentId) {
        return service.queue(establishmentId);
    }

    @PatchMapping("/{id}/items/{itemId}/status")
    @Operation(summary = "Avança a etapa de um item. Repetir a etapa atual preserva a revisão.")
    @ApiResponse(responseCode = "200", description = "Estado atual do pedido após a operação",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = KitchenOrder.class)))
    @ApiResponse(responseCode = "400", description = "Identificador ou estado inválido")
    @ApiResponse(responseCode = "401", description = "Credencial de serviço ausente ou inválida",
            content = @Content)
    @ApiResponse(responseCode = "404", description = "Pedido ou item inexistente",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Failure.class)))
    @ApiResponse(responseCode = "409", description = "Transição inválida",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Failure.class)))
    public KitchenOrder advance(@PathVariable UUID establishmentId, @PathVariable UUID id, @PathVariable UUID itemId, @Valid @RequestBody Transition input) {
        if (input.status() == KitchenOrder.Status.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST");
        }
        return service.advance(establishmentId, id, itemId, input.status());
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Failure> handle(ResponseStatusException failure) {
        return ResponseEntity.status(failure.getStatusCode()).body(new Failure(failure.getReason()));
    }

    public record Transition(@NotNull KitchenOrder.Status status) {}

    public record Failure(String code) {}
}
