package sn.isi.biblio.ui;

import java.util.List;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

/** Mise en forme des listes (tableaux texte). */
final class Display {

    private Display() { }

    static String cut(String s, int max) {
        if (s == null) {
            return "-";
        }
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }

    static void categories(ConsoleIO io, List<Category> list) {
        if (list.isEmpty()) {
            io.println("(aucune catégorie)");
        }
        for (Category c : list) {
            io.printf("%3d  %s%n", c.getId(), c.getLabel());
        }
    }

    static void authors(ConsoleIO io, List<Author> list) {
        if (list.isEmpty()) {
            io.println("(aucun auteur)");
            return;
        }
        io.printf("%-4s %-28s %s%n", "ID", "Auteur", "Nationalité");
        for (Author a : list) {
            io.printf("%-4d %-28s %s%n", a.getId(), cut(a.getFullName(), 28), cut(a.getNationality(), 20));
        }
    }

    static void books(ConsoleIO io, List<Book> list) {
        if (list.isEmpty()) {
            io.println("(aucun livre)");
            return;
        }
        io.printf("%-4s %-19s %-34s %-22s %s%n", "ID", "ISBN", "Titre", "Auteur", "Dispo");
        for (Book b : list) {
            io.printf("%-4d %-19s %-34s %-22s %d/%d%n", b.getId(), b.getIsbn(), cut(b.getTitle(), 34),
                    cut(b.getAuthor().getFullName(), 22), b.getAvailableCopies(), b.getTotalCopies());
        }
    }

    static void bookDetail(ConsoleIO io, Book b) {
        io.println("ID               : " + b.getId());
        io.println("ISBN             : " + b.getIsbn());
        io.println("Titre            : " + b.getTitle());
        io.println("Auteur           : " + b.getAuthor().getFullName()
                + (b.getAuthor().getNationality() == null ? "" : " (" + b.getAuthor().getNationality() + ")"));
        io.println("Catégorie        : " + b.getCategory().getLabel());
        io.println("Année            : " + (b.getPublicationYear() == null ? "-" : b.getPublicationYear()));
        io.println("Éditeur          : " + (b.getPublisher() == null ? "-" : b.getPublisher()));
        io.println("Pages            : " + (b.getPageCount() == null ? "-" : b.getPageCount()));
        io.println("Disponibilité    : " + b.getAvailableCopies() + " / " + b.getTotalCopies() + " exemplaire(s)");
    }

    static void students(ConsoleIO io, List<Student> list) {
        if (list.isEmpty()) {
            io.println("(aucun étudiant)");
            return;
        }
        io.printf("%-4s %-12s %-24s %-30s %-6s%n", "ID", "Matricule", "Nom", "Email", "Niveau");
        for (Student s : list) {
            io.printf("%-4d %-12s %-24s %-30s %-6s%n", s.getId(), s.getStudentNumber(),
                    cut(s.getFullName(), 24), cut(s.getEmail(), 30), s.getLevel());
        }
    }

    /** Emprunts en cours / en retard : avec l'emprunteur et le nombre de jours de retard. */
    static void loans(ConsoleIO io, List<Loan> list) {
        if (list.isEmpty()) {
            io.println("(aucun emprunt)");
            return;
        }
        io.printf("%-4s %-22s %-30s %-11s %-11s %s%n", "ID", "Étudiant", "Livre", "Emprunté", "Retour dû", "Retard");
        for (Loan l : list) {
            long late = l.getDaysOverdue();
            io.printf("%-4d %-22s %-30s %-11s %-11s %s%n", l.getId(), cut(l.getStudent().getFullName(), 22),
                    cut(l.getBook().getTitle(), 30), l.getLoanDate(), l.getDueDate(),
                    late > 0 ? late + " jour(s)" : "-");
        }
    }

    /** Historique d'un étudiant : inclut la date de retour effective et la pénalité. */
    static void history(ConsoleIO io, List<Loan> list) {
        if (list.isEmpty()) {
            io.println("(aucun emprunt)");
            return;
        }
        io.printf("%-4s %-32s %-11s %-11s %-11s %s%n", "ID", "Livre", "Emprunté", "Retour dû", "Rendu le", "Pénalité");
        for (Loan l : list) {
            io.printf("%-4d %-32s %-11s %-11s %-11s %s%n", l.getId(), cut(l.getBook().getTitle(), 32),
                    l.getLoanDate(), l.getDueDate(),
                    l.getReturnDate() == null ? (l.isOverdue() ? "EN RETARD" : "en cours") : l.getReturnDate(),
                    l.getPenalty() > 0 ? l.getPenalty() + " FCFA" : "-");
        }
    }
}
