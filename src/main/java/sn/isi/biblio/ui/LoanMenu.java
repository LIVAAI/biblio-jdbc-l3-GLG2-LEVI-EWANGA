package sn.isi.biblio.ui;

import sn.isi.biblio.model.Loan;
import sn.isi.biblio.service.LoanService;

class LoanMenu extends Menu {

    private final LoanService service;

    LoanMenu(ConsoleIO io, LoanService service) {
        super(io);
        this.service = service;
    }

    @Override
    void run() {
        while (true) {
            io.title("EMPRUNTS");
            io.println("1. Enregistrer un emprunt");
            io.println("2. Enregistrer un retour");
            io.println("3. Emprunts en cours");
            io.println("4. Emprunts en retard");
            io.println("0. Retour");
            switch (io.askChoice(4)) {
                case 1 -> safely(this::borrow);
                case 2 -> safely(this::giveBack);
                case 3 -> safely(() -> Display.loans(io, service.findInProgress()));
                case 4 -> safely(() -> Display.loans(io, service.findOverdue()));
                default -> { return; }
            }
        }
    }

    private void borrow() {
        int studentId = io.askInt("ID de l'étudiant");
        int bookId = io.askInt("ID du livre");
        Loan loan = service.borrowBook(studentId, bookId);
        io.info("Emprunt n°" + loan.getId() + " enregistré. Retour prévu le " + loan.getDueDate() + ".");
    }

    private void giveBack() {
        Display.loans(io, service.findInProgress());
        Loan loan = service.returnBook(io.askInt("ID de l'emprunt à clôturer"));
        io.info("Retour enregistré le " + loan.getReturnDate() + ".");
        if (loan.getPenalty() > 0) {
            io.warn("Pénalité à payer : " + loan.getPenalty() + " FCFA ("
                    + loan.getDaysOverdue() + " jour(s) de retard × " + LoanService.PENALTY_PER_DAY + " FCFA).");
        }
    }
}
