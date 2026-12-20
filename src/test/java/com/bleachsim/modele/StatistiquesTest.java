package com.bleachsim.modele;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class StatistiquesTest {

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -50})
    void refuseDesPvMaxNonPositifs(int pvMax) {
        assertThrows(IllegalArgumentException.class, () -> new Statistiques(pvMax, 10, 10, 10, 10));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -10})
    void refuseDesStatistiquesNegatives(int valeur) {
        assertThrows(IllegalArgumentException.class, () -> new Statistiques(100, valeur, 10, 10, 10));
        assertThrows(IllegalArgumentException.class, () -> new Statistiques(100, 10, valeur, 10, 10));
        assertThrows(IllegalArgumentException.class, () -> new Statistiques(100, 10, 10, valeur, 10));
        assertThrows(IllegalArgumentException.class, () -> new Statistiques(100, 10, 10, 10, valeur));
    }
}
