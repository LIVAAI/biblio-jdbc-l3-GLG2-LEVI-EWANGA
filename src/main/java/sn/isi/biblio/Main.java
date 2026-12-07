package sn.isi.biblio;

import java.sql.Connection;
import java.util.Scanner;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.ui.ConsoleIO;
import sn.isi.biblio.ui.MainMenu;

public class Main {

    public static void main(String[] args) {
        // Vérifie la connexion dès le démarrage : message clair si la base n'est pas joignable.
        try (Connection ignored = DatabaseConnection.getConnection()) {
            // connexion valide
        } catch (DaoException e) {
            System.err.println("Erreur : " + e.getMessage());
            System.err.println("Vérifiez que la base est démarrée et que db.properties est correct.");
            return;
        } catch (java.sql.SQLException e) {
            System.err.println("Erreur : " + e.getMessage());
            return;
        }
        new MainMenu(new ConsoleIO(new Scanner(System.in))).run();
    }
}
