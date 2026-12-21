package com.bleachsim.modele;

import com.bleachsim.exception.CibleInvalideException;
import com.bleachsim.exception.CombatException;
import com.bleachsim.exception.ReiatsuInsuffisantException;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Un combattant générique : il n'existe pas « en vrai », seuls ses types concrets
 * (Shinigami, Hollow...) peuvent être instanciés.
 *
 * <p>La classe fixe l'algorithme d'une attaque ({@link #attaquer}) et laisse chaque type
 * décider uniquement de ce qui varie : le choix de l'attaque ({@link #choisirAttaque}).
 */
public abstract class Combattant {

    private final String nom;
    private final Statistiques stats;
    private int pv;
    private int reiatsu;

    /** Règles R1 et R2 : nom obligatoire (espaces retirés) ; PV et reiatsu au maximum au départ. */
    protected Combattant(String nom, Statistiques stats) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du combattant est obligatoire");
        }
        this.nom = nom.strip();
        this.stats = Objects.requireNonNull(stats, "Les statistiques sont obligatoires");
        this.pv = stats.pvMax();
        this.reiatsu = stats.reiatsuMax();
    }

    // ----- Ce qui VARIE selon le type de combattant (méthode « hook »)

    /** Choisit l'attaque à utiliser contre la cible. Doit renvoyer une attaque dont le coût est payable. */
    protected abstract Attaque choisirAttaque(Combattant cible);

    /** Techniques utilisables en ce moment. Par défaut : aucune. */
    protected List<Technique> getTechniques() {
        return List.of();
    }

    /** Reiatsu à garder de côté, par exemple pour une future libération. Par défaut : rien. */
    protected int getReiatsuReserve() {
        return 0;
    }

    /**
     * Effets automatiques du début de tour (régénération, usure d'un masque...). Par défaut : aucun.
     *
     * @return les PV récupérés
     */
    public int commencerTour() {
        return 0;
    }

    // ----- Ce qui est COMMUN à tous : l'algorithme (Template Method), impossible à redéfinir

    /**
     * Règle R3 : vérifications, choix de l'attaque, paiement du reiatsu, dégâts.
     *
     * @throws CibleInvalideException si la cible est l'attaquant lui-même ou est déjà K.O.
     * @throws ReiatsuInsuffisantException si l'attaque choisie n'est pas payable
     */
    public final ResultatAttaque attaquer(Combattant cible) throws CombatException {
        verifierQueLAttaqueEstPossible(cible);
        Attaque attaque = choisirAttaque(cible);
        depenserReiatsu(attaque.cout());
        int degatsInfliges = cible.subirDegats(attaque.degats());
        return new ResultatAttaque(this, cible, attaque, degatsInfliges, cible.getPv());
    }

    /**
     * Règle R4 : encaisse des dégâts bruts (réduits par la défense, mais jamais en dessous de 1).
     *
     * @return les PV réellement perdus
     */
    public int subirDegats(int degatsBruts) {
        int degatsReels = Math.max(1, degatsBruts - stats.defense());
        int pvPerdus = Math.min(pv, degatsReels);
        pv -= pvPerdus;
        return pvPerdus;
    }

    /** Règle R5 : ajoute du reiatsu, sans dépasser le maximum. */
    public void recupererReiatsu(int quantite) {
        if (quantite < 0) {
            throw new IllegalArgumentException("La quantité de reiatsu ne peut pas être négative : " + quantite);
        }
        reiatsu = Math.min(stats.reiatsuMax(), reiatsu + quantite);
    }

    /** La technique la plus puissante que le combattant peut se permettre, sinon une attaque simple et gratuite. */
    protected final Attaque meilleureAttaque(String nomAttaqueSimple, int degatsNormaux) {
        int budget = reiatsu - getReiatsuReserve();
        return getTechniques().stream()
                .filter(technique -> technique.cout() <= budget)
                .max(Comparator.comparingInt(Technique::pourcentageDegats))
                .map(technique -> technique.versAttaque(degatsNormaux))
                .orElseGet(() -> new Attaque(nomAttaqueSimple, degatsNormaux, 0));
    }

    /** Rend des PV sans dépasser le maximum. @return les PV réellement récupérés */
    protected final int soigner(int quantite) {
        int pvRecuperes = Math.min(stats.pvMax() - pv, quantite);
        pv += pvRecuperes;
        return pvRecuperes;
    }

    /** Réservé aux classes filles (protected) : seul un combattant dépense son propre reiatsu. */
    protected final void depenserReiatsu(int quantite) throws ReiatsuInsuffisantException {
        if (quantite > reiatsu) {
            throw new ReiatsuInsuffisantException(nom, quantite, reiatsu);
        }
        reiatsu -= quantite;
    }

    private void verifierQueLAttaqueEstPossible(Combattant cible) throws CibleInvalideException {
        if (estKO()) {
            throw new IllegalStateException(nom + " est K.O. et ne peut plus attaquer");
        }
        Objects.requireNonNull(cible, "La cible est obligatoire");
        if (this == cible) {   // même objet : un homonyme de l'équipe adverse reste une cible valide
            throw new CibleInvalideException(nom + " ne peut pas s'attaquer lui-même");
        }
        if (cible.estKO()) {
            throw new CibleInvalideException(cible.getNom() + " est déjà K.O.");
        }
    }

    public boolean estKO() {
        return pv == 0;
    }

    public String getNom() {
        return nom;
    }

    public int getPv() {
        return pv;
    }

    public int getPvMax() {
        return stats.pvMax();
    }

    public int getReiatsu() {
        return reiatsu;
    }

    public int getReiatsuMax() {
        return stats.reiatsuMax();
    }

    public int getForce() {
        return stats.force();
    }

    public int getDefense() {
        return stats.defense();
    }

    public int getVitesse() {
        return stats.vitesse();
    }

    /** Règle R2 : deux combattants sont « le même » s'ils ont le même nom et la même classe. */
    @Override
    public final boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (autre == null || getClass() != autre.getClass()) {
            return false;
        }
        return nom.equals(((Combattant) autre).nom);
    }

    @Override
    public final int hashCode() {
        return nom.hashCode();
    }

    @Override
    public String toString() {
        return String.format("%s [%s] PV %d/%d | Reiatsu %d/%d",
                nom, getClass().getSimpleName(), pv, stats.pvMax(), reiatsu, stats.reiatsuMax());
    }
}
