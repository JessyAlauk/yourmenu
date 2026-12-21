package br.com.yourmenu.order.core.domain;

import br.com.yourmenu.order.core.exception.OrderException;
import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static br.com.yourmenu.order.core.exception.OrderException.Code.*;
import static org.junit.jupiter.api.Assertions.*;

class AlcoholAgePolicyTest {
    @Test
    void rejectsTheEveOfTheBirthdayInSaoPaulo() {
        var policy = policyAt("2026-06-04T02:59:59Z");
        assertEquals(AGE_REQUIREMENT_NOT_MET,
                assertThrows(OrderException.class, () -> policy.verify(LocalDate.parse("2008-06-04"))).code());
    }

    @Test
    void rejectsMissingAndFutureBirthDates() {
        var policy = policyAt("2026-06-04T03:00:00Z");
        assertEquals(CUSTOMER_AGE_UNVERIFIED,
                assertThrows(OrderException.class, () -> policy.verify(null)).code());
        assertEquals(CUSTOMER_AGE_UNVERIFIED,
                assertThrows(OrderException.class, () -> policy.verify(LocalDate.parse("2026-06-05"))).code());
    }

    @Test
    void acceptsTheBirthdayAtTheStartOfTheLocalDay() {
        assertDoesNotThrow(() -> policyAt("2026-06-04T03:00:00Z").verify(LocalDate.parse("2008-06-04")));
    }

    @Test
    void usesMarchFirstForLeapDayBirthdaysInCommonYears() {
        var birthDate = LocalDate.parse("2008-02-29");
        assertEquals(AGE_REQUIREMENT_NOT_MET, assertThrows(OrderException.class,
                () -> policyAt("2026-03-01T02:59:59Z").verify(birthDate)).code());
        assertDoesNotThrow(() -> policyAt("2026-03-01T03:00:00Z").verify(birthDate));
    }

    private AlcoholAgePolicy policyAt(String instant) {
        return new AlcoholAgePolicy(Clock.fixed(Instant.parse(instant), ZoneOffset.UTC));
    }
}
