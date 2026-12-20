package com.bleachsim.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;

/** Étape 2 : la hiérarchie d'exceptions. */
class ExceptionsTest {

    @Test
    void reiatsuInsuffisantConserveLesValeursEnCause() {
        ReiatsuInsuffisantException e = new ReiatsuInsuffisantException("Ichigo", 50, 20);

        assertEquals(50, e.getRequis());
        assertEquals(20, e.getDisponible());
        assertEquals("Ichigo n'a pas assez de reiatsu : 50 requis, 20 disponible", e.getMessage());
    }

    @Test
    void lesExceptionsMetierHeritentDeCombatException() {
        assertInstanceOf(CombatException.class, new ReiatsuInsuffisantException("X", 1, 0));
        assertInstanceOf(CombatException.class, new CibleInvalideException("cible invalide"));
        assertEquals("cible invalide", new CibleInvalideException("cible invalide").getMessage());
    }
}
