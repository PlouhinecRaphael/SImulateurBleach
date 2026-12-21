package com.bleachsim.modele;

import com.bleachsim.exception.ReiatsuInsuffisantException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Un Shinigami (règle R6) : il manie un zanpakuto (composition) dont il peut libérer les formes. */
public class Shinigami extends Combattant implements Liberable {

    private final Zanpakuto zanpakuto;
    private final ProfilShinigami profil;
    private EtatZanpakuto etat;

    /** Un Shinigami ordinaire : il ne dépasse pas le shikai. */
    public Shinigami(String nom, Statistiques stats, Zanpakuto zanpakuto) {
        this(nom, stats, zanpakuto, EtatZanpakuto.SHIKAI);
    }

    public Shinigami(String nom, Statistiques stats, Zanpakuto zanpakuto, EtatZanpakuto formeMaximale) {
        this(nom, stats, zanpakuto, ProfilShinigami.simple(formeMaximale));
    }

    /** Constructeur de référence. */
    public Shinigami(String nom, Statistiques stats, Zanpakuto zanpakuto, ProfilShinigami profil) {
        super(nom, stats);
        this.zanpakuto = Objects.requireNonNull(zanpakuto, "Le zanpakuto est obligatoire");
        this.profil = Objects.requireNonNull(profil, "Le profil est obligatoire");
        this.etat = profil.formeInitiale();
    }

    /** Les techniques de la forme actuelle, plus le kidō qui ne dépend pas du zanpakuto. */
    @Override
    protected List<Technique> getTechniques() {
        List<Technique> techniques = new ArrayList<>(zanpakuto.techniquesSelon(etat));
        techniques.addAll(profil.kido());
        return techniques;
    }

    @Override
    protected int getReiatsuReserve() {
        int cout = 0;
        for (EtatZanpakuto forme = etat; forme.compareTo(profil.formeMaximale()) < 0; ) {
            forme = forme.suivant();
            cout += forme.getCoutReiatsu();
        }
        return cout;
    }

    @Override
    protected Attaque choisirAttaque(Combattant cible) {
        return meilleureAttaque("Coup de " + decrireZanpakuto(), etat.appliquerA(getForce() + zanpakuto.puissance()));
    }

    @Override
    public boolean peutLiberer() {
        return etat.compareTo(profil.formeMaximale()) < 0;
    }

    @Override
    public void liberer() throws ReiatsuInsuffisantException {
        if (etat == profil.formeMaximale()) {
            throw new IllegalStateException(getNom() + " ne peut pas libérer davantage son zanpakuto");
        }
        EtatZanpakuto suivant = etat.suivant();
        depenserReiatsu(suivant.getCoutReiatsu());   // on paie d'abord...
        etat = suivant;                              // ... puis on change de forme
    }

    /** Exemple : « Tensa Zangetsu (BANKAI) ». */
    @Override
    public String getNomForme() {
        return decrireZanpakuto();
    }

    private String decrireZanpakuto() {
        return zanpakuto.nomSelon(etat) + " (" + etat + ")";
    }

    public Zanpakuto getZanpakuto() {
        return zanpakuto;
    }

    public ProfilShinigami getProfil() {
        return profil;
    }

    public EtatZanpakuto getEtat() {
        return etat;
    }

    @Override
    public String toString() {
        return super.toString() + " | " + profil.decrire() + " | " + getNomForme();
    }
}
