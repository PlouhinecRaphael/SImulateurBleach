package com.bleachsim.modele;

import java.util.Objects;

/**
 * Une attaque choisie par un combattant : un nom, des dégâts bruts et un coût
 * en reiatsu.
 */
public record Attaque(String nom, int degats, int cout) {

    public Attaque {
        Objects.requireNonNull(nom, "Le nom de l'attaque est obligatoire");
        if (degats < 0 || cout < 0) {
            throw new IllegalArgumentException("Les dégâts et le coût ne peuvent pas être négatifs");
        }
    }
}
