package com.bleachsim.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TexteConsoleTest {

    private static final String TEXTE = "Rukia libère Hadō n° 73 : Sōren Sōkatsui, Desgarrón, Uryū";

    @ParameterizedTest
    @ValueSource(strings = {"IBM850", "windows-1252"})
    void uneConsoleWindowsPerdSeulementLesAccentsQuElleNeConnaitPas(String encodage) {
        assertEquals("Rukia libère Hado n° 73 : Soren Sokatsui, Desgarrón, Uryu",
                TexteConsole.adapter(TEXTE, Charset.forName(encodage)));
    }

    @Test
    void uneConsoleUtf8AfficheLeTexteExact() {
        assertEquals(TEXTE, TexteConsole.adapter(TEXTE, StandardCharsets.UTF_8));
    }
}
