package com.bleachsim.combat;

import com.bleachsim.exception.CombatException;
import com.bleachsim.modele.Combattant;
import com.bleachsim.modele.Liberable;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

/** Règle R12 : orchestre un combat au tour par tour entre deux équipes. */
public class Combat {

    private static final int NB_TOURS_PAR_DEFAUT = 50;
    private static final int REGENERATION_REIATSU = 5;
    private static final int SEUIL_LIBERATION_POURCENTAGE = 75;

    private final Equipe equipeA;
    private final Equipe equipeB;
    private final Journal journal;

    public Combat(Equipe equipeA, Equipe equipeB, Journal journal) {
        this.equipeA = Objects.requireNonNull(equipeA, "L'équipe A est obligatoire");
        this.equipeB = Objects.requireNonNull(equipeB, "L'équipe B est obligatoire");
        this.journal = Objects.requireNonNull(journal, "Le journal est obligatoire");
        if (equipeA.getMembres().isEmpty() || equipeB.getMembres().isEmpty()) {
            throw new IllegalArgumentException("Chaque équipe doit avoir au moins un combattant");
        }
    }

    /** Lance le combat avec la limite de tours par défaut. */
    public Optional<Equipe> lancer() {
        return lancer(NB_TOURS_PAR_DEFAUT);
    }

    /**
     * Lance le combat.
     *
     * @param nbToursMax nombre maximal de tours (strictement positif)
     * @return l'équipe victorieuse, ou vide si la limite de tours est atteinte
     */
    public Optional<Equipe> lancer(int nbToursMax) {
        if (nbToursMax <= 0) {
            throw new IllegalArgumentException("Le nombre de tours maximum doit être strictement positif : " + nbToursMax);
        }
        journal.ecrire("=== " + equipeA.getNom() + " VS " + equipeB.getNom() + " ===");
        for (int tour = 1; tour <= nbToursMax && !combatTermine(); tour++) {
            journal.ecrire("--- Tour " + tour + " ---");
            jouerTour();
        }
        Optional<Equipe> vainqueur = determinerVainqueur();
        journal.ecrire(vainqueur.map(equipe -> "Victoire de " + equipe.getNom() + " !")
                .orElse("Match nul : limite de tours atteinte"));
        return vainqueur;
    }

    /** Comme dans le manga, on cache son jeu : un combattant libère une forme par tour une fois blessé. */
    private void libererSiBlesse(Combattant combattant) {
        boolean estBlesse = combattant.getPv() * 100 <= combattant.getPvMax() * SEUIL_LIBERATION_POURCENTAGE;
        int pvAvant = combattant.getPv();
        if (estBlesse && combattant instanceof Liberable liberable && liberable.essayerLiberer()) {
            journal.ecrire(combattant.getNom() + " libère " + liberable.getNomForme() + " !");
            annoncerSoin(combattant, combattant.getPv() - pvAvant);
        }
    }

    private void annoncerSoin(Combattant combattant, int pvRecuperes) {
        if (pvRecuperes > 0) {
            journal.ecrire(String.format("%s récupère %d PV (reste %d)",
                    combattant.getNom(), pvRecuperes, combattant.getPv()));
        }
    }

    private void jouerTour() {
        for (Combattant combattant : ordreDeJeu()) {
            if (combattant.estKO() || combatTermine()) {
                continue;
            }
            combattant.recupererReiatsu(REGENERATION_REIATSU);
            annoncerSoin(combattant, combattant.commencerTour());
            libererSiBlesse(combattant);
            equipeAdverse(combattant).premierSurvivant()
                    .ifPresent(cible -> attaquer(combattant, cible));
        }
    }

    private void attaquer(Combattant attaquant, Combattant cible) {
        try {
            journal.ecrire(attaquant.attaquer(cible).decrire());
        } catch (CombatException e) {
            journal.ecrire("Action impossible : " + e.getMessage());
        }
    }

    /** Les plus rapides jouent en premier ; à vitesse égale, ordre alphabétique. */
    private List<Combattant> ordreDeJeu() {
        return tousLesCombattants().stream()
                .sorted(Comparator.comparingInt(Combattant::getVitesse).reversed()
                        .thenComparing(Combattant::getNom))
                .toList();
    }

    private List<Combattant> tousLesCombattants() {
        return Stream.concat(equipeA.getMembres().stream(), equipeB.getMembres().stream()).toList();
    }

    /** Compare les objets (==) et non les noms : chaque équipe peut avoir son propre « Hollow #1 ». */
    private Equipe equipeAdverse(Combattant combattant) {
        boolean estDansEquipeA = equipeA.getMembres().stream().anyMatch(membre -> membre == combattant);
        return estDansEquipeA ? equipeB : equipeA;
    }

    private boolean combatTermine() {
        return equipeA.estVaincue() || equipeB.estVaincue();
    }

    private Optional<Equipe> determinerVainqueur() {
        if (equipeB.estVaincue() && !equipeA.estVaincue()) {
            return Optional.of(equipeA);
        }
        if (equipeA.estVaincue() && !equipeB.estVaincue()) {
            return Optional.of(equipeB);
        }
        return Optional.empty();
    }
}
