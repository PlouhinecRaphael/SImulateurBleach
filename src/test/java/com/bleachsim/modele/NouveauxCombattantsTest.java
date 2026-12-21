package com.bleachsim.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bleachsim.exception.CombatException;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Quincy, Fullbringer et Vizard. */
class NouveauxCombattantsTest {

    private static final Statistiques STATS = new Statistiques(100, 100, 20, 0, 10);

    private final Hollow cible = new Hollow("Cible", new Statistiques(10_000, 0, 1, 0, 1));

    @Test
    void unQuincyTireDesFlechesPuisDesFlechesAffaiblies() throws CombatException {
        Quincy quincy = new Quincy("Uryū", new Statistiques(100, 5, 20, 0, 10), List.of(), List.of());

        ResultatAttaque premiere = quincy.attaquer(cible);
        assertEquals("Flèche spirituelle", premiere.attaque().nom());
        assertEquals(30, premiere.degatsInfliges());                   // 20 x 150 %

        assertEquals("Flèche affaiblie", quincy.attaquer(cible).attaque().nom());
        quincy.commencerTour();                                        // il absorbe du reiatsu
        assertEquals(5, quincy.getReiatsu());
        assertFalse(quincy.peutLiberer());                             // pas de Vollständig
    }

    @Test
    void unFullbringerFaitEvoluerSonFullbring() throws CombatException {
        Fullbringer chad = new Fullbringer("Chad", STATS, List.of(
                new Forme("Brazo Derecha", 150, 20, 0, List.of(new Technique("El Directo", 200, 30)))));

        assertEquals("Coup de poing", chad.attaquer(cible).attaque().nom());
        chad.liberer();
        ResultatAttaque resultat = chad.attaquer(cible);

        assertEquals("El Directo (Brazo Derecha)", resultat.attaque().nom());
        assertEquals(60, resultat.degatsInfliges());                   // 20 x 150 % x 200 %
        assertThrows(IllegalStateException.class, chad::liberer);
    }

    @Test
    void leMasqueDUnVizardVientApresLeZanpakutoEtDureTroisTours() throws CombatException {
        Vizard vizard = new Vizard("Shinji", STATS, new Zanpakuto("Sakanade", 0),
                ProfilShinigami.simple(EtatZanpakuto.SHIKAI));

        vizard.liberer();
        assertFalse(vizard.porteLeMasque());
        vizard.liberer();
        assertTrue(vizard.porteLeMasque());
        assertEquals(60, vizard.getReiatsu());                         // 100 - 20 - 20

        ResultatAttaque cero = vizard.attaquer(cible);
        assertEquals("Cero (masque)", cero.attaque().nom());
        assertEquals(78, cero.degatsInfliges());                       // 20 x 150 % x 200 % x 130 %

        vizard.commencerTour();
        vizard.commencerTour();
        assertTrue(vizard.porteLeMasque());
        vizard.commencerTour();
        assertFalse(vizard.porteLeMasque());
        assertFalse(vizard.peutLiberer());                             // une seule fois par combat
        assertThrows(IllegalStateException.class, vizard::liberer);
        assertEquals("Coup de Sakanade (SHIKAI)", vizard.attaquer(cible).attaque().nom());
    }
}
