package br.com.yourmenu.order.entrypoint.controller.dto.responses;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record GetTabResponseDTO(UUID tabId, UUID customerId, int tableNumber, Instant createdAt,
                                List<GetOrderResponseDTO> orders) {}
