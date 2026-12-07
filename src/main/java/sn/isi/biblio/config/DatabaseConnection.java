package sn.isi.biblio.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import sn.isi.biblio.exception.DaoException;

/** Point d'accès unique aux connexions JDBC. Les paramètres viennent de db.properties. */
public final class DatabaseConnection {

    private static Properties props;

    private DatabaseConnection() { }

    // Chargé à la première utilisation : une erreur de configuration donne un message lisible.
    private static synchronized Properties props() {
        if (props == null) {
            props = load();
        }
        return props;
    }

    /**
     * Cherche db.properties : 1) dans le classpath (cas normal), 2) sur le disque, à côté du
     * projet. Le message d'erreur indique où la recherche a eu lieu.
     */
    private static Properties load() {
        Properties p = new Properties();
        try (InputStream in = DatabaseConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                p.load(in);
                return p;
            }
        } catch (IOException e) {
            throw new DaoException("Lecture de db.properties impossible", e);
        }

        Path[] candidates = {
            Path.of("src", "main", "resources", "db.properties"),
            Path.of("db.properties")
        };
        for (Path candidate : candidates) {
            if (Files.isRegularFile(candidate)) {
                try (InputStream in = Files.newInputStream(candidate)) {
                    p.load(in);
                    return p;
                } catch (IOException e) {
                    throw new DaoException("Lecture de " + candidate.toAbsolutePath() + " impossible", e);
                }
            }
        }

        throw new DaoException("db.properties introuvable.\n"
                + "  - dans le classpath (out/production, resources non copiées ?)\n"
                + "  - ni dans " + candidates[0].toAbsolutePath() + "\n"
                + "  - ni dans " + candidates[1].toAbsolutePath() + "\n"
                + "  Dossier de travail : " + Path.of("").toAbsolutePath() + "\n"
                + "  Copiez db.properties.example vers src/main/resources/db.properties.");
    }

    public static Connection getConnection() {
        Properties p = props();
        try {
            return DriverManager.getConnection(
                    p.getProperty("db.url"),
                    p.getProperty("db.user"),
                    p.getProperty("db.password"));
        } catch (SQLException e) {
            throw new DaoException("Connexion à la base impossible : " + e.getMessage(), e);
        }
    }
}
