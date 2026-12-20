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

        afficher(soulSociety);
        afficher(huecoMundo);
        System.out.println();

        new Combat(soulSociety, huecoMundo, Journal.console()).lancer();
    }

    private static void afficher(Equipe equipe) {
        System.out.println("* " + equipe.getNom());
        equipe.getMembres().forEach(membre -> System.out.println("   - " + membre));
    }
}
