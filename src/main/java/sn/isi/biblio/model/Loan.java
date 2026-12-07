package sn.isi.biblio.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Loan {

    public static final int LOAN_DURATION_DAYS = 14;

    private int id;
    private Student student;
    private Book book;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private int penalty;

    public Loan() { }

    /** Nouvel emprunt : date d'emprunt = aujourd'hui, retour prévu = +14 jours. */
    public Loan(int studentId, int bookId) {
        this.student = new Student();
        this.student.setId(studentId);
        this.book = new Book();
        this.book.setId(bookId);
        this.loanDate = LocalDate.now();
        this.dueDate = loanDate.plusDays(LOAN_DURATION_DAYS);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }
    public LocalDate getLoanDate() { return loanDate; }
    public void setLoanDate(LocalDate loanDate) { this.loanDate = loanDate; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public int getPenalty() { return penalty; }
    public void setPenalty(int penalty) { this.penalty = penalty; }

    /** En cours : le livre n'est pas encore rendu (return_date IS NULL). */
    public boolean isInProgress() {
        return returnDate == null;
    }

    /** En retard : en cours et date de retour prévue dépassée (due_date &lt; aujourd'hui). */
    public boolean isOverdue(LocalDate today) {
        return isInProgress() && dueDate.isBefore(today);
    }

    public boolean isOverdue() {
        return isOverdue(LocalDate.now());
    }

    /**
     * Nombre de jours de retard : jusqu'à {@code today} si le livre n'est pas rendu,
     * jusqu'à la date de retour effective sinon. Jamais négatif.
     */
    public long getDaysOverdue(LocalDate today) {
        LocalDate end = (returnDate != null) ? returnDate : today;
        return Math.max(0, ChronoUnit.DAYS.between(dueDate, end));
    }

    public long getDaysOverdue() {
        return getDaysOverdue(LocalDate.now());
    }

    @Override
    public String toString() {
        return "Loan{id=" + id + ", studentId=" + (student == null ? null : student.getId())
                + ", bookId=" + (book == null ? null : book.getId())
                + ", loanDate=" + loanDate + ", dueDate=" + dueDate
                + ", returnDate=" + returnDate + ", penalty=" + penalty + "}";
    }
}
