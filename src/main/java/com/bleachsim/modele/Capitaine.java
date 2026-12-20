package com.bleachsim.modele;

/** Un capitaine (règle R7) : un Shinigami plus expérimenté (+10 % de dégâts) qui peut atteindre le bankai. */
public class Capitaine extends Shinigami {

    private static final int BONUS_DEGATS_POURCENTAGE = 110;

    public Capitaine(String nom, Statistiques stats, Zanpakuto zanpakuto) {
        super(nom, stats, zanpakuto);
    }

    @Override
    protected Attaque choisirAttaque(Combattant cible) {
        Attaque attaqueDeBase = super.choisirAttaque(cible);
        return new Attaque(attaqueDeBase.nom(),
                attaqueDeBase.degats() * BONUS_DEGATS_POURCENTAGE / 100, attaqueDeBase.cout());
    }

    @Override
    protected EtatZanpakuto getEtatMaximal() {
        return EtatZanpakuto.BANKAI;
    }
}
