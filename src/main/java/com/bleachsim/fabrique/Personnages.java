package com.bleachsim.fabrique;

import com.bleachsim.modele.Arrancar;
import com.bleachsim.modele.Capitaine;
import com.bleachsim.modele.EtatZanpakuto;
import com.bleachsim.modele.Hollow;
import com.bleachsim.modele.Shinigami;
import com.bleachsim.modele.Statistiques;
import com.bleachsim.modele.Zanpakuto;

/**
 * Fabrique de personnages prêts à combattre (statistiques inventées pour le jeu, pas canoniques).
 * Classe utilitaire : uniquement des méthodes statiques, aucune instance.
 */
public final class Personnages {

    private Personnages() {
        // classe utilitaire : on ne l'instancie jamais
    }

    /** Pas capitaine, mais il maîtrise le bankai. */
    public static Shinigami ichigo() {
        return new Shinigami("Ichigo Kurosaki", new Statistiques(140, 120, 22, 6, 15),
                new Zanpakuto("Zangetsu", 18), EtatZanpakuto.BANKAI);
    }

    public static Shinigami rukia() {
        return new Shinigami("Rukia Kuchiki", new Statistiques(100, 100, 16, 4, 14),
                new Zanpakuto("Sode no Shirayuki", 14));
    }

    public static Capitaine byakuya() {
        return new Capitaine("Byakuya Kuchiki", new Statistiques(120, 130, 20, 7, 16),
                new Zanpakuto("Senbonzakura", 20));
    }

    public static Arrancar grimmjow() {
        return new Arrancar("Grimmjow Jaegerjaquez", new Statistiques(130, 100, 24, 5, 17));
    }

    public static Arrancar ulquiorra() {
        return new Arrancar("Ulquiorra Cifer", new Statistiques(125, 120, 22, 8, 15));
    }

    /** « Hollow #n » : délègue à hollow(String). */
    public static Hollow hollow(int numero) {
        return hollow("Hollow #" + numero);
    }

    public static Hollow hollow(String nom) {
        return new Hollow(nom, new Statistiques(60, 40, 12, 2, 8));
    }
}
