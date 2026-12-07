package sn.isi.biblio.exception;

/** Règle métier ou validation violée : le message est destiné à être affiché à l'utilisateur. */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
