package sn.isi.biblio.ui;

import sn.isi.biblio.model.Student;
import sn.isi.biblio.service.StudentService;

class StudentMenu extends Menu {

    private final StudentService service;

    StudentMenu(ConsoleIO io, StudentService service) {
        super(io);
        this.service = service;
    }

    @Override
    void run() {
        while (true) {
            io.title("ÉTUDIANTS");
            io.println("1. Ajouter un étudiant");
            io.println("2. Modifier un étudiant");
            io.println("3. Supprimer un étudiant");
            io.println("4. Rechercher (matricule ou nom)");
            io.println("5. Historique des emprunts d'un étudiant");
            io.println("6. Lister les étudiants");
            io.println("0. Retour");
            switch (io.askChoice(6)) {
                case 1 -> safely(this::add);
                case 2 -> safely(this::edit);
                case 3 -> safely(this::remove);
                case 4 -> safely(() -> Display.students(io, service.search(io.askRequired("Matricule ou nom"))));
                case 5 -> safely(this::history);
                case 6 -> safely(() -> Display.students(io, service.findAll()));
                default -> { return; }
            }
        }
    }

    private void add() {
        Student s = service.create(io.askRequired("Matricule"), io.askRequired("Nom"),
                io.askRequired("Prénom"), io.askRequired("Email"),
                io.ask("Filière (facultatif)"), io.askRequired("Niveau (L1, L2, L3, M1, M2)"));
        io.info("Étudiant ajouté (id " + s.getId() + ").");
    }

    private void edit() {
        Student s = service.get(io.askInt("ID de l'étudiant à modifier"));
        service.update(s.getId(),
                io.askKeep("Matricule", s.getStudentNumber()),
                io.askKeep("Nom", s.getLastName()),
                io.askKeep("Prénom", s.getFirstName()),
                io.askKeep("Email", s.getEmail()),
                io.askKeep("Filière", s.getProgram()),
                io.askKeep("Niveau", s.getLevel()));
        io.info("Étudiant modifié.");
    }

    private void remove() {
        int id = io.askInt("ID de l'étudiant à supprimer");
        if (io.confirm("Confirmer la suppression")) {
            service.delete(id);
            io.info("Étudiant supprimé.");
        }
    }

    private void history() {
        Student s = service.get(io.askInt("ID de l'étudiant"));
        io.println("Historique de " + s.getFullName() + " (" + s.getStudentNumber() + ")");
        Display.history(io, service.history(s.getId()));
    }
}
