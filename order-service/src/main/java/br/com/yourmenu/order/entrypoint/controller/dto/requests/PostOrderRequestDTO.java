package br.com.yourmenu.order.entrypoint.controller.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;
import java.util.UUID;

public record PostOrderRequestDTO(@NotEmpty @Schema(description = "Itens e quantidades escolhidos do cardápio") List<@NotNull @Valid Item> items) {
    public record Item(@NotNull @Schema(format = "uuid") UUID menuItemId,
                       @NotNull @Positive @Schema(minimum = "1") Integer quantity) {}
}
