package com.bleachsim.modele;

import java.util.List;
import java.util.Objects;

/** Un Menos : un Hollow qui en a dévoré beaucoup d'autres. Il est le premier à maîtriser le Cero. */
public class Menos extends Hollow {

    private final StadeMenos stade;

    public Menos(String nom, Statistiques stats, StadeMenos stade) {
        super(nom, stats);
        this.stade = Objects.requireNonNull(stade, "Le stade est obligatoire");
    }

    @Override
    protected List<Technique> getTechniques() {
        return List.of(CERO);
    }

    @Override
    protected Attaque choisirAttaque(Combattant cible) {
        Attaque attaque = super.choisirAttaque(cible);
        return new Attaque(attaque.nom(), stade.appliquerA(attaque.degats()), attaque.cout());
    }

    public StadeMenos getStade() {
        return stade;
    }

    @Override
    public String toString() {
        return super.toString() + " | " + stade;
    }
}
