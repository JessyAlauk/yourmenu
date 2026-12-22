package br.com.yourmenu.order.entrypoint.controller;

import br.com.yourmenu.order.dataprovider.kitchen.KitchenHttpClient;
import br.com.yourmenu.order.entrypoint.controller.dto.requests.PatchOrderItemStatusRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import br.com.yourmenu.order.config.SecurityConfiguration.StaffIdentity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import java.util.UUID;

@RestController
public class KitchenOrderController {
    private final KitchenHttpClient kitchen;

    public KitchenOrderController(KitchenHttpClient kitchen) {
        this.kitchen = kitchen;
    }

    @GetMapping("/establishments/{slug}/kitchen/orders")
    @Operation(summary = "Consulta a fila atual no serviço privado de cozinha")
    public List<KitchenHttpClient.KitchenOrder> findAll(@AuthenticationPrincipal StaffIdentity staff) {
        return kitchen.queue(staff.establishmentId());
    }

    @PatchMapping("/establishments/{slug}/orders/{orderId}/items/{orderItemId}/status")
    @Operation(summary = "Avança um item na cozinha. A confirmação chega ao serviço de pedidos por Kafka.")
    public KitchenHttpClient.KitchenOrder update(@AuthenticationPrincipal StaffIdentity staff, @PathVariable UUID orderId, @PathVariable UUID orderItemId,
                           @RequestBody @Valid PatchOrderItemStatusRequestDTO request) {
        return kitchen.update(staff.establishmentId(), orderId, orderItemId, request);
    }
}
