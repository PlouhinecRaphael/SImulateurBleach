package com.bleachsim.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bleachsim.exception.CibleInvalideException;
import com.bleachsim.exception.CombatException;
import com.bleachsim.exception.ReiatsuInsuffisantException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Combattant (algorithme commun d'attaque)")
class CombattantTest {

    private static final Statistiques STATS = new Statistiques(100, 50, 10, 3, 5);

    private Combattant attaquant;
    private Combattant cible;

    /** Combattant de test (classe anonyme) : une seule attaque, aux dégâts et au coût choisis. */
    private static Combattant combattant(String nom, int degats, int cout) {
        return new Combattant(nom, STATS) {
            @Override
            protected Attaque choisirAttaque(Combattant adversaire) {
                return new Attaque("Coup de test", degats, cout);
            }
        };
    }

    @BeforeEach
    void preparer() {
        attaquant = combattant("Attaquant", 20, 10);
        cible = combattant("Cible", 20, 10);
    }

    @Test
    void unNouveauCombattantEstEnPleineForme() {
        assertEquals(100, attaquant.getPv());
        assertEquals(50, attaquant.getReiatsu());
        assertFalse(attaquant.estKO());
    }

    @Test
    void leNomEstObligatoireEtNormalise() {
        assertEquals("Ichigo", combattant("  Ichigo ", 1, 0).getNom());
        assertThrows(IllegalArgumentException.class, () -> combattant("  ", 1, 0));
    }

    @Test
    @DisplayName("une attaque inflige (dégâts - défense) et consomme du reiatsu")
    void attaquerAppliqueLesDegatsEtLeCout() throws CombatException {
        ResultatAttaque resultat = attaquant.attaquer(cible);

        assertEquals(17, resultat.degatsInfliges());       // 20 - 3 de défense
        assertEquals(83, cible.getPv());
        assertEquals(83, resultat.pvRestants());
        assertEquals(40, attaquant.getReiatsu());          // 50 - 10
        assertSame(attaquant, resultat.attaquant());
        assertSame(cible, resultat.cible());
    }

    @Test
    void leResultatSeDecritAuFormatDuJournal() throws CombatException {
        assertEquals("Attaquant utilise Coup de test sur Cible : -17 PV (reste 83)",
                attaquant.attaquer(cible).decrire());

        Combattant tueur = combattant("Tueur", 500, 0);
        assertEquals("Tueur utilise Coup de test sur Cible : -83 PV (reste 0) - K.O. !",
                tueur.attaquer(cible).decrire());
    }

    @Test
    void uneDefenseTropForteLaisseQuandMemeUnDegat() {
        assertEquals(1, cible.subirDegats(2));
    }

    @Test
    void lesPvNeDescendentJamaisSousZero() {
        assertEquals(100, cible.subirDegats(500));         // seuls 100 PV pouvaient être perdus
        assertEquals(0, cible.getPv());
        assertTrue(cible.estKO());
    }

    @Test
    void uneCibleDejaKONePeutPlusEtreAttaquee() {
        cible.subirDegats(500);
        assertThrows(CibleInvalideException.class, () -> attaquant.attaquer(cible));
    }

    @Test
    void onNePeutPasSAttaquerSoiMeme() {
        assertThrows(CibleInvalideException.class, () -> attaquant.attaquer(attaquant));
    }

    @Test
    void uneCibleNullEstRefusee() {
        assertThrows(NullPointerException.class, () -> attaquant.attaquer(null));
    }

    @Test
    void unCombattantKONePeutPasAttaquer() {
        attaquant.subirDegats(500);
        assertThrows(IllegalStateException.class, () -> attaquant.attaquer(cible));
    }

    @Test
    void uneAttaqueTropCouteuseEstRefuseeSansRienModifier() {
        Combattant gourmand = combattant("Gourmand", 20, 60);   // coûte plus que les 50 de reiatsu

        assertThrows(ReiatsuInsuffisantException.class, () -> gourmand.attaquer(cible));
        assertEquals(100, cible.getPv());
        assertEquals(50, gourmand.getReiatsu());
    }

    @Test
    void leReiatsuRecupereNeDepassePasLeMaximum() throws CombatException {
        attaquant.attaquer(cible);                          // 50 -> 40
        attaquant.recupererReiatsu(100);
        assertEquals(50, attaquant.getReiatsu());
    }

    @Test
    void onNePeutPasRecupererUneQuantiteNegative() {
        assertThrows(IllegalArgumentException.class, () -> attaquant.recupererReiatsu(-1));
    }

    @Test
    void deuxCombattantsDeMemeNomSontLeMemeCombattant() {
        assertEquals(combattant("Ichigo", 1, 0), combattant("Ichigo", 99, 5));
        assertEquals(combattant("Ichigo", 1, 0).hashCode(), combattant("Ichigo", 1, 0).hashCode());
        assertNotEquals(combattant("Ichigo", 1, 0), combattant("Rukia", 1, 0));
    }

    @Test
    void deuxCombattantsDeMemeNomMaisDeClassesDifferentesSontDifferents() {
        Zanpakuto zanpakuto = new Zanpakuto("Zangetsu", 10);
        assertNotEquals(new Shinigami("Ichigo", STATS, zanpakuto), new Capitaine("Ichigo", STATS, zanpakuto));
    }
}
