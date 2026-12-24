package br.com.yourmenu.order.entrypoint.controller.dto.responses;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

public record GetMenuItemResponseDTO(UUID menuItemId, String name, boolean alcoholic, @Schema(description = "Valor BRL decimal em texto", nullable = true) String unitPrice, boolean available, String description, UUID categoryId, UUID photoId) {}
