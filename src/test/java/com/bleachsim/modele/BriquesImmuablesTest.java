package com.bleachsim.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Zanpakuto, Attaque, Technique et profils. */
class BriquesImmuablesTest {

    @Test
    void leNomDuZanpakutoEstNormalise() {
        assertEquals("Zangetsu", new Zanpakuto("  Zangetsu  ", 10).nom());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void unZanpakutoSansNomEstRefuse(String nom) {
        assertThrows(IllegalArgumentException.class, () -> new Zanpakuto(nom, 10));
    }

    @Test
    void unZanpakutoNullOuDePuissanceNegativeEstRefuse() {
        assertThrows(IllegalArgumentException.class, () -> new Zanpakuto(null, 10));
        assertThrows(IllegalArgumentException.class, () -> new Zanpakuto("Zangetsu", -1));
    }

    @Test
    void uneAttaqueNePeutPasAvoirDeValeursNegatives() {
        assertThrows(IllegalArgumentException.class, () -> new Attaque("Coup", -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Attaque("Coup", 10, -1));
        assertThrows(NullPointerException.class, () -> new Attaque(null, 10, 0));
    }

    @Test
    void uneTechniqueMultiplieLesDegatsNormaux() {
        assertEquals(new Attaque("Getsuga Tenshō", 60, 20),
                new Technique(" Getsuga Tenshō ", 150, 20).versAttaque(40));
        assertThrows(IllegalArgumentException.class, () -> new Technique(" ", 100, 0));
        assertThrows(IllegalArgumentException.class, () -> new Technique("Cero", 100, -1));
    }

    @Test
    void leBankaiPorteSonPropreNom() {
        Zanpakuto zangetsu = new Zanpakuto("Zangetsu", 10, "Tensa Zangetsu", Map.of());
        assertEquals("Zangetsu", zangetsu.nomSelon(EtatZanpakuto.SHIKAI));
        assertEquals("Tensa Zangetsu", zangetsu.nomSelon(EtatZanpakuto.BANKAI));
    }

    @Test
    void lesProfilsIncoherentsSontRefuses() {
        assertThrows(IllegalArgumentException.class, () -> new ProfilShinigami(Grade.MEMBRE, 14,
                EtatZanpakuto.SCELLE, EtatZanpakuto.SHIKAI, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new ProfilShinigami(Grade.MEMBRE, 1,
                EtatZanpakuto.BANKAI, EtatZanpakuto.SHIKAI, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new ProfilArrancar(11, 30, 0, List.of(), List.of()));
    }
}
