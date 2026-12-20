package com.bleachsim.modele;

/**
 * Caractéristiques de base d'un combattant (règle R1).
 *
 * <p>Regrouper ces cinq valeurs dans un « objet-paramètre » évite les
 * constructeurs à rallonge.
 */
public record Statistiques(int pvMax, int reiatsuMax, int force, int defense, int vitesse) {

    public Statistiques {
        if (pvMax <= 0) {
            throw new IllegalArgumentException("Les PV max doivent être strictement positifs : " + pvMax);
        }
        if (reiatsuMax < 0 || force < 0 || defense < 0 || vitesse < 0) {
            throw new IllegalArgumentException("Les statistiques ne peuvent pas être négatives");
        }
    }
}
