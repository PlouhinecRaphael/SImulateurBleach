package com.bleachsim.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bleachsim.fabrique.Personnages;
import com.bleachsim.modele.Combattant;
import com.bleachsim.modele.EtatZanpakuto;
import com.bleachsim.modele.Hollow;
import com.bleachsim.modele.Shinigami;
import com.bleachsim.modele.Statistiques;
import com.bleachsim.modele.Zanpakuto;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class CombatTest {

    private final List<String> messages = new ArrayList<>();
    private final Journal journal = messages::add;     // le journal de test écrit dans une liste

    /** Hollow sans reiatsu (donc sans Cero) : ses dégâts sont exactement sa force. */
    private static Hollow hollow(String nom, int pv, int force, int vitesse) {
        return new Hollow(nom, new Statistiques(pv, 0, force, 0, vitesse));
    }

    @Test
    void lEquipeQuiResisteRemporteLeCombat() {
        Equipe forts = new Equipe("Forts", hollow("Fort", 100, 50, 10));
        Equipe faibles = new Equipe("Faibles", hollow("Faible", 20, 1, 5));

        var vainqueur = new Combat(forts, faibles, journal).lancer();

        assertSame(forts, vainqueur.orElseThrow());
        assertTrue(faibles.estVaincue());
        assertTrue(messages.contains("Victoire de Forts !"));
    }

    @Test
    void leCombattantLePlusRapideFrappeEnPremier() {
        // Chacun peut tuer l'autre d'un seul coup : seul le plus rapide survit.
        Equipe lente = new Equipe("Lente", hollow("Lent", 10, 100, 1));
        Equipe rapide = new Equipe("Rapide", hollow("Rapide", 10, 100, 99));

        var vainqueur = new Combat(lente, rapide, journal).lancer();

        assertSame(rapide, vainqueur.orElseThrow());
    }

    @Test
    void aVitesseEgaleLOrdreAlphabetiqueDecide() {
        Equipe b = new Equipe("B", hollow("Zoe", 10, 100, 5));
        Equipe a = new Equipe("A", hollow("Abel", 10, 100, 5));

        var vainqueur = new Combat(b, a, journal).lancer();

        assertSame(a, vainqueur.orElseThrow());                     // Abel joue avant Zoe
    }

    @Test
    void ilYAMatchNulQuandLaLimiteDeToursEstAtteinte() {
        Equipe a = new Equipe("A", hollow("A1", 1_000, 1, 10));
        Equipe b = new Equipe("B", hollow("B1", 1_000, 1, 10));

        assertTrue(new Combat(a, b, journal).lancer(3).isEmpty());   // surcharge : limite de 3 tours
        assertEquals("Match nul : limite de tours atteinte", messages.getLast());
        assertTrue(messages.contains("--- Tour 3 ---"));
    }

    @Test
    void laLimiteDeToursDoitEtrePositive() {
        Equipe a = new Equipe("A", hollow("A1", 10, 1, 10));
        Equipe b = new Equipe("B", hollow("B1", 10, 1, 10));
        Combat combat = new Combat(a, b, journal);

        assertThrows(IllegalArgumentException.class, () -> combat.lancer(0));
    }

    @Test
    void unCombattantNeLibereSaFormeQuUneFoisBlesse() {
        Shinigami ichigo = new Shinigami("Ichigo", new Statistiques(100, 100, 10, 0, 1),
                new Zanpakuto("Zangetsu", 10));
        Combat combat = new Combat(new Equipe("A", ichigo), new Equipe("B", hollow("Hollow", 1_000, 20, 10)), journal);

        combat.lancer(1);                                                // 80 PV : au-dessus de 75 %
        assertEquals(EtatZanpakuto.SCELLE, ichigo.getEtat());

        combat.lancer(1);                                                // 60 PV : il se libère, puis attaque
        assertEquals(EtatZanpakuto.SHIKAI, ichigo.getEtat());
        int liberation = messages.indexOf("Ichigo libère Zangetsu (SHIKAI) !");
        assertTrue(messages.get(liberation + 1).startsWith("Ichigo utilise Coup de Zangetsu (SHIKAI)"));
    }

    @Test
    void uneEquipeVideEstRefusee() {
        Equipe vide = new Equipe("Vide");
        Equipe equipe = new Equipe("A", hollow("A1", 10, 1, 1));

        assertThrows(IllegalArgumentException.class, () -> new Combat(vide, equipe, journal));
    }

    @Test
    void deuxCombattantsIdentiquesDansDesEquipesAdversesPeuventSAffronter() {
        Hollow rapide = hollow("Hollow #1", 10, 100, 99);
        Hollow lent = hollow("Hollow #1", 10, 100, 1);          // même nom, même classe
        Equipe a = new Equipe("A", lent);
        Equipe b = new Equipe("B", rapide);

        var vainqueur = new Combat(a, b, journal).lancer();

        assertSame(b, vainqueur.orElseThrow());
        assertTrue(lent.estKO());
    }

    @Test
    void unCombattantNAttaquePasSonCoequipierQuandLAdversaireAUnHomonyme() {
        Hollow coequipier = hollow("Coéquipier", 100, 0, 1);
        Equipe a = new Equipe("A", hollow("Hollow #1", 100, 0, 1));
        Equipe b = new Equipe("B", coequipier, hollow("Hollow #1", 100, 50, 99));

        new Combat(a, b, journal).lancer(1);

        assertEquals("Hollow #1 utilise Coup de griffes sur Hollow #1 : -50 PV (reste 50)", messages.get(2));
        assertEquals(99, coequipier.getPv());                   // seul l'adversaire l'a touché (1 PV minimum)
    }

    /** Les duels dont le manga donne le vainqueur (colonne de gauche). */
    static Stream<Arguments> duelsDuManga() {
        return Stream.of(
                Arguments.of(Personnages.ichigo(), Personnages.grimmjow()),
                Arguments.of(Personnages.ulquiorra(), Personnages.ichigo()),
                Arguments.of(Personnages.ichigoHollow(), Personnages.ulquiorra()),
                Arguments.of(Personnages.ulquiorra(), Personnages.grimmjow()),
                Arguments.of(Personnages.byakuya(), Personnages.renji()),
                Arguments.of(Personnages.rukiaCapitaine(), Personnages.asNodt()));
    }

    @ParameterizedTest
    @MethodSource("duelsDuManga")
    void lesDuelsFinissentCommeDansLeManga(Combattant gagnant, Combattant perdant) {
        Equipe a = new Equipe("A", gagnant);

        assertSame(a, new Combat(a, new Equipe("B", perdant), journal).lancer().orElseThrow());
    }

    @Test
    void ichigoUtiliseBankaiPuisMasqueContreGrimmjow() {
        new Combat(new Equipe("A", Personnages.ichigo()), new Equipe("B", Personnages.grimmjow()), journal).lancer();

        int pantera = messages.indexOf("Grimmjow Jaegerjaquez libère Pantera !");
        int bankai = messages.indexOf("Ichigo Kurosaki libère Tensa Zangetsu (BANKAI) !");
        int masque = messages.indexOf("Ichigo Kurosaki libère son masque de Hollow !");
        assertTrue(0 < pantera && pantera < bankai && bankai < masque);
    }

    @Test
    void lEquipeDeSoulSocietyGagneLeCombatDeReference() {
        Equipe soulSociety = new Equipe("Soul Society",
                Personnages.ichigo(), Personnages.rukia(), Personnages.byakuya());
        Equipe huecoMundo = new Equipe("Hueco Mundo",
                Personnages.grimmjow(), Personnages.ulquiorra(), Personnages.hollow(1), Personnages.hollow(2));

        var vainqueur = new Combat(soulSociety, huecoMundo, journal).lancer();

        assertSame(soulSociety, vainqueur.orElseThrow());
        assertEquals("=== Soul Society VS Hueco Mundo ===", messages.getFirst());
        assertEquals("--- Tour 1 ---", messages.get(1));                 // plus aucune libération avant le combat
        assertEquals("Victoire de Soul Society !", messages.getLast());
    }
}
