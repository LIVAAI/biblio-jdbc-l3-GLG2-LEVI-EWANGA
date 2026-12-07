package sn.isi.biblio.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.AuthorDaoImpl;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.dao.StudentDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

/**
 * Tests d'intégration des transactions. Ils ont besoin d'une base PostgreSQL/MySQL
 * démarrée avec le schéma chargé ; sinon ils sont ignorés (et non en échec).
 * Chaque test crée ses propres données et les supprime à la fin.
 */
class LoanServiceDbTest {

    private final CategoryDao categoryDao = new CategoryDaoImpl();
    private final AuthorDao authorDao = new AuthorDaoImpl();
    private final BookDao bookDao = new BookDaoImpl();
    private final StudentDao studentDao = new StudentDaoImpl();
    private final LoanDao loanDao = new LoanDaoImpl();

    private Category category;
    private Author author;
    private Student student;
    private final List<Book> books = new ArrayList<>();

    @BeforeEach
    void setUp() {
        Assumptions.assumeTrue(databaseAvailable(), "Base de données indisponible : test ignoré");
        String unique = String.valueOf(System.nanoTime());
        category = categoryDao.save(new Category("TEST-" + unique));
        author = authorDao.save(new Author("TestAuthor" + unique, "T", "Test"));
        student = studentDao.save(new Student("T" + unique.substring(unique.length() - 15),
                "Test", "Student", "t" + unique + "@test.example", "Test", "L3"));
    }

    @AfterEach
    void tearDown() {
        if (student == null) {
            return;
        }
        for (Loan l : loanDao.findByStudent(student.getId())) {
            loanDao.deleteById(l.getId());
        }
        for (Book b : books) {
            bookDao.deleteById(b.getId());
        }
        studentDao.deleteById(student.getId());
        authorDao.deleteById(author.getId());
        categoryDao.deleteById(category.getId());
    }

    @Test
    void borrowThenReturnUpdatesStockAndLoan() {
        Book book = newBook(2);
        LoanService service = new LoanService();

        Loan loan = service.borrowBook(student.getId(), book.getId());
        assertEquals(1, stockOf(book));
        assertTrue(loanDao.findById(loan.getId()).orElseThrow().isInProgress());

        Loan returned = service.returnBook(loan.getId());
        assertEquals(2, stockOf(book));
        assertEquals(0, returned.getPenalty());
        assertThrows(BusinessRuleException.class, () -> service.returnBook(loan.getId())); // déjà rendu
    }

    @Test
    void refusedBorrowLeavesDatabaseUnchanged() {
        // L'étudiant a déjà un emprunt en retard : tout nouvel emprunt doit être refusé.
        Book overdueBook = newBook(1);
        Loan overdue = new Loan(student.getId(), overdueBook.getId());
        overdue.setLoanDate(LocalDate.now().minusDays(30));
        overdue.setDueDate(LocalDate.now().minusDays(16));
        loanDao.save(overdue);

        Book wanted = newBook(2);
        int loansBefore = loanDao.findByStudent(student.getId()).size();

        assertThrows(BusinessRuleException.class,
                () -> new LoanService().borrowBook(student.getId(), wanted.getId()));

        assertEquals(loansBefore, loanDao.findByStudent(student.getId()).size());
        assertEquals(2, stockOf(wanted));
    }

    @Test
    void failureAfterInsertRollsBackTheLoan() {
        // On simule une panne APRÈS l'INSERT de l'emprunt, pendant la décrémentation du stock :
        // le rollback doit annuler aussi l'INSERT.
        Book book = newBook(2);
        BookDao failingBookDao = new BookDaoImpl() {
            @Override
            public boolean decrementAvailableCopies(Connection cnx, int bookId) {
                throw new DaoException("Panne simulée");
            }
        };
        LoanService service = new LoanService(loanDao, failingBookDao, studentDao);

        assertThrows(DaoException.class, () -> service.borrowBook(student.getId(), book.getId()));

        assertTrue(loanDao.findByStudent(student.getId()).isEmpty(), "L'INSERT doit être annulé");
        assertEquals(2, stockOf(book));
    }

    @Test
    void fourthSimultaneousLoanIsRefused() {
        LoanService service = new LoanService();
        for (int i = 0; i < LoanService.MAX_LOANS_IN_PROGRESS; i++) {
            service.borrowBook(student.getId(), newBook(1).getId());
        }
        Book fourth = newBook(1);
        assertThrows(BusinessRuleException.class, () -> service.borrowBook(student.getId(), fourth.getId()));
        assertEquals(1, stockOf(fourth));
    }

    @Test
    void borrowRefusedWhenNoCopyAvailable() {
        Book book = newBook(1);
        Student other = studentDao.save(new Student("O" + System.nanoTime() % 1_000_000_000L,
                "Other", "Student", "o" + System.nanoTime() + "@test.example", "Test", "L2"));
        try {
            LoanService service = new LoanService();
            service.borrowBook(other.getId(), book.getId());
            assertThrows(BusinessRuleException.class, () -> service.borrowBook(student.getId(), book.getId()));
            assertEquals(0, stockOf(book));
        } finally {
            for (Loan l : loanDao.findByStudent(other.getId())) {
                loanDao.deleteById(l.getId());
            }
            // le livre est supprimé dans tearDown, après l'étudiant de test : on supprime d'abord l'autre
            studentDao.deleteById(other.getId());
        }
    }

    // ---------- utilitaires ----------

    private Book newBook(int copies) {
        String isbn = String.valueOf(1_000_000_000_000L + (System.nanoTime() % 8_999_999_999_999L));
        Book b = bookDao.save(new Book(isbn, "Livre de test", 2020, "Test", 100, copies, category, author));
        books.add(b);
        return b;
    }

    private int stockOf(Book book) {
        return bookDao.findById(book.getId()).orElseThrow().getAvailableCopies();
    }

    private static boolean databaseAvailable() {
        try (Connection ignored = DatabaseConnection.getConnection()) {
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
