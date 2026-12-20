package com.bleachsim.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bleachsim.modele.Combattant;
import com.bleachsim.modele.Hollow;
import com.bleachsim.modele.Statistiques;
import java.util.List;
import org.junit.jupiter.api.Test;

class EquipeTest {

    private static Hollow hollow(String nom) {
        return new Hollow(nom, new Statistiques(50, 0, 5, 0, 5));
    }

    @Test
    void refuseDeuxCombattantsDeMemeNom() {
        assertThrows(IllegalArgumentException.class,
                () -> new Equipe("Doublons", hollow("Clone"), hollow("Clone")));
    }

    @Test
    void leNomDeLEquipeEstObligatoire() {
        assertThrows(IllegalArgumentException.class, () -> new Equipe(" ", hollow("A1")));
    }

    @Test
    void uneEquipePeutEtreCreeeDepuisUneListe() {
        List<Hollow> hollows = List.of(hollow("A1"), hollow("A2"));   // List<Hollow> acceptée grâce à ? extends
        Equipe equipe = new Equipe("Liste", hollows);
        assertEquals(2, equipe.getMembres().size());
    }

    @Test
    void getMembresRenvoieUneCopieNonModifiable() {
        Equipe equipe = new Equipe("A", hollow("A1"));
        assertThrows(UnsupportedOperationException.class, () -> equipe.getMembres().add(hollow("A2")));
    }

    @Test
    void uneEquipeEstVaincueQuandTousSesMembresSontKO() {
        Hollow premier = hollow("A1");
        Hollow second = hollow("A2");
        Equipe equipe = new Equipe("A", premier, second);

        assertFalse(equipe.estVaincue());
        premier.subirDegats(1_000);
        assertFalse(equipe.estVaincue());
        second.subirDegats(1_000);
        assertTrue(equipe.estVaincue());
        assertTrue(equipe.premierSurvivant().isEmpty());
    }

    @Test
    void premierSurvivantIgnoreLesCombattantsKO() {
        Hollow ko = hollow("KO");
        Hollow vivant = hollow("Vivant");
        Equipe equipe = new Equipe("A", ko, vivant);
        ko.subirDegats(1_000);

        Combattant survivant = equipe.premierSurvivant().orElseThrow();
        assertEquals("Vivant", survivant.getNom());
        assertEquals(List.of(vivant), equipe.getSurvivants());
    }
}
