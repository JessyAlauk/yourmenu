package br.com.yourmenu.order.entrypoint.controller.dto.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record PostTabRequestDTO(@NotNull UUID customerId, @NotNull @Positive Integer tableNumber) {}
