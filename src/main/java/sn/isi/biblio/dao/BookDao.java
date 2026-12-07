package sn.isi.biblio.dao;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;
import sn.isi.biblio.model.Book;

public interface BookDao extends GenericDao<Book, Integer> {

    /** Lecture dans une transaction existante (même Connection). */
    Optional<Book> findById(Connection cnx, int id);

    Optional<Book> findByIsbn(String isbn);
    List<Book> findByTitle(String keyword);
    List<Book> searchByIsbn(String keyword);
    List<Book> findByAuthorName(String keyword);
    List<Book> findByAuthorId(int authorId);
    List<Book> findByCategoryLabel(String keyword);

    /** Pagination LIMIT / OFFSET ; {@code page} commence à 1. */
    List<Book> findPage(int page, int pageSize);
    long count();

    /** Retire un exemplaire disponible. Renvoie false s'il n'y en a plus. */
    boolean decrementAvailableCopies(Connection cnx, int bookId);

    /** Remet un exemplaire en stock. Renvoie false si le stock est déjà au maximum. */
    boolean incrementAvailableCopies(Connection cnx, int bookId);
}
