package com.bleachsim.modele;

import java.util.List;

/** Un capitaine (règle R7) : un Shinigami plus expérimenté (+10 % de dégâts) qui maîtrise le bankai. */
public class Capitaine extends Shinigami {

    private static final int BONUS_DEGATS_POURCENTAGE = 110;

    public Capitaine(String nom, Statistiques stats, Zanpakuto zanpakuto) {
        this(nom, stats, zanpakuto, ProfilShinigami.SANS_DIVISION, List.of());
    }

    public Capitaine(String nom, Statistiques stats, Zanpakuto zanpakuto, int division, List<Technique> kido) {
        super(nom, stats, zanpakuto, new ProfilShinigami(Grade.CAPITAINE, division,
                EtatZanpakuto.SCELLE, EtatZanpakuto.BANKAI, kido));
    }

    @Override
    protected Attaque choisirAttaque(Combattant cible) {
        Attaque attaqueDeBase = super.choisirAttaque(cible);
        return new Attaque(attaqueDeBase.nom(),
                attaqueDeBase.degats() * BONUS_DEGATS_POURCENTAGE / 100, attaqueDeBase.cout());
    }
}
