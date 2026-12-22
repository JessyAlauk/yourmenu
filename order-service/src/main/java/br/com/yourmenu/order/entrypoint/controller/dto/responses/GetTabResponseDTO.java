package br.com.yourmenu.order.entrypoint.controller.dto.responses;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record GetTabResponseDTO(UUID tabId, UUID occupancyId, long tabNumber, @Schema(description = "Valor BRL decimal em texto", nullable = true) String closedTotal, int tableNumber, Instant createdAt,
                                List<GetOrderResponseDTO> orders) {}
