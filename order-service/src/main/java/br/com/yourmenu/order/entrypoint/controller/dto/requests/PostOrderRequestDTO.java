package br.com.yourmenu.order.entrypoint.controller.dto.requests;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;
import java.util.UUID;

public record PostOrderRequestDTO(@NotEmpty List<@NotNull @Valid Item> items) {
    public record Item(@NotNull UUID menuItemId, @NotNull @Positive Integer quantity) {}
}
