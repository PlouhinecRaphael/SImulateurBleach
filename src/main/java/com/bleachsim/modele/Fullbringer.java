package com.bleachsim.modele;

import com.bleachsim.exception.ReiatsuInsuffisantException;
import java.util.List;

/** Un humain au pouvoir de Fullbring : il se bat à mains nues, puis fait évoluer son Fullbring. */
public class Fullbringer extends Combattant implements Liberable {

    private final Transformations transformations;

    public Fullbringer(String nom, Statistiques stats, List<Forme> formes) {
        super(nom, stats);
        this.transformations = new Transformations(formes);
    }

    @Override
    protected List<Technique> getTechniques() {
        return transformations.techniquesOu(List.of());
    }

    @Override
    protected int getReiatsuReserve() {
        return transformations.getCoutRestant();
    }

    @Override
    protected Attaque choisirAttaque(Combattant cible) {
        return transformations.nommer(
                meilleureAttaque("Coup de poing", transformations.appliquerA(getForce())));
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
