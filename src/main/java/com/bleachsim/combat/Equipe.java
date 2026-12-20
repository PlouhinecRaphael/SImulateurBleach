package com.bleachsim.combat;

import com.bleachsim.modele.Combattant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Règle R11 : un groupe de combattants qui jouent ensemble. Classe finale : on ne l'étend pas. */
public final class Equipe {

    private final String nom;
    private final List<Combattant> membres = new ArrayList<>();

    /** Commodité : {@code new Equipe("A", ichigo, rukia)}. Délègue au constructeur de référence. */
    public Equipe(String nom, Combattant... combattants) {
        this(nom, List.of(combattants));
    }

    /** Constructeur de référence ; {@code ? extends Combattant} accepte une List&lt;Hollow&gt; comme une List&lt;Shinigami&gt;. */
    public Equipe(String nom, List<? extends Combattant> combattants) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'équipe est obligatoire");
        }
        this.nom = nom.strip();
        for (Combattant combattant : combattants) {
            ajouter(combattant);
        }
    }

    /** @throws IllegalArgumentException si le combattant (ou un « même » combattant) est déjà membre */
    public void ajouter(Combattant combattant) {
        Objects.requireNonNull(combattant, "Le combattant est obligatoire");
        if (membres.contains(combattant)) {
            throw new IllegalArgumentException(combattant.getNom() + " fait déjà partie de l'équipe " + nom);
        }
        membres.add(combattant);
    }

    public boolean contient(Combattant combattant) {
        return membres.contains(combattant);
    }

    public String getNom() {
        return nom;
    }

    /** Copie non modifiable : impossible d'ajouter des membres en contournant {@link #ajouter}. */
    public List<Combattant> getMembres() {
        return List.copyOf(membres);
    }

    public List<Combattant> getSurvivants() {
        return membres.stream().filter(membre -> !membre.estKO()).toList();
    }

    public boolean estVaincue() {
        return getSurvivants().isEmpty();
    }

    public Optional<Combattant> premierSurvivant() {
        return getSurvivants().stream().findFirst();
    }
}
