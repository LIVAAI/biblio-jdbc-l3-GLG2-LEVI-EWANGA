package sn.isi.biblio.exception;

import java.sql.SQLException;

/** Erreur d'accès aux données (non vérifiée) : enveloppe les SQLException. */
public class DaoException extends RuntimeException {

    public DaoException(String message) {
        super(message);
    }

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }

    /** Vrai si la cause est une violation de contrainte (SQLState 23xxx : UNIQUE, FK, CHECK...). */
    public boolean isConstraintViolation() {
        Throwable t = getCause();
        while (t != null) {
            if (t instanceof SQLException sql && sql.getSQLState() != null
                    && sql.getSQLState().startsWith("23")) {
                return true;
            }
            t = t.getCause();
        }
        return false;
    }
}
