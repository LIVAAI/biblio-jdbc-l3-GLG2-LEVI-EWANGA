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

public class AuthorDaoImpl implements AuthorDao {

    private static final String COLUMNS = "SELECT id, last_name, first_name, nationality FROM author ";
    private static final String INSERT =
        "INSERT INTO author (last_name, first_name, nationality) VALUES (?, ?, ?)";
    private static final String UPDATE =
        "UPDATE author SET last_name = ?, first_name = ?, nationality = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM author WHERE id = ?";

    @Override
    public Author save(Author author) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, author.getLastName());
            JdbcUtil.setNullableString(ps, 2, author.getFirstName());
            JdbcUtil.setNullableString(ps, 3, author.getNationality());
            ps.executeUpdate();
            author.setId(JdbcUtil.generatedId(ps));
            return author;
        } catch (SQLException e) {
            throw new DaoException("Enregistrement de l'auteur impossible", e);
        }
    }

    @Override
    public Optional<Author> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(COLUMNS + "WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture de l'auteur impossible", e);
        }
    }

    @Override
    public List<Author> findAll() {
        return queryList(COLUMNS + "ORDER BY last_name, first_name", null);
    }

    @Override
    public List<Author> findByName(String keyword) {
        return queryList(COLUMNS
                + "WHERE LOWER(last_name) LIKE LOWER(?) OR LOWER(first_name) LIKE LOWER(?) "
                + "ORDER BY last_name, first_name", JdbcUtil.contains(keyword));
    }

    @Override
    public boolean update(Author author) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(UPDATE)) {
            ps.setString(1, author.getLastName());
            JdbcUtil.setNullableString(ps, 2, author.getFirstName());
            JdbcUtil.setNullableString(ps, 3, author.getNationality());
            ps.setInt(4, author.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Modification de l'auteur impossible", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Suppression de l'auteur impossible", e);
        }
    }

    private List<Author> queryList(String sql, String pattern) {
        List<Author> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            if (pattern != null) {
                ps.setString(1, pattern);
                ps.setString(2, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture des auteurs impossible", e);
        }
        return list;
    }

    private Author mapRow(ResultSet rs) throws SQLException {
        return new Author(rs.getInt("id"), rs.getString("last_name"),
                rs.getString("first_name"), rs.getString("nationality"));
    }
}
