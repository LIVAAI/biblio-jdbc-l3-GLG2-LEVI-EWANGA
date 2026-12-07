package sn.isi.biblio.ui;

import java.util.Scanner;

/** Lecture clavier et affichage de base. Seule classe qui touche à Scanner. */
public class ConsoleIO {

    private final Scanner scanner;

    public ConsoleIO(Scanner scanner) {
        this.scanner = scanner;
    }

    public void println(String text) {
        System.out.println(text);
    }

    public void printf(String format, Object... args) {
        System.out.printf(format, args);
    }

    public void title(String text) {
        println("\n=== " + text + " ===");
    }

    public void info(String text) {
        println("✔ " + text);
    }

    public void warn(String text) {
        println("⚠ " + text);
    }

    /** Lit une ligne (rognée). Si l'entrée est fermée (Ctrl+D), quitte proprement. */
    public String ask(String prompt) {
        System.out.print(prompt + " : ");
        if (!scanner.hasNextLine()) {
            println("\nAu revoir.");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    public String askRequired(String prompt) {
        while (true) {
            String v = ask(prompt);
            if (!v.isEmpty()) {
                return v;
            }
            warn("Valeur obligatoire.");
        }
    }

    /** Entrée = garder la valeur actuelle. */
    public String askKeep(String prompt, String current) {
        String v = ask(prompt + " [" + (current == null ? "" : current) + "]");
        return v.isEmpty() ? current : v;
    }

    public int askInt(String prompt) {
        while (true) {
            String v = ask(prompt);
            try {
                return Integer.parseInt(v);
            } catch (NumberFormatException e) {
                warn("Veuillez saisir un nombre entier.");
            }
        }
    }

    /** Entier facultatif : null si la saisie est vide. */
    public Integer askOptionalInt(String prompt) {
        while (true) {
            String v = ask(prompt + " (facultatif)");
            if (v.isEmpty()) {
                return null;
            }
            try {
                return Integer.parseInt(v);
            } catch (NumberFormatException e) {
                warn("Veuillez saisir un nombre entier ou laisser vide.");
            }
        }
    }

    public Integer askIntKeep(String prompt, Integer current) {
        while (true) {
            String v = ask(prompt + " [" + (current == null ? "" : current) + "]");
            if (v.isEmpty()) {
                return current;
            }
            try {
                return Integer.parseInt(v);
            } catch (NumberFormatException e) {
                warn("Veuillez saisir un nombre entier.");
            }
        }
    }

    /** Choix de menu entre 0 et max. */
    public int askChoice(int max) {
        while (true) {
            int c = askInt("Votre choix");
            if (c >= 0 && c <= max) {
                return c;
            }
            warn("Choix invalide (0 à " + max + ").");
        }
    }

    public boolean confirm(String question) {
        String v = ask(question + " (o/n)").toLowerCase();
        return v.equals("o") || v.equals("oui") || v.equals("y");
    }
}
