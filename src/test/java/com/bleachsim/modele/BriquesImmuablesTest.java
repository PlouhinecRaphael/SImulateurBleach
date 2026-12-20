package com.bleachsim.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Zanpakuto et Attaque (étape 1). */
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
}
