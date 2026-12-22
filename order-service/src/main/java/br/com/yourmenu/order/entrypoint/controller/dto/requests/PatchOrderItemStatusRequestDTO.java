package br.com.yourmenu.order.entrypoint.controller.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record PatchOrderItemStatusRequestDTO(
        @NotNull @Schema(description = "Próxima etapa operacional. Repetir a etapa atual é idempotente.") Status status) {
    public enum Status { PREPARING, PREPARED, DELIVERED }
}
