package com.bleachsim.modele;

/** Un Hollow ordinaire (règle R8) : il griffe. Le Cero est réservé aux Menos et aux Arrancars. */
public class Hollow extends Combattant {

    /** Partagé par ceux qui le maîtrisent : Menos, Arrancars et Vizards. */
    static final Technique CERO = new Technique("Cero", 200, 30);

    public Hollow(String nom, Statistiques stats) {
        super(nom, stats);
    }

    @Override
    protected Attaque choisirAttaque(Combattant cible) {
        return meilleureAttaque("Coup de griffes", getForce());
    }
}
