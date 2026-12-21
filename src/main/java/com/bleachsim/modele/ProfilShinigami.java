package com.bleachsim.modele;

import java.util.List;
import java.util.Objects;

/**
 * Ce qui distingue un Shinigami d'un autre, en dehors de ses statistiques et de son zanpakuto.
 * Le grade et la forme maximale sont séparés : Ichigo et Renji ont un bankai sans être capitaines.
 *
 * @param division numéro de division (1 à 13), ou {@link #SANS_DIVISION}
 */
public record ProfilShinigami(Grade grade, int division, EtatZanpakuto formeInitiale,
                              EtatZanpakuto formeMaximale, List<Technique> kido) {

    public static final int SANS_DIVISION = 0;
    private static final int DERNIERE_DIVISION = 13;

    public ProfilShinigami {
        Objects.requireNonNull(grade, "Le grade est obligatoire");
        Objects.requireNonNull(formeInitiale, "La forme initiale est obligatoire");
        Objects.requireNonNull(formeMaximale, "La forme maximale est obligatoire");
        if (division < SANS_DIVISION || division > DERNIERE_DIVISION) {
            throw new IllegalArgumentException("La division doit être comprise entre 1 et 13 : " + division);
        }
        if (formeInitiale.compareTo(formeMaximale) > 0) {
            throw new IllegalArgumentException("La forme initiale ne peut pas dépasser la forme maximale");
        }
        kido = List.copyOf(kido);
    }

    /** Un membre sans division ni kidō, au zanpakuto scellé. */
    public static ProfilShinigami simple(EtatZanpakuto formeMaximale) {
        return new ProfilShinigami(Grade.MEMBRE, SANS_DIVISION, EtatZanpakuto.SCELLE, formeMaximale, List.of());
    }

    /** Exemple : « Capitaine, division 6 ». */
    public String decrire() {
        return division == SANS_DIVISION ? grade.getLibelle() : grade.getLibelle() + ", division " + division;
    }
}
