package com.bleachsim.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bleachsim.exception.CombatException;
import org.junit.jupiter.api.Test;

class HollowTest {

    private static final Statistiques STATS = new Statistiques(100, 40, 12, 0, 10);
    private static final Statistiques STATS_SAC = new Statistiques(10_000, 0, 1, 0, 1);

    @Test
    void lanceUnCeroTantQuIlADuReiatsuPuisGriffe() throws CombatException {
        Hollow hollow = new Hollow("Hollow", STATS);
        Hollow cible = new Hollow("Cible", STATS_SAC);

        ResultatAttaque premiere = hollow.attaquer(cible);
        assertEquals("Cero", premiere.attaque().nom());
        assertEquals(24, premiere.degatsInfliges());          // force x 2
        assertEquals(10, hollow.getReiatsu());                // 40 - 30

        ResultatAttaque seconde = hollow.attaquer(cible);
        assertEquals("Coup de griffes", seconde.attaque().nom());
        assertEquals(12, seconde.degatsInfliges());           // plus assez de reiatsu : simple griffure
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
        assertEquals("Cero (Resurreccion)", resultat.attaque().nom());
    }

    @Test
    void laResurreccionNeSeLibereQuUneFois() throws CombatException {
        Arrancar arrancar = new Arrancar("Ulquiorra", new Statistiques(100, 100, 12, 0, 10));
        arrancar.liberer();
        assertThrows(IllegalStateException.class, arrancar::liberer);
    }

    @Test
    void unArrancarEstAussiUnHollowEtUnLiberable() {
        Combattant combattant = new Arrancar("Test", STATS);           // upcasting implicite
        assertTrue(combattant instanceof Hollow);
        assertTrue(combattant instanceof Liberable);
    }
}
