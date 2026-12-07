package sn.isi.biblio.ui;

import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Page;
import sn.isi.biblio.service.AuthorService;
import sn.isi.biblio.service.BookService;
import sn.isi.biblio.service.CategoryService;

class BookMenu extends Menu {

    private final BookService books;
    private final CategoryService categories;
    private final AuthorService authors;

    BookMenu(ConsoleIO io, BookService books, CategoryService categories, AuthorService authors) {
        super(io);
        this.books = books;
        this.categories = categories;
        this.authors = authors;
    }

    @Override
    void run() {
        while (true) {
            io.title("LIVRES");
            io.println("1. Ajouter un livre");
            io.println("2. Modifier un livre");
            io.println("3. Supprimer un livre");
            io.println("4. Rechercher (titre, ISBN, auteur, catégorie)");
            io.println("5. Détail d'un livre");
            io.println("6. Lister tous les livres (10 par page)");
            io.println("0. Retour");
            switch (io.askChoice(6)) {
                case 1 -> safely(this::add);
                case 2 -> safely(this::edit);
                case 3 -> safely(this::remove);
                case 4 -> safely(this::search);
                case 5 -> safely(this::detail);
                case 6 -> safely(this::paginate);
                default -> { return; }
            }
        }
    }

    private void add() {
        String isbn = io.askRequired("ISBN");
        String title = io.askRequired("Titre");
        Integer year = io.askOptionalInt("Année de publication");
        String publisher = io.ask("Éditeur (facultatif)");
        Integer pages = io.askOptionalInt("Nombre de pages");
        Display.categories(io, categories.findAll());
        int categoryId = io.askInt("ID de la catégorie");
        Display.authors(io, authors.findAll());
        int authorId = io.askInt("ID de l'auteur");
        int total = io.askInt("Nombre d'exemplaires");
        Book b = books.create(isbn, title, year, publisher, pages, categoryId, authorId, total);
        io.info("Livre ajouté (id " + b.getId() + ").");
    }

    private void edit() {
        int id = io.askInt("ID du livre à modifier");
        Book b = books.get(id);
        b.setIsbn(io.askKeep("ISBN", b.getIsbn()));
        b.setTitle(io.askKeep("Titre", b.getTitle()));
        b.setPublicationYear(io.askIntKeep("Année", b.getPublicationYear()));
        b.setPublisher(io.askKeep("Éditeur", b.getPublisher()));
        b.setPageCount(io.askIntKeep("Pages", b.getPageCount()));
        b.setTotalCopies(io.askIntKeep("Exemplaires au total", b.getTotalCopies()));
        Display.categories(io, categories.findAll());
        b.getCategory().setId(io.askIntKeep("ID de la catégorie", b.getCategory().getId()));
        Display.authors(io, authors.findAll());
        b.getAuthor().setId(io.askIntKeep("ID de l'auteur", b.getAuthor().getId()));
        books.update(b);
        io.info("Livre modifié.");
    }

    private void remove() {
        int id = io.askInt("ID du livre à supprimer");
        if (io.confirm("Confirmer la suppression")) {
            books.delete(id);
            io.info("Livre supprimé.");
        }
    }

    private void search() {
        io.println("Rechercher par : 1. Titre  2. ISBN  3. Auteur  4. Catégorie");
        int by = io.askChoice(4);
        if (by == 0) {
            return;
        }
        String keyword = io.askRequired("Mot-clé");
        Display.books(io, switch (by) {
            case 1 -> books.searchByTitle(keyword);
            case 2 -> books.searchByIsbn(keyword);
            case 3 -> books.searchByAuthor(keyword);
            default -> books.searchByCategory(keyword);
        });
    }

    private void detail() {
        Display.bookDetail(io, books.get(io.askInt("ID du livre")));
    }

    private void paginate() {
        int page = 1;
        while (true) {
            Page<Book> p = books.listPage(page);
            page = p.page();
            Display.books(io, p.items());
            io.println("-- Page " + p.page() + "/" + p.totalPages() + " (" + p.totalItems() + " livres) --");
            String cmd = io.ask("[s] suivante  [p] précédente  [q] quitter").toLowerCase();
            if (cmd.equals("s") && page < p.totalPages()) {
                page++;
            } else if (cmd.equals("p") && page > 1) {
                page--;
            } else if (cmd.equals("q")) {
                return;
            }
        }
    }
}
