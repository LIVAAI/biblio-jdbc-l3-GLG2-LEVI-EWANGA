package sn.isi.biblio.ui;

import sn.isi.biblio.service.AuthorService;
import sn.isi.biblio.service.BookService;
import sn.isi.biblio.service.CategoryService;
import sn.isi.biblio.service.LoanService;
import sn.isi.biblio.service.StatsService;
import sn.isi.biblio.service.StudentService;

/** Menu principal : six modules. */
public class MainMenu extends Menu {

    private final CategoryMenu categoryMenu;
    private final AuthorMenu authorMenu;
    private final BookMenu bookMenu;
    private final StudentMenu studentMenu;
    private final LoanMenu loanMenu;
    private final StatsMenu statsMenu;

    public MainMenu(ConsoleIO io) {
        super(io);
        CategoryService categories = new CategoryService();
        AuthorService authors = new AuthorService();
        this.categoryMenu = new CategoryMenu(io, categories);
        this.authorMenu = new AuthorMenu(io, authors);
        this.bookMenu = new BookMenu(io, new BookService(), categories, authors);
        this.studentMenu = new StudentMenu(io, new StudentService());
        this.loanMenu = new LoanMenu(io, new LoanService());
        this.statsMenu = new StatsMenu(io, new StatsService());
    }

    @Override
    public void run() {
        io.println("╔══════════════════════════════╗");
        io.println("║  BiblioJDBCL3 - Bibliothèque ║");
        io.println("╚══════════════════════════════╝");
        while (true) {
            io.title("MENU PRINCIPAL");
            io.println("1. Catégories");
            io.println("2. Auteurs");
            io.println("3. Livres");
            io.println("4. Étudiants");
            io.println("5. Emprunts");
            io.println("6. Statistiques");
            io.println("0. Quitter");
            switch (io.askChoice(6)) {
                case 1 -> categoryMenu.run();
                case 2 -> authorMenu.run();
                case 3 -> bookMenu.run();
                case 4 -> studentMenu.run();
                case 5 -> loanMenu.run();
                case 6 -> statsMenu.run();
                default -> {
                    io.println("Au revoir !");
                    return;
                }
            }
        }
    }
}
