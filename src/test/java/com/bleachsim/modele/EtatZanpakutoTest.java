package com.bleachsim.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EtatZanpakutoTest {

    @Test
    void lesFormesSEnchainentJusquAuBankai() {
        assertEquals(EtatZanpakuto.SHIKAI, EtatZanpakuto.SCELLE.suivant());
        assertEquals(EtatZanpakuto.BANKAI, EtatZanpakuto.SHIKAI.suivant());
        assertEquals(EtatZanpakuto.BANKAI, EtatZanpakuto.BANKAI.suivant());
    }

    @Test
    void leMultiplicateurAugmenteLesDegats() {
        assertEquals(20, EtatZanpakuto.SCELLE.appliquerA(20));
        assertEquals(30, EtatZanpakuto.SHIKAI.appliquerA(20));
        assertEquals(50, EtatZanpakuto.BANKAI.appliquerA(20));
    }

    @Test
    void chaqueFormeAUnCoutDeLiberation() {
        assertEquals(0, EtatZanpakuto.SCELLE.getCoutReiatsu());
        assertEquals(20, EtatZanpakuto.SHIKAI.getCoutReiatsu());
        assertEquals(50, EtatZanpakuto.BANKAI.getCoutReiatsu());
    }
}
