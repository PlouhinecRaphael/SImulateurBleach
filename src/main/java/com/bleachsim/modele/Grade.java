package com.bleachsim.modele;

/** La place d'un Shinigami dans (ou hors) du Gotei 13. */
public enum Grade {

    REMPLACANT("Shinigami remplaçant"),
    EXILE("Exilé"),
    MEMBRE("Membre"),
    LIEUTENANT("Lieutenant"),
    CAPITAINE("Capitaine");

    private final String libelle;

    Grade(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
