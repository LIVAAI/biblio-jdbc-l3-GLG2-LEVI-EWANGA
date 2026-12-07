package sn.isi.biblio.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PenaltyTest {

    private static final LocalDate DUE = LocalDate.of(2026, 11, 20);

    @Test
    void noPenaltyWhenReturnedOnTimeOrEarly() {
        assertEquals(0, LoanService.computePenalty(DUE, DUE));
        assertEquals(0, LoanService.computePenalty(DUE, DUE.minusDays(3)));
    }

    @Test
    void hundredFcfaPerDayOfDelay() {
        assertEquals(100, LoanService.computePenalty(DUE, DUE.plusDays(1)));
        assertEquals(700, LoanService.computePenalty(DUE, DUE.plusDays(7)));
    }
}
