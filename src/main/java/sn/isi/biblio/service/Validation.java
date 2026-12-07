package sn.isi.biblio.service;

import java.util.regex.Pattern;
import sn.isi.biblio.exception.BusinessRuleException;

/** Validation des saisies : lève BusinessRuleException avec un message lisible. */
public final class Validation {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern ISBN = Pattern.compile("^(\\d{9}[\\dXx]|\\d{13})$");

    private Validation() { }

    public static void require(boolean condition, String message) {
        if (!condition) {
            throw new BusinessRuleException(message);
        }
    }

    /** Texte obligatoire : non vide, rogné, longueur maximale. */
    public static String requireText(String value, String field, int maxLength) {
        require(value != null && !value.isBlank(), field + " obligatoire.");
        String v = value.trim();
        require(v.length() <= maxLength, field + " trop long (" + maxLength + " caractères maximum).");
        return v;
    }

    /** Texte facultatif : renvoie null si vide. */
    public static String optionalText(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String v = value.trim();
        require(v.length() <= maxLength, field + " trop long (" + maxLength + " caractères maximum).");
        return v;
    }

    public static String requireEmail(String value) {
        String v = requireText(value, "L'email", 150);
        require(EMAIL.matcher(v).matches(), "Email invalide : " + v);
        return v;
    }

    /** ISBN-10 ou ISBN-13, avec ou sans tirets (format seulement, pas de somme de contrôle). */
    public static String requireIsbn(String value) {
        String v = requireText(value, "L'ISBN", 17);
        require(ISBN.matcher(v.replace("-", "").replace(" ", "")).matches(),
                "ISBN invalide (10 ou 13 chiffres attendus) : " + v);
        // Forme enregistrée : sans espaces, « x » final en majuscule (les tirets sont conservés).
        return v.replace(" ", "").toUpperCase();
    }

    /** Niveau parmi L1, L2, L3, M1, M2 (insensible à la casse). */
    public static String requireLevel(String value) {
        String v = requireText(value, "Le niveau", 2).toUpperCase();
        require(v.matches("L[1-3]|M[1-2]"), "Niveau invalide : " + v + " (L1, L2, L3, M1 ou M2).");
        return v;
    }
}
