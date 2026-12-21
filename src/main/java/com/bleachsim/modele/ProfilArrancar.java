package com.bleachsim.modele;

import java.util.List;

/**
 * Ce qui distingue un Arrancar d'un autre.
 *
 * @param rang rang d'Espada, ou {@link #SANS_RANG}
 * @param hierro pourcentage des dégâts bruts absorbé par la peau
 * @param regeneration PV rendus au début de chaque tour
 * @param techniques attaques disponibles avant la première libération
 * @param formes libérations successives (Resurrección, puis Segunda Etapa pour Ulquiorra)
 */
public record ProfilArrancar(int rang, int hierro, int regeneration,
                             List<Technique> techniques, List<Forme> formes) {

    public static final int SANS_RANG = -1;      // 0 est un vrai rang d'Espada

    public ProfilArrancar {
        if (rang < SANS_RANG || rang > 10) {
            throw new IllegalArgumentException("Un rang d'Espada est compris entre 0 et 10 : " + rang);
        }
        if (hierro < 0 || hierro > 100 || regeneration < 0) {
            throw new IllegalArgumentException("Hierro ou régénération invalide");
        }
        techniques = List.copyOf(techniques);
        formes = List.copyOf(formes);
    }

    /** Un Arrancar sans rang : Hierro de 30 % et une Resurrección classique. */
    public static ProfilArrancar ordinaire() {
        List<Technique> cero = List.of(Hollow.CERO);
        return new ProfilArrancar(SANS_RANG, 30, 0, cero, List.of(new Forme("Resurrección", 150, 40, 50, cero)));
    }
}
