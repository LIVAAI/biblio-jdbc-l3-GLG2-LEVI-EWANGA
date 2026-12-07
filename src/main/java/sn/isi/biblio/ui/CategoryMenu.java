package sn.isi.biblio.ui;

import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.CategoryCount;
import sn.isi.biblio.service.CategoryService;

class CategoryMenu extends Menu {

    private final CategoryService service;

    CategoryMenu(ConsoleIO io, CategoryService service) {
        super(io);
        this.service = service;
    }

    @Override
    void run() {
        while (true) {
            io.title("CATÉGORIES");
            io.println("1. Ajouter une catégorie");
            io.println("2. Modifier une catégorie");
            io.println("3. Supprimer une catégorie");
            io.println("4. Lister les catégories (avec nombre de livres)");
            io.println("0. Retour");
            switch (io.askChoice(4)) {
                case 1 -> safely(this::add);
                case 2 -> safely(this::edit);
                case 3 -> safely(this::remove);
                case 4 -> safely(this::list);
                default -> { return; }
            }
        }
    }

    private void add() {
        Category c = service.create(io.askRequired("Libellé"));
        io.info("Catégorie ajoutée (id " + c.getId() + ").");
    }

    private void edit() {
        Display.categories(io, service.findAll());
        Category c = service.get(io.askInt("ID de la catégorie à modifier"));
        String label = io.askKeep("Nouveau libellé", c.getLabel());
        service.rename(c.getId(), label);
        io.info("Catégorie modifiée.");
    }

    private void remove() {
        Display.categories(io, service.findAll());
        int id = io.askInt("ID de la catégorie à supprimer");
        if (io.confirm("Confirmer la suppression")) {
            service.delete(id);
            io.info("Catégorie supprimée.");
        }
    }

    private void list() {
        io.printf("%-4s %-32s %s%n", "ID", "Catégorie", "Livres");
        for (CategoryCount cc : service.listWithBookCount()) {
            io.printf("%-4d %-32s %d%n", cc.category().getId(), cc.category().getLabel(), cc.bookCount());
        }
    }
}
