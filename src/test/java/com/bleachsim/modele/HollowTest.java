package com.bleachsim.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bleachsim.exception.CombatException;
import java.util.List;
import org.junit.jupiter.api.Test;

class HollowTest {

    private static final Statistiques STATS = new Statistiques(100, 40, 12, 0, 10);
    private static final Statistiques STATS_SAC = new Statistiques(10_000, 0, 1, 0, 1);

    @Test
    void unHollowOrdinaireNeConnaitPasLeCero() throws CombatException {
        Hollow hollow = new Hollow("Hollow", STATS);

        ResultatAttaque resultat = hollow.attaquer(new Hollow("Cible", STATS_SAC));

        assertEquals("Coup de griffes", resultat.attaque().nom());
        assertEquals(40, hollow.getReiatsu());
    }

    @Test
    void unMenosLanceUnCeroTantQuIlADuReiatsuPuisGriffe() throws CombatException {
        Menos gillian = new Menos("Gillian", STATS, StadeMenos.GILLIAN);
        Hollow cible = new Hollow("Cible", STATS_SAC);

        ResultatAttaque premiere = gillian.attaquer(cible);
        assertEquals("Cero", premiere.attaque().nom());
        assertEquals(24, premiere.degatsInfliges());          // force x 2
        assertEquals(10, gillian.getReiatsu());               // 40 - 30

        ResultatAttaque seconde = gillian.attaquer(cible);
        assertEquals("Coup de griffes", seconde.attaque().nom());
        assertEquals(12, seconde.degatsInfliges());           // plus assez de reiatsu : simple griffure
    }

    @Test
    void unVastoLordeFrappePlusFortQuUnGillian() throws CombatException {
        Menos vastoLorde = new Menos("Vasto Lorde", STATS, StadeMenos.VASTO_LORDE);
        assertEquals(48, vastoLorde.attaquer(new Hollow("Cible", STATS_SAC)).degatsInfliges());
    }

    @Test
    void leHierroDUnArrancarReduitLesDegatsDe30Pourcent() {
        Arrancar arrancar = new Arrancar("Grimmjow", new Statistiques(100, 100, 12, 0, 10));
        assertEquals(70, arrancar.subirDegats(100));
    }

    @Test
    void laResurreccionRenforceLesAttaques() throws CombatException {
        Arrancar arrancar = new Arrancar("Ulquiorra", new Statistiques(100, 100, 12, 0, 10));
        Hollow cible = new Hollow("Cible", STATS_SAC);

        assertTrue(arrancar.peutLiberer());
        arrancar.liberer();

        assertFalse(arrancar.peutLiberer());
        assertTrue(arrancar.isResurrectionLiberee());
        assertEquals(60, arrancar.getReiatsu());                       // 100 - 40
        ResultatAttaque resultat = arrancar.attaquer(cible);
        assertEquals(36, resultat.degatsInfliges());                   // Cero 12 x 2 = 24, puis x 1,5
        assertEquals("Cero (Resurrección)", resultat.attaque().nom());
    }

    @Test
    void laResurreccionNeSeLibereQuUneFois() throws CombatException {
        Arrancar arrancar = new Arrancar("Ulquiorra", new Statistiques(100, 100, 12, 0, 10));
        arrancar.liberer();
        assertThrows(IllegalStateException.class, arrancar::liberer);
    }

    @Test
    void laResurreccionSoigneSansDepasserLeMaximum() throws CombatException {
        Arrancar arrancar = new Arrancar("Grimmjow", new Statistiques(100, 100, 12, 0, 10));
        arrancar.subirDegats(100);                                     // 100 -> 30
        arrancar.liberer();
        assertEquals(80, arrancar.getPv());                            // + 50 % des PV max

        Arrancar indemne = new Arrancar("Indemne", new Statistiques(100, 100, 12, 0, 10));
        indemne.liberer();
        assertEquals(100, indemne.getPv());
    }

    @Test
    void unArrancarPeutAvoirDeuxLiberationsEtSeRegenerer() throws CombatException {
        Arrancar ulquiorra = new Arrancar("Ulquiorra", new Statistiques(100, 100, 12, 0, 10),
                new ProfilArrancar(4, 0, 10, List.of(), List.of(
                        new Forme("Murciélago", 150, 40, 0, List.of()),
                        new Forme("Segunda Etapa", 200, 50, 0, List.of()))));
        ulquiorra.subirDegats(50);

        assertEquals(10, ulquiorra.commencerTour());
        assertEquals(60, ulquiorra.getPv());
        ulquiorra.liberer();
        ulquiorra.liberer();
        assertEquals("Segunda Etapa", ulquiorra.getNomForme());
        assertFalse(ulquiorra.peutLiberer());
        assertEquals(24, ulquiorra.attaquer(new Hollow("Cible", STATS_SAC)).degatsInfliges());
    }

    @Test
    void unArrancarEstAussiUnHollowEtUnLiberable() {
        Combattant combattant = new Arrancar("Test", STATS);           // upcasting implicite
        assertTrue(combattant instanceof Hollow);
        assertTrue(combattant instanceof Liberable);
    }
}
