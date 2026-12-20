package com.bleachsim.modele;

import com.bleachsim.exception.ReiatsuInsuffisantException;

/** Un Arrancar (règle R9) : un Hollow évolué, protégé par le Hierro, capable de libérer sa resurreccion. */
public class Arrancar extends Hollow implements Liberable {

    private static final int COUT_RESURRECCION = 40;
    private static final int HIERRO_POURCENTAGE_SUBI = 70;

    private boolean resurrectionLiberee;

    public Arrancar(String nom, Statistiques stats) {
        super(nom, stats);
    }

    /** Le Hierro absorbe 30 % des dégâts bruts avant le calcul habituel (règle R4). */
    @Override
    public int subirDegats(int degatsBruts) {
        return super.subirDegats(degatsBruts * HIERRO_POURCENTAGE_SUBI / 100);
    }

    @Override
    protected Attaque choisirAttaque(Combattant cible) {
        Attaque attaqueDeBase = super.choisirAttaque(cible);
        if (!resurrectionLiberee) {
            return attaqueDeBase;
        }
        return new Attaque(attaqueDeBase.nom() + " (Resurreccion)",
                attaqueDeBase.degats() * 3 / 2, attaqueDeBase.cout());
    }

    @Override
    public boolean peutLiberer() {
        return !resurrectionLiberee;
    }

    @Override
    public void liberer() throws ReiatsuInsuffisantException {
        if (!peutLiberer()) {
            throw new IllegalStateException(getNom() + " a déjà libéré sa resurreccion");
        }
        depenserReiatsu(COUT_RESURRECCION);
        resurrectionLiberee = true;
    }

    public boolean isResurrectionLiberee() {
        return resurrectionLiberee;
    }

    @Override
    public String toString() {
        return resurrectionLiberee ? super.toString() + " | Resurreccion" : super.toString();
    }
}
