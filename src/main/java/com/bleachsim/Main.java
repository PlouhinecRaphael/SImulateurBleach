package com.bleachsim;

import com.bleachsim.combat.Combat;
import com.bleachsim.combat.Equipe;
import com.bleachsim.combat.Journal;
import com.bleachsim.fabrique.Personnages;

/** Point d'entrée : prépare deux équipes et lance le combat. Aucune règle ici. */
public class Main {

    public static void main(String[] args) {
        Equipe soulSociety = new Equipe("Soul Society",
                Personnages.ichigo(), Personnages.rukia(), Personnages.byakuya());
        Equipe huecoMundo = new Equipe("Hueco Mundo",
                Personnages.grimmjow(), Personnages.ulquiorra(), Personnages.hollow(1), Personnages.hollow(2));

        Journal journal = Journal.console();
        afficher(soulSociety, journal);
        afficher(huecoMundo, journal);
        journal.ecrire("");

        new Combat(soulSociety, huecoMundo, journal).lancer();
    }

    private static void afficher(Equipe equipe, Journal journal) {
        journal.ecrire("* " + equipe.getNom());
        equipe.getMembres().forEach(membre -> journal.ecrire("   - " + membre));
    }
}
