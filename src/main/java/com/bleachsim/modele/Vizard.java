package com.bleachsim.modele;

import com.bleachsim.exception.ReiatsuInsuffisantException;
import java.util.ArrayList;
import java.util.List;

/**
 * Un Shinigami hollowfié. Après la dernière forme de son zanpakuto, il peut porter une fois son masque
 * de Hollow : ses attaques sont renforcées et il lance des Ceros, mais le masque se brise vite.
 */
public class Vizard extends Shinigami {

    private static final int COUT_MASQUE = 20;
    private static final int DUREE_MASQUE = 3;
    private static final int POURCENTAGE_MASQUE = 130;

    private boolean masqueUtilise;
    private int toursDeMasque;

    public Vizard(String nom, Statistiques stats, Zanpakuto zanpakuto, ProfilShinigami profil) {
        super(nom, stats, zanpakuto, profil);
    }

    public boolean porteLeMasque() {
        return toursDeMasque > 0;
    }

    @Override
    public int commencerTour() {
        if (porteLeMasque()) {
            toursDeMasque--;
        }
        return super.commencerTour();
    }

    @Override
    protected List<Technique> getTechniques() {
        List<Technique> techniques = new ArrayList<>(super.getTechniques());
        if (porteLeMasque()) {
            techniques.add(Hollow.CERO);
        }
        return techniques;
    }

    @Override
    protected int getReiatsuReserve() {
        return super.getReiatsuReserve() + (masqueUtilise ? 0 : COUT_MASQUE);
    }

    @Override
    protected Attaque choisirAttaque(Combattant cible) {
        Attaque attaque = super.choisirAttaque(cible);
        if (!porteLeMasque()) {
            return attaque;
        }
        return new Attaque(attaque.nom() + " (masque)", attaque.degats() * POURCENTAGE_MASQUE / 100, attaque.cout());
    }

    @Override
    public boolean peutLiberer() {
        return super.peutLiberer() || !masqueUtilise;
    }

    @Override
    public void liberer() throws ReiatsuInsuffisantException {
        if (super.peutLiberer() || masqueUtilise) {
            super.liberer();
            return;
        }
        depenserReiatsu(COUT_MASQUE);
        masqueUtilise = true;
        toursDeMasque = DUREE_MASQUE;
    }

    @Override
    public String getNomForme() {
        return porteLeMasque() ? "son masque de Hollow" : super.getNomForme();
    }
}
