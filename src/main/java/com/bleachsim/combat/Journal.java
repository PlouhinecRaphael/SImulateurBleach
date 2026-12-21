package com.bleachsim.combat;

/**
 * Règle R13 : où écrire les événements du combat. Le combat ne sait pas si on écrit dans la console,
 * un fichier ou une liste de test : il dépend de cette interface, pas d'une implémentation.
 */
@FunctionalInterface
public interface Journal {

    void ecrire(String message);

    /** Un journal qui écrit dans la console, sans les accents qu'elle ne sait pas afficher. */
    static Journal console() {
        return message -> System.out.println(TexteConsole.adapter(message, System.out.charset()));
    }
}
