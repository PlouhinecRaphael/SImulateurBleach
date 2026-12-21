package com.bleachsim.modele;

/**
 * Une technique nommée (Getsuga Tenshō, Cero...) : son effet est un pourcentage des dégâts normaux
 * du combattant, et elle consomme du reiatsu.
 */
public record Technique(String nom, int pourcentageDegats, int cout) {

    public Technique {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la technique est obligatoire");
        }
        if (pourcentageDegats < 0 || cout < 0) {
            throw new IllegalArgumentException("Les dégâts et le coût ne peuvent pas être négatifs");
        }
        nom = nom.strip();
    }

    /** Transforme la technique en attaque concrète, à partir des dégâts normaux du combattant. */
    public Attaque versAttaque(int degatsNormaux) {
        return new Attaque(nom, degatsNormaux * pourcentageDegats / 100, cout);
    }
}
