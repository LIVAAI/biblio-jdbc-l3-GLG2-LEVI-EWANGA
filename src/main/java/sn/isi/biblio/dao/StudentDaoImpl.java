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
import sn.isi.biblio.model.Student;

public class StudentDaoImpl implements StudentDao {

    private static final String SELECT =
        "SELECT id, student_number, last_name, first_name, email, program, level FROM student ";
    private static final String INSERT =
        "INSERT INTO student (student_number, last_name, first_name, email, program, level) " +
        "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
        "UPDATE student SET student_number = ?, last_name = ?, first_name = ?, email = ?, " +
        "program = ?, level = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM student WHERE id = ?";

    @Override
    public Student save(Student s) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, s);
            ps.executeUpdate();
            s.setId(JdbcUtil.generatedId(ps));
            return s;
        } catch (SQLException e) {
            throw new DaoException("Enregistrement de l'étudiant impossible", e);
        }
    }

    @Override
    public Optional<Student> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return findById(cnx, id);
        } catch (SQLException e) {
            throw new DaoException("Lecture de l'étudiant impossible", e);
        }
    }

    @Override
    public Optional<Student> findById(Connection cnx, int id) {
        return queryOne(cnx, SELECT + "WHERE id = ?", id);
    }

    @Override
    public Optional<Student> findByStudentNumber(String studentNumber) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return queryOne(cnx, SELECT + "WHERE LOWER(student_number) = LOWER(?)", studentNumber);
        } catch (SQLException e) {
            throw new DaoException("Lecture de l'étudiant impossible", e);
        }
    }

    @Override
    public Optional<Student> findByEmail(String email) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return queryOne(cnx, SELECT + "WHERE LOWER(email) = LOWER(?)", email);
        } catch (SQLException e) {
            throw new DaoException("Lecture de l'étudiant impossible", e);
        }
    }

    @Override
    public List<Student> findAll() {
        return queryList(SELECT + "ORDER BY last_name, first_name");
    }

    @Override
    public List<Student> search(String keyword) {
        String p = JdbcUtil.contains(keyword);
        return queryList(SELECT + "WHERE LOWER(student_number) LIKE LOWER(?) " +
                "OR LOWER(last_name) LIKE LOWER(?) OR LOWER(first_name) LIKE LOWER(?) " +
                "ORDER BY last_name, first_name", p, p, p);
    }

    @Override
    public boolean update(Student s) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(UPDATE)) {
            bind(ps, s);
            ps.setInt(7, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Modification de l'étudiant impossible", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Suppression de l'étudiant impossible", e);
        }
    }

    private void bind(PreparedStatement ps, Student s) throws SQLException {
        ps.setString(1, s.getStudentNumber());
        ps.setString(2, s.getLastName());
        ps.setString(3, s.getFirstName());
        ps.setString(4, s.getEmail());
        JdbcUtil.setNullableString(ps, 5, s.getProgram());
        JdbcUtil.setNullableString(ps, 6, s.getLevel());
    }

    private Optional<Student> queryOne(Connection cnx, String sql, Object param) {
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            if (param instanceof Integer n) {
                ps.setInt(1, n);
            } else {
                ps.setString(1, (String) param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture de l'étudiant impossible", e);
        }
    }

    private List<Student> queryList(String sql, String... params) {
        List<Student> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture des étudiants impossible", e);
        }
        return list;
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student(rs.getString("student_number"), rs.getString("last_name"),
                rs.getString("first_name"), rs.getString("email"),
                rs.getString("program"), rs.getString("level"));
        s.setId(rs.getInt("id"));
        return s;
    }
}
