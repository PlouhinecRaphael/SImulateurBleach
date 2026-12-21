package com.bleachsim.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bleachsim.exception.CombatException;
import com.bleachsim.exception.ReiatsuInsuffisantException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ShinigamiTest {

    private static final Statistiques STATS = new Statistiques(100, 100, 10, 0, 10);
    private static final Zanpakuto ZANGETSU = new Zanpakuto("Zangetsu", 10);

    private Shinigami shinigami;
    private Hollow sacDeFrappe;

    @BeforeEach
    void preparer() {
        shinigami = new Shinigami("Ichigo", STATS, ZANGETSU);
        sacDeFrappe = new Hollow("Sac de frappe", new Statistiques(10_000, 0, 1, 0, 1));
    }

    @Test
    void lesDegatsAugmententQuandLeShikaiEstLibere() throws CombatException {
        ResultatAttaque scelle = shinigami.attaquer(sacDeFrappe);
        assertEquals(20, scelle.degatsInfliges());                           // (10 + 10) x 100 %
        assertEquals("Coup de Zangetsu (SCELLE)", scelle.attaque().nom());

        shinigami.liberer();
        assertEquals(30, shinigami.attaquer(sacDeFrappe).degatsInfliges());   // (10 + 10) x 150 %
    }

    @Test
    void unShinigamiOrdinaireNeDepassePasLeShikai() throws ReiatsuInsuffisantException {
        shinigami.liberer();

        assertEquals(EtatZanpakuto.SHIKAI, shinigami.getEtat());
        assertFalse(shinigami.peutLiberer());
        assertThrows(IllegalStateException.class, shinigami::liberer);
    }

    @Test
    void unCapitainePeutAtteindreLeBankai() throws CombatException {
        Capitaine byakuya = new Capitaine("Byakuya", STATS, new Zanpakuto("Senbonzakura", 10));

        byakuya.liberer();
        byakuya.liberer();

        assertEquals(EtatZanpakuto.BANKAI, byakuya.getEtat());
        assertEquals(30, byakuya.getReiatsu());                               // 100 - 20 - 50
        assertEquals(55, byakuya.attaquer(sacDeFrappe).degatsInfliges());     // 20 x 250 % x 110 %
    }

    @Test
    void unShinigamiPeutMaitriserLeBankaiSansEtreCapitaine() throws CombatException {
        Shinigami ichigo = new Shinigami("Ichigo", STATS, ZANGETSU, EtatZanpakuto.BANKAI);

        ichigo.liberer();
        ichigo.liberer();

        assertEquals(EtatZanpakuto.BANKAI, ichigo.getEtat());
        assertFalse(ichigo.peutLiberer());
        assertEquals(50, ichigo.attaquer(sacDeFrappe).degatsInfliges());      // 20 x 250 %, sans le bonus de capitaine
    }

    @Test
    void leCapitaineFrappePlusFortQueLeShinigamiDeMemeForme() throws CombatException {
        Capitaine capitaine = new Capitaine("Capitaine", STATS, ZANGETSU);
        assertEquals(22, capitaine.attaquer(sacDeFrappe).degatsInfliges());   // 20 + 10 %
    }

    @Test
    void laLiberationEstRefuseeSansAssezDeReiatsu() {
        Shinigami epuise = new Shinigami("Epuise", new Statistiques(100, 10, 10, 0, 10), ZANGETSU);

        assertThrows(ReiatsuInsuffisantException.class, epuise::liberer);
        assertEquals(EtatZanpakuto.SCELLE, epuise.getEtat());
        assertEquals(10, epuise.getReiatsu());
    }

    @Test
    void essayerLibererNeLevePasDException() {
        Shinigami epuise = new Shinigami("Epuise", new Statistiques(100, 10, 10, 0, 10), ZANGETSU);

        assertFalse(epuise.essayerLiberer());
        assertTrue(shinigami.essayerLiberer());
        assertFalse(shinigami.essayerLiberer());                              // plus rien à libérer
    }
}
