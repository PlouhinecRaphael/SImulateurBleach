package com.bleachsim.modele;

import java.util.List;

/**
 * Une transformation (Resurrección, Fullbring, Vollständig...).
 *
 * @param pourcentageDegats multiplicateur appliqué aux dégâts normaux
 * @param cout reiatsu nécessaire pour la libérer
 * @param pourcentageSoin part des PV max rendue au moment de la libération
 * @param techniques attaques disponibles tant que cette forme est active
 */
public record Forme(String nom, int pourcentageDegats, int cout, int pourcentageSoin, List<Technique> techniques) {

    public Forme {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la forme est obligatoire");
        }
        if (pourcentageDegats < 0 || cout < 0 || pourcentageSoin < 0) {
            throw new IllegalArgumentException("Les valeurs d'une forme ne peuvent pas être négatives");
        }
        techniques = List.copyOf(techniques);
    }
}
