package com.bleachsim.modele;

/** Les trois stades d'évolution d'un Menos, du plus faible au plus fort. */
public enum StadeMenos {

    GILLIAN(100),
    ADJUCHAS(130),
    VASTO_LORDE(200);

    private final int pourcentageDegats;

    StadeMenos(int pourcentageDegats) {
        this.pourcentageDegats = pourcentageDegats;
    }

    public int appliquerA(int degats) {
        return degats * pourcentageDegats / 100;
    }
}
