package sn.isi.biblio.dao;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import sn.isi.biblio.model.Loan;

public interface LoanDao extends GenericDao<Loan, Integer> {

    /** INSERT dans la transaction de l'appelant (même Connection que le DAO des livres). */
    Loan save(Connection cnx, Loan loan);

    Optional<Loan> findById(Connection cnx, int id);

    /** Enregistre le retour. Renvoie false si l'emprunt n'existe pas ou est déjà rendu. */
    boolean markReturned(Connection cnx, int loanId, LocalDate returnDate, int penalty);

    int countInProgressByStudent(Connection cnx, int studentId);
    int countOverdueByStudent(Connection cnx, int studentId);
    int countInProgressByBook(int bookId);

    List<Loan> findInProgress();
    List<Loan> findOverdue();
    List<Loan> findByStudent(int studentId);
}
