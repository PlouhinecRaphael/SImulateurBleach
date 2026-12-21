package com.bleachsim.modele;

/**
 * Les formes successives d'un zanpakuto, avec leur bonus de dégâts et leur coût
 * de libération.
 */
public enum EtatZanpakuto {

    SCELLE(100, 0),
    SHIKAI(150, 20),
    BANKAI(300, 50);

    private final int pourcentageDegats;
    private final int coutReiatsu;

    EtatZanpakuto(int pourcentageDegats, int coutReiatsu) {
        this.pourcentageDegats = pourcentageDegats;
        this.coutReiatsu = coutReiatsu;
    }

    public int getCoutReiatsu() {
        return coutReiatsu;
    }

    /** Applique le multiplicateur de cette forme à des dégâts de base. */
    public int appliquerA(int degats) {
        return degats * pourcentageDegats / 100;
    }

    /** Forme suivante, ou la même forme si on est déjà au bout de l'évolution. */
    public EtatZanpakuto suivant() {
        EtatZanpakuto[] etats = values();
        return etats[Math.min(ordinal() + 1, etats.length - 1)];
    }
}
