package com.bleachsim.modele;

import com.bleachsim.exception.ReiatsuInsuffisantException;
import java.util.List;
import java.util.Objects;

/** Un Arrancar (règle R9) : un Hollow évolué, protégé par le Hierro, capable de libérer sa Resurrección. */
public class Arrancar extends Hollow implements Liberable {

    private final ProfilArrancar profil;
    private final Transformations transformations;

    public Arrancar(String nom, Statistiques stats) {
        this(nom, stats, ProfilArrancar.ordinaire());
    }

    public Arrancar(String nom, Statistiques stats, ProfilArrancar profil) {
        super(nom, stats);
        this.profil = Objects.requireNonNull(profil, "Le profil est obligatoire");
        this.transformations = new Transformations(profil.formes());
    }

    /** Le Hierro absorbe une partie des dégâts bruts avant le calcul habituel (règle R4). */
    @Override
    public int subirDegats(int degatsBruts) {
        return super.subirDegats(degatsBruts * (100 - profil.hierro()) / 100);
    }

    @Override
    public int commencerTour() {
        return super.commencerTour() + soigner(profil.regeneration());
    }

    @Override
    protected List<Technique> getTechniques() {
        return transformations.techniquesOu(profil.techniques());
    }

    @Override
    protected int getReiatsuReserve() {
        return transformations.getCoutRestant();
    }

    @Override
    protected Attaque choisirAttaque(Combattant cible) {
        String nomSimple = isResurrectionLiberee() ? "Coup de griffes" : "Coup de zanpakuto";
        return transformations.nommer(meilleureAttaque(nomSimple, transformations.appliquerA(getForce())));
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

    public boolean isResurrectionLiberee() {
        return transformations.estTransforme();
    }

    public ProfilArrancar getProfil() {
        return profil;
    }

    @Override
    public String toString() {
        String rang = profil.rang() == ProfilArrancar.SANS_RANG ? "" : " | Espada n° " + profil.rang();
        return super.toString() + rang + " | " + getNomForme();
    }
}
