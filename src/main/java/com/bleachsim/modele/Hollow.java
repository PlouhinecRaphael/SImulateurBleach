package com.bleachsim.modele;

/** Un Hollow (règle R8) : il griffe, et lance un Cero dès qu'il a assez de reiatsu. */
public class Hollow extends Combattant {

    private static final int COUT_CERO = 30;

    public Hollow(String nom, Statistiques stats) {
        super(nom, stats);
    }

    @Override
    protected Attaque choisirAttaque(Combattant cible) {
        if (getReiatsu() >= COUT_CERO) {
            return new Attaque("Cero", getForce() * 2, COUT_CERO);
        }
        return new Attaque("Coup de griffes", getForce(), 0);
    }
}
