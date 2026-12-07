package sn.isi.biblio.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.dao.StudentDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;

public class LoanService {

    public static final int MAX_LOANS_IN_PROGRESS = 3;
    public static final int PENALTY_PER_DAY = 100; // FCFA

    private final LoanDao loanDao;
    private final BookDao bookDao;
    private final StudentDao studentDao;

    public LoanService() {
        this(new LoanDaoImpl(), new BookDaoImpl(), new StudentDaoImpl());
    }

    public LoanService(LoanDao loanDao, BookDao bookDao, StudentDao studentDao) {
        this.loanDao = loanDao;
        this.bookDao = bookDao;
        this.studentDao = studentDao;
    }

    /**
     * Enregistre un emprunt : règles métier + INSERT du prêt + décrémentation du stock
     * dans UNE SEULE transaction. La même Connection est passée aux deux DAO.
     */
    public Loan borrowBook(int studentId, int bookId) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                checkBusinessRules(cnx, studentId, bookId);
                Loan loan = loanDao.save(cnx, new Loan(studentId, bookId));
                if (!bookDao.decrementAvailableCopies(cnx, bookId)) {
                    throw new BusinessRuleException("Aucun exemplaire disponible pour ce livre.");
                }
                cnx.commit();
                return loan;
            } catch (Exception ex) {
                cnx.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DaoException("Emprunt impossible", ex);
        }
    }

    /**
     * Enregistre un retour : date de retour effective, pénalité éventuelle et
     * réincrémentation du stock dans une seule transaction.
     */
    public Loan returnBook(int loanId) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                Loan loan = loanDao.findById(cnx, loanId)
                        .orElseThrow(() -> new BusinessRuleException("Emprunt introuvable (id " + loanId + ")."));
                if (!loan.isInProgress()) {
                    throw new BusinessRuleException("Ce livre a déjà été rendu le " + loan.getReturnDate() + ".");
                }
                LocalDate today = LocalDate.now();
                int penalty = computePenalty(loan.getDueDate(), today);

                if (!loanDao.markReturned(cnx, loanId, today, penalty)) {
                    throw new BusinessRuleException("Ce livre a déjà été rendu.");
                }
                if (!bookDao.incrementAvailableCopies(cnx, loan.getBook().getId())) {
                    throw new DaoException("Incohérence du stock : retour annulé.");
                }
                cnx.commit();
                loan.setReturnDate(today);
                loan.setPenalty(penalty);
                return loan;
            } catch (Exception ex) {
                cnx.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DaoException("Retour impossible", ex);
        }
    }

    /** Règles métier vérifiées dans la transaction, avant l'emprunt. */
    void checkBusinessRules(Connection cnx, int studentId, int bookId) {
        var student = studentDao.findById(cnx, studentId)
                .orElseThrow(() -> new BusinessRuleException("Étudiant introuvable (id " + studentId + ")."));
        Book book = bookDao.findById(cnx, bookId)
                .orElseThrow(() -> new BusinessRuleException("Livre introuvable (id " + bookId + ")."));

        if (book.getAvailableCopies() < 1) {
            throw new BusinessRuleException("Aucun exemplaire disponible pour « " + book.getTitle() + " ».");
        }
        int overdue = loanDao.countOverdueByStudent(cnx, studentId);
        if (overdue > 0) {
            throw new BusinessRuleException(student.getFullName() + " a " + overdue
                    + " emprunt(s) en retard : emprunt refusé.");
        }
        int inProgress = loanDao.countInProgressByStudent(cnx, studentId);
        if (inProgress >= MAX_LOANS_IN_PROGRESS) {
            throw new BusinessRuleException(student.getFullName() + " a déjà " + inProgress
                    + " emprunts en cours (maximum " + MAX_LOANS_IN_PROGRESS + ").");
        }
    }

    /** Pénalité : 100 FCFA par jour de retard, 0 si le livre est rendu à temps. */
    public static int computePenalty(LocalDate dueDate, LocalDate returnDate) {
        long days = java.time.temporal.ChronoUnit.DAYS.between(dueDate, returnDate);
        return days > 0 ? (int) days * PENALTY_PER_DAY : 0;
    }

    public List<Loan> findInProgress() {
        return loanDao.findInProgress();
    }

    public List<Loan> findOverdue() {
        return loanDao.findOverdue();
    }
}
