package sn.isi.biblio.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

public class LoanDaoImpl implements LoanDao {

    // Un emprunt est toujours chargé avec son étudiant et son livre (titre) en une requête.
    private static final String BASE_SELECT =
        "SELECT l.id, l.loan_date, l.due_date, l.return_date, l.penalty, " +
        "       s.id AS student_id, s.student_number, s.last_name, s.first_name, s.email, " +
        "       s.program, s.level, " +
        "       b.id AS book_id, b.isbn, b.title " +
        "FROM loan l " +
        "JOIN student s ON s.id = l.student_id " +
        "JOIN book b ON b.id = l.book_id ";

    private static final String INSERT =
        "INSERT INTO loan (student_id, book_id, loan_date, due_date, return_date, penalty) " +
        "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
        "UPDATE loan SET student_id = ?, book_id = ?, loan_date = ?, due_date = ?, " +
        "return_date = ?, penalty = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM loan WHERE id = ?";
    private static final String MARK_RETURNED =
        "UPDATE loan SET return_date = ?, penalty = ? WHERE id = ? AND return_date IS NULL";
    private static final String COUNT_IN_PROGRESS_STUDENT =
        "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL";
    private static final String COUNT_OVERDUE_STUDENT =
        "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL AND due_date < CURRENT_DATE";
    private static final String COUNT_IN_PROGRESS_BOOK =
        "SELECT COUNT(*) FROM loan WHERE book_id = ? AND return_date IS NULL";

    // ---------- CRUD ----------

    @Override
    public Loan save(Loan loan) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return save(cnx, loan);
        } catch (SQLException e) {
            throw new DaoException("Enregistrement de l'emprunt impossible", e);
        }
    }

    @Override
    public Loan save(Connection cnx, Loan loan) {
        try (PreparedStatement ps = cnx.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, loan.getStudent().getId());
            ps.setInt(2, loan.getBook().getId());
            ps.setDate(3, Date.valueOf(loan.getLoanDate()));
            ps.setDate(4, Date.valueOf(loan.getDueDate()));
            setNullableDate(ps, 5, loan.getReturnDate());
            ps.setInt(6, loan.getPenalty());
            ps.executeUpdate();
            loan.setId(JdbcUtil.generatedId(ps));
            return loan;
        } catch (SQLException e) {
            throw new DaoException("Enregistrement de l'emprunt impossible", e);
        }
    }

    @Override
    public Optional<Loan> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return findById(cnx, id);
        } catch (SQLException e) {
            throw new DaoException("Lecture de l'emprunt impossible", e);
        }
    }

    @Override
    public Optional<Loan> findById(Connection cnx, int id) {
        try (PreparedStatement ps = cnx.prepareStatement(BASE_SELECT + "WHERE l.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture de l'emprunt impossible", e);
        }
    }

    @Override
    public List<Loan> findAll() {
        return queryList(BASE_SELECT + "ORDER BY l.loan_date DESC, l.id DESC", null);
    }

    @Override
    public boolean update(Loan loan) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(UPDATE)) {
            ps.setInt(1, loan.getStudent().getId());
            ps.setInt(2, loan.getBook().getId());
            ps.setDate(3, Date.valueOf(loan.getLoanDate()));
            ps.setDate(4, Date.valueOf(loan.getDueDate()));
            setNullableDate(ps, 5, loan.getReturnDate());
            ps.setInt(6, loan.getPenalty());
            ps.setInt(7, loan.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Modification de l'emprunt impossible", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Suppression de l'emprunt impossible", e);
        }
    }

    // ---------- Retour ----------

    @Override
    public boolean markReturned(Connection cnx, int loanId, LocalDate returnDate, int penalty) {
        try (PreparedStatement ps = cnx.prepareStatement(MARK_RETURNED)) {
            ps.setDate(1, Date.valueOf(returnDate));
            ps.setInt(2, penalty);
            ps.setInt(3, loanId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Enregistrement du retour impossible", e);
        }
    }

    // ---------- Compteurs (règles métier) ----------

    @Override
    public int countInProgressByStudent(Connection cnx, int studentId) {
        return count(cnx, COUNT_IN_PROGRESS_STUDENT, studentId);
    }

    @Override
    public int countOverdueByStudent(Connection cnx, int studentId) {
        return count(cnx, COUNT_OVERDUE_STUDENT, studentId);
    }

    @Override
    public int countInProgressByBook(int bookId) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return count(cnx, COUNT_IN_PROGRESS_BOOK, bookId);
        } catch (SQLException e) {
            throw new DaoException("Comptage des emprunts impossible", e);
        }
    }

    private int count(Connection cnx, String sql, int id) {
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Comptage des emprunts impossible", e);
        }
    }

    // ---------- Listes ----------

    @Override
    public List<Loan> findInProgress() {
        return queryList(BASE_SELECT + "WHERE l.return_date IS NULL ORDER BY l.due_date, l.id", null);
    }

    @Override
    public List<Loan> findOverdue() {
        return queryList(BASE_SELECT
                + "WHERE l.return_date IS NULL AND l.due_date < CURRENT_DATE ORDER BY l.due_date, l.id", null);
    }

    @Override
    public List<Loan> findByStudent(int studentId) {
        return queryList(BASE_SELECT + "WHERE l.student_id = ? ORDER BY l.loan_date DESC, l.id DESC",
                studentId);
    }

    // ---------- Utilitaires ----------

    private List<Loan> queryList(String sql, Integer param) {
        List<Loan> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            if (param != null) {
                ps.setInt(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture des emprunts impossible", e);
        }
        return list;
    }

    private static void setNullableDate(PreparedStatement ps, int index, LocalDate date) throws SQLException {
        if (date == null) {
            ps.setNull(index, java.sql.Types.DATE);
        } else {
            ps.setDate(index, Date.valueOf(date));
        }
    }

    private Loan mapRow(ResultSet rs) throws SQLException {
        Student s = new Student(rs.getString("student_number"), rs.getString("last_name"),
                rs.getString("first_name"), rs.getString("email"),
                rs.getString("program"), rs.getString("level"));
        s.setId(rs.getInt("student_id"));

        Book b = new Book();
        b.setId(rs.getInt("book_id"));
        b.setIsbn(rs.getString("isbn"));
        b.setTitle(rs.getString("title"));

        Loan loan = new Loan();
        loan.setId(rs.getInt("id"));
        loan.setStudent(s);
        loan.setBook(b);
        loan.setLoanDate(rs.getDate("loan_date").toLocalDate());
        loan.setDueDate(rs.getDate("due_date").toLocalDate());
        Date returned = rs.getDate("return_date");
        loan.setReturnDate(returned == null ? null : returned.toLocalDate());
        loan.setPenalty(rs.getInt("penalty"));
        return loan;
    }
}
