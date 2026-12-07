package sn.isi.biblio.ui;

import java.util.List;
import sn.isi.biblio.model.StatRow;
import sn.isi.biblio.service.StatsService;

class StatsMenu extends Menu {

    private final StatsService service;

    StatsMenu(ConsoleIO io, StatsService service) {
        super(io);
        this.service = service;
    }

    @Override
    void run() {
        safely(() -> {
            io.title("STATISTIQUES");
            io.println("\nLes 5 livres les plus empruntés");
            printRanked("Livre", service.topBorrowedBooks(5));

            io.println("\nNombre d'emprunts par catégorie");
            io.printf("%-30s %s%n", "Catégorie", "Emprunts");
            for (StatRow r : service.loansByCategory()) {
                io.printf("%-30s %d%n", r.label(), r.total());
            }

            io.println("\nLes 5 étudiants les plus actifs");
            printRanked("Étudiant", service.topStudents(5));

            io.println("\nTaux d'occupation du fonds");
            io.printf("%.1f %%%n", service.occupancyRate());
        });
    }

    private void printRanked(String header, List<StatRow> rows) {
        io.printf("%-5s %-30s %s%n", "Rang", header, "Emprunts");
        int rank = 1;
        for (StatRow r : rows) {
            io.printf("%-5d %-30s %d%n", rank++, r.label(), r.total());
        }
    }
}
