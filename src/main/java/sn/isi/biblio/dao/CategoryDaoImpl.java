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
import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.CategoryCount;

public class CategoryDaoImpl implements CategoryDao {

    private static final String INSERT = "INSERT INTO category (label) VALUES (?)";
    private static final String SELECT_BY_ID = "SELECT id, label FROM category WHERE id = ?";
    private static final String SELECT_BY_LABEL = "SELECT id, label FROM category WHERE LOWER(label) = LOWER(?)";
    private static final String SELECT_ALL = "SELECT id, label FROM category ORDER BY label";
    private static final String UPDATE = "UPDATE category SET label = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM category WHERE id = ?";
    private static final String SELECT_WITH_COUNT =
        "SELECT c.id, c.label, COUNT(b.id) AS book_count " +
        "FROM category c LEFT JOIN book b ON b.category_id = c.id " +
        "GROUP BY c.id, c.label ORDER BY c.label";
    private static final String COUNT_BOOKS = "SELECT COUNT(*) FROM book WHERE category_id = ?";

    @Override
    public Category save(Category category) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, category.getLabel());
            ps.executeUpdate();
            category.setId(JdbcUtil.generatedId(ps));
            return category;
        } catch (SQLException e) {
            throw new DaoException("Enregistrement de la catégorie impossible", e);
        }
    }

    @Override
    public Optional<Category> findById(Integer id) {
        return queryOne(SELECT_BY_ID, id);
    }

    @Override
    public Optional<Category> findByLabel(String label) {
        return queryOne(SELECT_BY_LABEL, label);
    }

    @Override
    public List<Category> findAll() {
        List<Category> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture des catégories impossible", e);
        }
        return list;
    }

    @Override
    public boolean update(Category category) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(UPDATE)) {
            ps.setString(1, category.getLabel());
            ps.setInt(2, category.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Modification de la catégorie impossible", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Suppression de la catégorie impossible", e);
        }
    }

    @Override
    public List<CategoryCount> findAllWithBookCount() {
        List<CategoryCount> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(SELECT_WITH_COUNT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new CategoryCount(mapRow(rs), rs.getInt("book_count")));
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture des catégories impossible", e);
        }
        return list;
    }

    @Override
    public int countBooks(int categoryId) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(COUNT_BOOKS)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Comptage des livres de la catégorie impossible", e);
        }
    }

    private Optional<Category> queryOne(String sql, Object param) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            if (param instanceof Integer i) {
                ps.setInt(1, i);
            } else {
                ps.setString(1, (String) param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture de la catégorie impossible", e);
        }
    }

    private Category mapRow(ResultSet rs) throws SQLException {
        return new Category(rs.getInt("id"), rs.getString("label"));
    }
}
