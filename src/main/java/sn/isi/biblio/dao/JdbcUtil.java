package sn.isi.biblio.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

/** Petites fonctions JDBC partagées par les DAO (aucune requête SQL ici). */
final class JdbcUtil {

    private JdbcUtil() { }

    /** Motif LIKE « contient » : %mot%. */
    static String contains(String keyword) {
        return "%" + keyword.trim() + "%";
    }

    static void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }

    static void setNullableString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value);
        }
    }

    static Integer getNullableInt(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    /** Récupère l'id généré après un INSERT (Statement.RETURN_GENERATED_KEYS). */
    static int generatedId(PreparedStatement ps) throws SQLException {
        try (ResultSet keys = ps.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getInt(1);
            }
            throw new SQLException("Aucun id généré");
        }
    }
}
