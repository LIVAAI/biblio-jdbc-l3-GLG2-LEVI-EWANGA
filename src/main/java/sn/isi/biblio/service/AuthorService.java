package sn.isi.biblio.service;

import java.util.List;
import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.AuthorDaoImpl;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;

public class AuthorService {

    private final AuthorDao authorDao;
    private final BookDao bookDao;

    public AuthorService() {
        this(new AuthorDaoImpl(), new BookDaoImpl());
    }

    public AuthorService(AuthorDao authorDao, BookDao bookDao) {
        this.authorDao = authorDao;
        this.bookDao = bookDao;
    }

    public Author create(String lastName, String firstName, String nationality) {
        Author a = new Author(
                Validation.requireText(lastName, "Le nom", 100),
                Validation.optionalText(firstName, "Le prénom", 100),
                Validation.optionalText(nationality, "La nationalité", 60));
        return authorDao.save(a);
    }

    public Author update(int id, String lastName, String firstName, String nationality) {
        Author a = get(id);
        a.setLastName(Validation.requireText(lastName, "Le nom", 100));
        a.setFirstName(Validation.optionalText(firstName, "Le prénom", 100));
        a.setNationality(Validation.optionalText(nationality, "La nationalité", 60));
        authorDao.update(a);
        return a;
    }

    /** Un auteur qui a encore des livres ne peut pas être supprimé. */
    public void delete(int id) {
        Author a = get(id);
        int books = bookDao.findByAuthorId(id).size();
        if (books > 0) {
            throw new BusinessRuleException("Suppression refusée : " + a.getFullName()
                    + " est l'auteur de " + books + " livre(s) du fonds.");
        }
        authorDao.deleteById(id);
    }

    public Author get(int id) {
        return authorDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Auteur introuvable (id " + id + ")."));
    }

    public List<Author> findAll() {
        return authorDao.findAll();
    }

    public List<Author> searchByName(String keyword) {
        return authorDao.findByName(Validation.requireText(keyword, "Le mot-clé", 100));
    }

    public List<Book> booksOf(int authorId) {
        get(authorId); // vérifie que l'auteur existe
        return bookDao.findByAuthorId(authorId);
    }
}
