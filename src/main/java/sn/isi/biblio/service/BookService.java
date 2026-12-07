package sn.isi.biblio.service;

import java.time.LocalDate;
import java.util.List;
import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.AuthorDaoImpl;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.Page;

public class BookService {

    public static final int PAGE_SIZE = 10;

    private final BookDao bookDao;
    private final CategoryDao categoryDao;
    private final AuthorDao authorDao;
    private final LoanDao loanDao;

    public BookService() {
        this(new BookDaoImpl(), new CategoryDaoImpl(), new AuthorDaoImpl(), new LoanDaoImpl());
    }

    public BookService(BookDao bookDao, CategoryDao categoryDao, AuthorDao authorDao, LoanDao loanDao) {
        this.bookDao = bookDao;
        this.categoryDao = categoryDao;
        this.authorDao = authorDao;
        this.loanDao = loanDao;
    }

    public Book create(String isbn, String title, Integer year, String publisher, Integer pages,
                       int categoryId, int authorId, int totalCopies) {
        String cleanIsbn = Validation.requireIsbn(isbn);
        Validation.require(bookDao.findByIsbn(cleanIsbn).isEmpty(),
                "Un livre avec l'ISBN " + cleanIsbn + " existe déjà.");
        Validation.require(totalCopies >= 1, "Le nombre d'exemplaires doit être au moins 1.");

        Book book = new Book(cleanIsbn,
                Validation.requireText(title, "Le titre", 255),
                checkYear(year),
                Validation.optionalText(publisher, "L'éditeur", 150),
                checkPages(pages),
                totalCopies,
                findCategory(categoryId),
                findAuthor(authorId));
        try {
            return bookDao.save(book);
        } catch (DaoException e) {
            throw e.isConstraintViolation()
                    ? new BusinessRuleException("Un livre avec l'ISBN " + cleanIsbn + " existe déjà.") : e;
        }
    }

    /**
     * Modifie un livre. Le stock disponible est recalculé : total - emprunts en cours.
     * On ne peut pas descendre le total sous le nombre d'exemplaires actuellement empruntés.
     */
    public Book update(Book book) {
        Book existing = get(book.getId());
        book.setIsbn(Validation.requireIsbn(book.getIsbn()));
        bookDao.findByIsbn(book.getIsbn()).ifPresent(other -> {
            if (other.getId() != book.getId()) {
                throw new BusinessRuleException("Un livre avec l'ISBN " + book.getIsbn() + " existe déjà.");
            }
        });
        book.setTitle(Validation.requireText(book.getTitle(), "Le titre", 255));
        book.setPublisher(Validation.optionalText(book.getPublisher(), "L'éditeur", 150));
        checkYear(book.getPublicationYear());
        checkPages(book.getPageCount());
        book.setCategory(findCategory(book.getCategory().getId()));
        book.setAuthor(findAuthor(book.getAuthor().getId()));

        int borrowed = loanDao.countInProgressByBook(existing.getId());
        if (book.getTotalCopies() < Math.max(borrowed, 1)) {
            throw new BusinessRuleException("Total d'exemplaires invalide : " + borrowed
                    + " exemplaire(s) sont actuellement empruntés (minimum 1).");
        }
        book.setAvailableCopies(book.getTotalCopies() - borrowed);
        try {
            bookDao.update(book);
        } catch (DaoException e) {
            throw e.isConstraintViolation()
                    ? new BusinessRuleException("Modification refusée : contrainte de la base violée.") : e;
        }
        return book;
    }

    /** Suppression refusée si un emprunt est en cours (ou s'il existe un historique d'emprunts). */
    public void delete(int id) {
        Book book = get(id);
        int inProgress = loanDao.countInProgressByBook(id);
        if (inProgress > 0) {
            throw new BusinessRuleException("Suppression refusée : « " + book.getTitle() + " » a "
                    + inProgress + " emprunt(s) en cours.");
        }
        try {
            bookDao.deleteById(id);
        } catch (DaoException e) {
            if (e.isConstraintViolation()) {
                throw new BusinessRuleException("Suppression refusée : « " + book.getTitle()
                        + " » figure dans l'historique des emprunts.");
            }
            throw e;
        }
    }

    public Book get(int id) {
        return bookDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Livre introuvable (id " + id + ")."));
    }

    public List<Book> searchByTitle(String keyword) {
        return bookDao.findByTitle(Validation.requireText(keyword, "Le mot-clé", 255));
    }

    public List<Book> searchByIsbn(String keyword) {
        return bookDao.searchByIsbn(Validation.requireText(keyword, "Le mot-clé", 17));
    }

    public List<Book> searchByAuthor(String keyword) {
        return bookDao.findByAuthorName(Validation.requireText(keyword, "Le mot-clé", 100));
    }

    public List<Book> searchByCategory(String keyword) {
        return bookDao.findByCategoryLabel(Validation.requireText(keyword, "Le mot-clé", 100));
    }

    /** Liste paginée (10 livres par page). */
    public Page<Book> listPage(int page) {
        long total = bookDao.count();
        int lastPage = (int) Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
        int safePage = Math.min(Math.max(page, 1), lastPage);
        return new Page<>(bookDao.findPage(safePage, PAGE_SIZE), safePage, PAGE_SIZE, total);
    }

    private Category findCategory(int id) {
        return categoryDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Catégorie introuvable (id " + id + ")."));
    }

    private Author findAuthor(int id) {
        return authorDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Auteur introuvable (id " + id + ")."));
    }

    private Integer checkYear(Integer year) {
        if (year != null) {
            Validation.require(year >= 1000 && year <= LocalDate.now().getYear() + 1,
                    "Année de publication invalide : " + year);
        }
        return year;
    }

    private Integer checkPages(Integer pages) {
        if (pages != null) {
            Validation.require(pages > 0, "Le nombre de pages doit être positif.");
        }
        return pages;
    }
}
