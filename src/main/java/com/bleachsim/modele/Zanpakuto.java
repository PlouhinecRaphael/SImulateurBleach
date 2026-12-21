package com.bleachsim.modele;

import java.util.List;
import java.util.Map;

/**
 * L'arme spirituelle d'un Shinigami (valeur immuable).
 *
 * @param nomBankai nom de la forme bankai (Tensa Zangetsu, Senbonzakura Kageyoshi...)
 * @param techniques attaques disponibles pour chaque forme
 */
public record Zanpakuto(String nom, int puissance, String nomBankai,
                        Map<EtatZanpakuto, List<Technique>> techniques) {

    public Zanpakuto {
        if (nom == null || nom.isBlank() || nomBankai == null || nomBankai.isBlank()) {
            throw new IllegalArgumentException("Le nom du zanpakuto est obligatoire");
        }
        if (puissance < 0) {
            throw new IllegalArgumentException("La puissance ne peut pas être négative : " + puissance);
        }
        nom = nom.strip();
        nomBankai = nomBankai.strip();
        techniques = Map.copyOf(techniques);
    }

    /** Un zanpakuto simple : pas de technique, et le même nom pour toutes ses formes. */
    public Zanpakuto(String nom, int puissance) {
        this(nom, puissance, nom, Map.of());
    }

    public String nomSelon(EtatZanpakuto etat) {
        return etat == EtatZanpakuto.BANKAI ? nomBankai : nom;
    }

    public List<Technique> techniquesSelon(EtatZanpakuto etat) {
        return techniques.getOrDefault(etat, List.of());
    }
}
