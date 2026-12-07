package sn.isi.biblio.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;

public class BookDaoImpl implements BookDao {

    // Une seule requête avec JOIN : livre + catégorie + auteur.
    private static final String BASE_SELECT =
        "SELECT b.id, b.isbn, b.title, b.publication_year, b.publisher, b.page_count, " +
        "       b.total_copies, b.available_copies, " +
        "       c.id AS category_id, c.label AS category_label, " +
        "       a.id AS author_id, a.last_name, a.first_name, a.nationality " +
        "FROM book b " +
        "JOIN category c ON c.id = b.category_id " +
        "JOIN author a ON a.id = b.author_id ";
    private static final String ORDER = "ORDER BY b.title, b.id";

    private static final String INSERT =
        "INSERT INTO book (isbn, title, publication_year, publisher, page_count, " +
        "total_copies, available_copies, category_id, author_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
        "UPDATE book SET isbn = ?, title = ?, publication_year = ?, publisher = ?, page_count = ?, " +
        "total_copies = ?, available_copies = ?, category_id = ?, author_id = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM book WHERE id = ?";
    private static final String COUNT = "SELECT COUNT(*) FROM book";
    private static final String DECREMENT =
        "UPDATE book SET available_copies = available_copies - 1 WHERE id = ? AND available_copies > 0";
    private static final String INCREMENT =
        "UPDATE book SET available_copies = available_copies + 1 WHERE id = ? AND available_copies < total_copies";

    // ---------- CRUD ----------

    @Override
    public Book save(Book book) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            JdbcUtil.setNullableInt(ps, 3, book.getPublicationYear());
            JdbcUtil.setNullableString(ps, 4, book.getPublisher());
            JdbcUtil.setNullableInt(ps, 5, book.getPageCount());
            ps.setInt(6, book.getTotalCopies());
            ps.setInt(7, book.getAvailableCopies());
            ps.setInt(8, book.getCategory().getId());
            ps.setInt(9, book.getAuthor().getId());
            ps.executeUpdate();
            book.setId(JdbcUtil.generatedId(ps));
            return book;
        } catch (SQLException e) {
            throw new DaoException("Enregistrement du livre impossible", e);
        }
    }

    @Override
    public Optional<Book> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return findById(cnx, id);
        } catch (SQLException e) {
            throw new DaoException("Lecture du livre impossible", e);
        }
    }

    @Override
    public Optional<Book> findById(Connection cnx, int id) {
        try (PreparedStatement ps = cnx.prepareStatement(BASE_SELECT + "WHERE b.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture du livre impossible", e);
        }
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        List<Book> list = query(BASE_SELECT + "WHERE b.isbn = ? " + ORDER, isbn);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    public List<Book> findAll() {
        return query(BASE_SELECT + ORDER);
    }

    @Override
    public boolean update(Book book) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(UPDATE)) {
            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            JdbcUtil.setNullableInt(ps, 3, book.getPublicationYear());
            JdbcUtil.setNullableString(ps, 4, book.getPublisher());
            JdbcUtil.setNullableInt(ps, 5, book.getPageCount());
            ps.setInt(6, book.getTotalCopies());
            ps.setInt(7, book.getAvailableCopies());
            ps.setInt(8, book.getCategory().getId());
            ps.setInt(9, book.getAuthor().getId());
            ps.setInt(10, book.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Modification du livre impossible", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Suppression du livre impossible", e);
        }
    }

    // ---------- Recherches ----------

    @Override
    public List<Book> findByTitle(String keyword) {
        return query(BASE_SELECT + "WHERE LOWER(b.title) LIKE LOWER(?) " + ORDER,
                JdbcUtil.contains(keyword));
    }

    @Override
    public List<Book> searchByIsbn(String keyword) {
        // on ignore tirets, espaces et casse : « 9782100000010 » retrouve « 978-2-1000-0001-0 »
        return query(BASE_SELECT
                + "WHERE UPPER(REPLACE(REPLACE(b.isbn, '-', ''), ' ', '')) LIKE ? " + ORDER,
                JdbcUtil.contains(keyword.replace("-", "").replace(" ", "").toUpperCase()));
    }

    @Override
    public List<Book> findByAuthorName(String keyword) {
        String p = JdbcUtil.contains(keyword);
        return query(BASE_SELECT
                + "WHERE LOWER(a.last_name) LIKE LOWER(?) OR LOWER(a.first_name) LIKE LOWER(?) " + ORDER,
                p, p);
    }

    @Override
    public List<Book> findByAuthorId(int authorId) {
        return query(BASE_SELECT + "WHERE a.id = ? " + ORDER, authorId);
    }

    @Override
    public List<Book> findByCategoryLabel(String keyword) {
        return query(BASE_SELECT + "WHERE LOWER(c.label) LIKE LOWER(?) " + ORDER,
                JdbcUtil.contains(keyword));
    }

    // ---------- Pagination ----------

    @Override
    public List<Book> findPage(int page, int pageSize) {
        int offset = (Math.max(page, 1) - 1) * pageSize;
        return query(BASE_SELECT + ORDER + " LIMIT ? OFFSET ?", pageSize, offset);
    }

    @Override
    public long count() {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(COUNT);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0;
        } catch (SQLException e) {
            throw new DaoException("Comptage des livres impossible", e);
        }
    }

    // ---------- Stock (participent à la transaction de l'appelant) ----------

    @Override
    public boolean decrementAvailableCopies(Connection cnx, int bookId) {
        return updateStock(cnx, DECREMENT, bookId);
    }

    @Override
    public boolean incrementAvailableCopies(Connection cnx, int bookId) {
        return updateStock(cnx, INCREMENT, bookId);
    }

    private boolean updateStock(Connection cnx, String sql, int bookId) {
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Mise à jour du stock impossible", e);
        }
    }

    // ---------- Utilitaires ----------

    private List<Book> query(String sql, Object... params) {
        List<Book> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                if (params[i] instanceof Integer n) {
                    ps.setInt(i + 1, n);
                } else {
                    ps.setString(i + 1, (String) params[i]);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture des livres impossible", e);
        }
        return list;
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setId(rs.getInt("id"));
        b.setIsbn(rs.getString("isbn"));
        b.setTitle(rs.getString("title"));
        b.setPublicationYear(JdbcUtil.getNullableInt(rs, "publication_year"));
        b.setPublisher(rs.getString("publisher"));
        b.setPageCount(JdbcUtil.getNullableInt(rs, "page_count"));
        b.setTotalCopies(rs.getInt("total_copies"));
        b.setAvailableCopies(rs.getInt("available_copies"));
        b.setCategory(new Category(rs.getInt("category_id"), rs.getString("category_label")));
        b.setAuthor(new Author(rs.getInt("author_id"), rs.getString("last_name"),
                rs.getString("first_name"), rs.getString("nationality")));
        return b;
    }
}
