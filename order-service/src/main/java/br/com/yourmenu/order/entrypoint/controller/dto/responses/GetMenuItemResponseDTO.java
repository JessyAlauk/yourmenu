package br.com.yourmenu.order.entrypoint.controller.dto.responses;

import java.util.UUID;

public record GetMenuItemResponseDTO(UUID menuItemId, String name, boolean alcoholic) {}
