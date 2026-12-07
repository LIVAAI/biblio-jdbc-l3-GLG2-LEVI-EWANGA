package sn.isi.biblio;

import java.util.List;
import java.util.Scanner;
import sn.isi.biblio.dao.StatsDao;
import sn.isi.biblio.dao.StatsDaoImpl;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.StatRow;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("6. Statistiques");
        System.out.print("Tapez 6 pour voir les statistiques: ");
        if (sc.nextLine().trim().equals("6")) {
            try {
                showStatistics(new StatsDaoImpl());
            } catch (DaoException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    private static void showStatistics(StatsDao stats) {
        System.out.println("\nStatistique 1: Les 5 livres les plus empruntés");
        printRanked("Livre", stats.topBorrowedBooks(5));

        System.out.println("\n\nStatistique 2: Nombre d'emprunts par catégorie");
        System.out.printf("%-30s %s%n", "Catégorie", "Emprunts");
        for (StatRow r : stats.loansByCategory()) {
            System.out.printf("%-30s %d%n", r.label(), r.total());
        }

        System.out.println("\n\nStatistique 3: Les 5 étudiants les plus actifs");
        printRanked("Étudiant", stats.topStudents(5));

        System.out.println("\n\nStatistique 4: Taux d'occupation du fonds");
        System.out.printf("%.1f %%%n", stats.occupancyRate());
    }

    private static void printRanked(String header, List<StatRow> rows) {
        System.out.printf("%-5s %-30s %s%n", "Rang", header, "Emprunts");
        int rank = 1;
        for (StatRow r : rows) {
            System.out.printf("%-5d %-30s %d%n", rank++, r.label(), r.total());
        }
    }
}
