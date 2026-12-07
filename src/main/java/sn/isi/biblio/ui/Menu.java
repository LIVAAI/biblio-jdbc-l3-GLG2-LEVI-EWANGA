package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;

/** Base des menus : affichage lisible des erreurs, jamais de pile d'appels. */
abstract class Menu {

    protected final ConsoleIO io;

    protected Menu(ConsoleIO io) {
        this.io = io;
    }

    abstract void run();

    protected void safely(Runnable action) {
        try {
            action.run();
        } catch (BusinessRuleException e) {
            io.warn(e.getMessage());
        } catch (DaoException e) {
            io.warn("Erreur technique : " + e.getMessage());
        }
    }
}
