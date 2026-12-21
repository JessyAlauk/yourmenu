package br.com.yourmenu.order.core.domain;

import java.time.LocalDate;
import java.util.UUID;

public record CustomerDomain(UUID customerId, LocalDate dateOfBirth) {}
