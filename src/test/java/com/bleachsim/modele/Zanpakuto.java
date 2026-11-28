package com.bleachsim.modele;

/**
 * L'arme spirituelle d'un Shinigami : un nom et une puissance (valeur
 * immuable).
 */
public record Zanpakuto(String nom, int puissance) {

    public Zanpakuto {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du zanpakuto est obligatoire");
        }
        if (puissance < 0) {
            throw new IllegalArgumentException("La puissance ne peut pas être négative : " + puissance);
        }
        nom = nom.strip();
    }
}
