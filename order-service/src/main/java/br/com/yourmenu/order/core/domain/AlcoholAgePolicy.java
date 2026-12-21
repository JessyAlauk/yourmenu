package br.com.yourmenu.order.core.domain;

import br.com.yourmenu.order.core.exception.OrderException;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

import static br.com.yourmenu.order.core.exception.OrderException.Code.AGE_REQUIREMENT_NOT_MET;
import static br.com.yourmenu.order.core.exception.OrderException.Code.CUSTOMER_AGE_UNVERIFIED;

public class AlcoholAgePolicy {
    private static final ZoneId AGE_ZONE = ZoneId.of("America/Sao_Paulo");
    private final Clock clock;

    public AlcoholAgePolicy(Clock clock) {
        this.clock = clock;
    }

    public void verify(LocalDate dateOfBirth) {
        LocalDate today = LocalDate.ofInstant(clock.instant(), AGE_ZONE);
        if (dateOfBirth == null || dateOfBirth.isAfter(today)) {
            throw new OrderException(CUSTOMER_AGE_UNVERIFIED, "The customer's age could not be verified");
        }
        if (ChronoUnit.YEARS.between(dateOfBirth, today) < 18) {
            throw new OrderException(AGE_REQUIREMENT_NOT_MET, "The customer must be at least 18 to order alcohol");
        }
    }
}
