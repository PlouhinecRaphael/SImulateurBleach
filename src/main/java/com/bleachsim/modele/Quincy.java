package com.bleachsim.modele;

import com.bleachsim.exception.ReiatsuInsuffisantException;
import java.util.ArrayList;
import java.util.List;

/**
 * Un Quincy : il tire des flèches spirituelles et absorbe les particules spirituelles autour de lui,
 * donc il récupère son reiatsu plus vite que les autres. Certains libèrent un Vollständig.
 */
public class Quincy extends Combattant implements Liberable {

    private static final Technique FLECHE = new Technique("Flèche spirituelle", 150, 5);
    private static final int REIATSU_ABSORBE = 5;

    private final List<Technique> techniques;
    private final Transformations transformations;

    public Quincy(String nom, Statistiques stats, List<Technique> techniques, List<Forme> formes) {
        super(nom, stats);
        this.techniques = List.copyOf(techniques);
        this.transformations = new Transformations(formes);
    }

    @Override
    public int commencerTour() {
        recupererReiatsu(REIATSU_ABSORBE);
        return super.commencerTour();
    }

    @Override
    protected List<Technique> getTechniques() {
        List<Technique> toutes = new ArrayList<>(transformations.techniquesOu(techniques));
        toutes.add(FLECHE);
        return toutes;
    }

    @Override
    protected int getReiatsuReserve() {
        return transformations.getCoutRestant();
    }

    @Override
    protected Attaque choisirAttaque(Combattant cible) {
        return transformations.nommer(
                meilleureAttaque("Flèche affaiblie", transformations.appliquerA(getForce())));
    }

    @Override
    public boolean peutLiberer() {
        return transformations.peutLiberer();
    }

    @Override
    public void liberer() throws ReiatsuInsuffisantException {
        transformations.liberer(this);
    }

    @Override
    public String getNomForme() {
        return transformations.getNom();
    }
}
