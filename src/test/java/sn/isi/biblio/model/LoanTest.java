package sn.isi.biblio.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LoanTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 7);

    @Test
    void newLoanIsDueFourteenDaysAfterToday() {
        Loan loan = new Loan(1, 2);
        assertEquals(LocalDate.now(), loan.getLoanDate());
        assertEquals(LocalDate.now().plusDays(14), loan.getDueDate());
        assertTrue(loan.isInProgress());
        assertEquals(0, loan.getPenalty());
    }

    @Test
    void loanPastDueDateIsOverdueWithDaysCounted() {
        Loan loan = new Loan();
        loan.setDueDate(TODAY.minusDays(5));
        assertTrue(loan.isOverdue(TODAY));
        assertEquals(5, loan.getDaysOverdue(TODAY));
    }

    @Test
    void loanDueTodayIsNotOverdue() {
        Loan loan = new Loan();
        loan.setDueDate(TODAY);
        assertFalse(loan.isOverdue(TODAY));
        assertEquals(0, loan.getDaysOverdue(TODAY));
    }

    @Test
    void returnedLoanIsNeverOverdue() {
        Loan loan = new Loan();
        loan.setDueDate(TODAY.minusDays(10));
        loan.setReturnDate(TODAY.minusDays(8));
        assertFalse(loan.isInProgress());
        assertFalse(loan.isOverdue(TODAY));
        assertEquals(2, loan.getDaysOverdue(TODAY)); // retard constaté au moment du retour
    }
}
