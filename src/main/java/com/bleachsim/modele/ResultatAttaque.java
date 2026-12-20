package com.bleachsim.modele;

import java.util.Objects;

/** Photo d'une attaque réussie (règle R3 ⑤) : qui a frappé qui, avec quoi, pour combien de PV perdus. */
public record ResultatAttaque(Combattant attaquant, Combattant cible, Attaque attaque,
                              int degatsInfliges, int pvRestants) {

    public ResultatAttaque {
        Objects.requireNonNull(attaquant, "L'attaquant est obligatoire");
        Objects.requireNonNull(cible, "La cible est obligatoire");
        Objects.requireNonNull(attaque, "L'attaque est obligatoire");
    }

    public boolean cibleKO() {
        return pvRestants == 0;
    }

    /** Phrase du journal, au format exact de la règle R14 (avec le « - K.O. ! » éventuel). */
    public String decrire() {
        String texte = String.format("%s utilise %s sur %s : -%d PV (reste %d)",
                attaquant.getNom(), attaque.nom(), cible.getNom(), degatsInfliges, pvRestants);
        return cibleKO() ? texte + " - K.O. !" : texte;
    }
}
