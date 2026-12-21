package com.bleachsim.combat;

import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.text.Normalizer;

/**
 * Adapte un texte aux caractères que la console sait afficher. La console Windows ne connaît souvent pas
 * le « ō » : sans adaptation, Java le remplace par « ? ».
 */
final class TexteConsole {

    private TexteConsole() {
    }

    /** Retire l'accent des seules lettres absentes de cet encodage : « Hadō » devient « Hado », « libère » ne change pas. */
    static String adapter(String texte, Charset encodage) {
        CharsetEncoder encodeur = encodage.newEncoder();
        if (encodeur.canEncode(texte)) {
            return texte;
        }
        StringBuilder resultat = new StringBuilder();
        for (char lettre : texte.toCharArray()) {
            resultat.append(encodeur.canEncode(lettre) ? String.valueOf(lettre) : sansAccent(lettre));
        }
        return resultat.toString();
    }

    /** NFD sépare la lettre de son accent (ō = o + macron), puis on supprime l'accent (catégorie Unicode M). */
    private static String sansAccent(char lettre) {
        return Normalizer.normalize(String.valueOf(lettre), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
