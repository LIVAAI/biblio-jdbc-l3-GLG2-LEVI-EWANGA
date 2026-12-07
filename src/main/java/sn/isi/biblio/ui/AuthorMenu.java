package sn.isi.biblio.ui;

import sn.isi.biblio.model.Author;
import sn.isi.biblio.service.AuthorService;

class AuthorMenu extends Menu {

    private final AuthorService service;

    AuthorMenu(ConsoleIO io, AuthorService service) {
        super(io);
        this.service = service;
    }

    @Override
    void run() {
        while (true) {
            io.title("AUTEURS");
            io.println("1. Ajouter un auteur");
            io.println("2. Modifier un auteur");
            io.println("3. Supprimer un auteur");
            io.println("4. Lister les auteurs");
            io.println("5. Rechercher un auteur par nom");
            io.println("6. Livres d'un auteur");
            io.println("0. Retour");
            switch (io.askChoice(6)) {
                case 1 -> safely(this::add);
                case 2 -> safely(this::edit);
                case 3 -> safely(this::remove);
                case 4 -> safely(() -> Display.authors(io, service.findAll()));
                case 5 -> safely(() -> Display.authors(io, service.searchByName(io.askRequired("Nom (ou partie du nom)"))));
                case 6 -> safely(this::booksOfAuthor);
                default -> { return; }
            }
        }
    }

    private void add() {
        Author a = service.create(io.askRequired("Nom"), io.ask("Prénom (facultatif)"),
                io.ask("Nationalité (facultatif)"));
        io.info("Auteur ajouté (id " + a.getId() + ").");
    }

    private void edit() {
        Display.authors(io, service.findAll());
        Author a = service.get(io.askInt("ID de l'auteur à modifier"));
        service.update(a.getId(),
                io.askKeep("Nom", a.getLastName()),
                io.askKeep("Prénom", a.getFirstName()),
                io.askKeep("Nationalité", a.getNationality()));
        io.info("Auteur modifié.");
    }

    private void remove() {
        Display.authors(io, service.findAll());
        int id = io.askInt("ID de l'auteur à supprimer");
        if (io.confirm("Confirmer la suppression")) {
            service.delete(id);
            io.info("Auteur supprimé.");
        }
    }

    private void booksOfAuthor() {
        Display.authors(io, service.findAll());
        int id = io.askInt("ID de l'auteur");
        Display.books(io, service.booksOf(id));
    }
}
