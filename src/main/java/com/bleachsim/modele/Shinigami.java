package com.bleachsim.modele;

import com.bleachsim.exception.ReiatsuInsuffisantException;
import java.util.Objects;

/** Un Shinigami (règle R6) : il manie un zanpakuto (composition) dont il peut libérer les formes. */
public class Shinigami extends Combattant implements Liberable {

    private final Zanpakuto zanpakuto;
    private EtatZanpakuto etat = EtatZanpakuto.SCELLE;

    public Shinigami(String nom, Statistiques stats, Zanpakuto zanpakuto) {
        super(nom, stats);
        this.zanpakuto = Objects.requireNonNull(zanpakuto, "Le zanpakuto est obligatoire");
    }

    @Override
    protected Attaque choisirAttaque(Combattant cible) {
        int degatsDeBase = getForce() + zanpakuto.puissance();
        return new Attaque("Coup de " + zanpakuto.nom() + " (" + etat + ")", etat.appliquerA(degatsDeBase), 0);
    }

    /** Forme maximale accessible : les classes filles peuvent la modifier (hook). */
    protected EtatZanpakuto getEtatMaximal() {
        return EtatZanpakuto.SHIKAI;
    }

    @Override
    public boolean peutLiberer() {
        return etat.compareTo(getEtatMaximal()) < 0;
    }

    @Override
    public void liberer() throws ReiatsuInsuffisantException {
        if (!peutLiberer()) {
            throw new IllegalStateException(getNom() + " ne peut pas libérer davantage son zanpakuto");
        }
        EtatZanpakuto suivant = etat.suivant();
        depenserReiatsu(suivant.getCoutReiatsu());   // on paie d'abord...
        etat = suivant;                              // ... puis on change de forme
    }

    public Zanpakuto getZanpakuto() {
        return zanpakuto;
    }

    public EtatZanpakuto getEtat() {
        return etat;
    }

    @Override
    public String toString() {
        return super.toString() + " | " + zanpakuto.nom() + " : " + etat;
    }
}
