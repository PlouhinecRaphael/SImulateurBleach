package com.bleachsim.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bleachsim.fabrique.Personnages;
import com.bleachsim.modele.EtatZanpakuto;
import com.bleachsim.modele.Hollow;
import com.bleachsim.modele.Shinigami;
import com.bleachsim.modele.Statistiques;
import com.bleachsim.modele.Zanpakuto;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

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
    void lesFormesSontLibereesAvantLePremierTour() {
        Shinigami ichigo = new Shinigami("Ichigo", new Statistiques(100, 100, 10, 0, 10),
                new Zanpakuto("Zangetsu", 10));
        Equipe a = new Equipe("A", ichigo);
        Equipe b = new Equipe("B", hollow("Hollow", 10, 1, 1));

        new Combat(a, b, journal).lancer();

        assertEquals(EtatZanpakuto.SHIKAI, ichigo.getEtat());
        assertEquals("Ichigo libère sa puissance !", messages.get(1));   // juste après le titre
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

    @Test
    void ichigoAtteintSonBankaiEtBatGrimmjow() {
        Shinigami ichigo = Personnages.ichigo();
        Equipe a = new Equipe("A", ichigo);

        var vainqueur = new Combat(a, new Equipe("B", Personnages.grimmjow()), journal).lancer();

        assertEquals(EtatZanpakuto.BANKAI, ichigo.getEtat());
        assertSame(a, vainqueur.orElseThrow());
    }

    @Test
    void leCombatDeReferenceProduitLaSortieAttendue() {
        Equipe soulSociety = new Equipe("Soul Society",
                Personnages.ichigo(), Personnages.rukia(), Personnages.byakuya());
        Equipe huecoMundo = new Equipe("Hueco Mundo",
                Personnages.grimmjow(), Personnages.ulquiorra(), Personnages.hollow(1), Personnages.hollow(2));

        var vainqueur = new Combat(soulSociety, huecoMundo, journal).lancer();

        assertSame(soulSociety, vainqueur.orElseThrow());
        assertEquals(List.of(
                "=== Soul Society VS Hueco Mundo ===",
                "Ichigo Kurosaki libère sa puissance !",
                "Ichigo Kurosaki libère sa puissance !",
                "Rukia Kuchiki libère sa puissance !",
                "Byakuya Kuchiki libère sa puissance !",
                "Byakuya Kuchiki libère sa puissance !",
                "Grimmjow Jaegerjaquez libère sa puissance !",
                "Ulquiorra Cifer libère sa puissance !",
                "--- Tour 1 ---",
                "Grimmjow Jaegerjaquez utilise Cero (Resurreccion) sur Ichigo Kurosaki : -66 PV (reste 74)",
                "Byakuya Kuchiki utilise Coup de Senbonzakura (BANKAI) sur Grimmjow Jaegerjaquez : -72 PV (reste 58)",
                "Ichigo Kurosaki utilise Coup de Zangetsu (BANKAI) sur Grimmjow Jaegerjaquez : -58 PV (reste 0) - K.O. !",
                "Ulquiorra Cifer utilise Cero (Resurreccion) sur Ichigo Kurosaki : -60 PV (reste 14)",
                "Rukia Kuchiki utilise Coup de Sode no Shirayuki (SHIKAI) sur Ulquiorra Cifer : -23 PV (reste 102)",
                "Hollow #1 utilise Cero sur Ichigo Kurosaki : -14 PV (reste 0) - K.O. !",
                "Hollow #2 utilise Cero sur Rukia Kuchiki : -20 PV (reste 80)"),
                messages.subList(0, 16));
        assertEquals("Byakuya Kuchiki utilise Coup de Senbonzakura (BANKAI) sur Hollow #2 : -60 PV (reste 0) - K.O. !",
                messages.get(messages.size() - 2));
        assertEquals("Victoire de Soul Society !", messages.getLast());
    }
}
