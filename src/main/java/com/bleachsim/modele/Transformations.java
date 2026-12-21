package com.bleachsim.modele;

import com.bleachsim.exception.ReiatsuInsuffisantException;
import java.util.List;

/**
 * Les formes successives d'un combattant et sa progression. Arrancar, Quincy et Fullbringer en
 * possèdent chacun une (composition) : la logique n'est écrite qu'ici.
 */
final class Transformations {

    private final List<Forme> formes;
    private int nbLiberees;

    Transformations(List<Forme> formes) {
        this.formes = List.copyOf(formes);
    }

    boolean peutLiberer() {
        return nbLiberees < formes.size();
    }

    boolean estTransforme() {
        return nbLiberees > 0;
    }

    /** Paie le coût, passe à la forme suivante, puis soigne le combattant si la forme le permet. */
    void liberer(Combattant combattant) throws ReiatsuInsuffisantException {
        if (!peutLiberer()) {
            throw new IllegalStateException(combattant.getNom() + " n'a plus de forme à libérer");
        }
        Forme suivante = formes.get(nbLiberees);
        combattant.depenserReiatsu(suivante.cout());
        nbLiberees++;
        combattant.soigner(combattant.getPvMax() * suivante.pourcentageSoin() / 100);
    }

    int getCoutRestant() {
        return formes.stream().skip(nbLiberees).mapToInt(Forme::cout).sum();
    }

    String getNom() {
        return estTransforme() ? formeActuelle().nom() : "forme de base";
    }

    int appliquerA(int degats) {
        return estTransforme() ? degats * formeActuelle().pourcentageDegats() / 100 : degats;
    }

    /** Techniques de la forme active, ou celles de base tant qu'aucune forme n'est libérée. */
    List<Technique> techniquesOu(List<Technique> techniquesDeBase) {
        return estTransforme() ? formeActuelle().techniques() : techniquesDeBase;
    }

    /** Précise la forme dans le nom de l'attaque : « Cero (Pantera) ». */
    Attaque nommer(Attaque attaque) {
        return estTransforme()
                ? new Attaque(attaque.nom() + " (" + getNom() + ")", attaque.degats(), attaque.cout())
                : attaque;
    }

    private Forme formeActuelle() {
        return formes.get(nbLiberees - 1);
    }
}
