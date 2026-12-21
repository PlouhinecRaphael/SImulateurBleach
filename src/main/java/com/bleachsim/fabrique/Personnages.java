package com.bleachsim.fabrique;

import com.bleachsim.modele.Arrancar;
import com.bleachsim.modele.Capitaine;
import com.bleachsim.modele.EtatZanpakuto;
import com.bleachsim.modele.Forme;
import com.bleachsim.modele.Fullbringer;
import com.bleachsim.modele.Grade;
import com.bleachsim.modele.Hollow;
import com.bleachsim.modele.Menos;
import com.bleachsim.modele.ProfilArrancar;
import com.bleachsim.modele.ProfilShinigami;
import com.bleachsim.modele.Quincy;
import com.bleachsim.modele.Shinigami;
import com.bleachsim.modele.StadeMenos;
import com.bleachsim.modele.Statistiques;
import com.bleachsim.modele.Technique;
import com.bleachsim.modele.Vizard;
import com.bleachsim.modele.Zanpakuto;
import java.util.List;
import java.util.Map;

/**
 * Fabrique de personnages prêts à combattre. Les noms et les techniques viennent de Bleach ; les
 * statistiques sont inventées, puis réglées pour que les duels du manga finissent comme dans le manga.
 * Sauf mention contraire, chacun est représenté tel qu'il est pendant l'arc Hueco Mundo.
 *
 * <p>Classe utilitaire : uniquement des méthodes statiques, aucune instance.
 */
public final class Personnages {

    private static final Technique CERO = new Technique("Cero", 200, 30);
    private static final Technique GRAN_REY_CERO = new Technique("Gran Rey Cero", 230, 40);

    private Personnages() {
        // classe utilitaire : on ne l'instancie jamais
    }

    // ----- Shinigami

    /** Zangetsu est toujours en shikai. Ichigo n'est pas un Vizard du groupe de Shinji, mais il a le même masque. */
    public static Shinigami ichigo() {
        Zanpakuto zangetsu = new Zanpakuto("Zangetsu", 18, "Tensa Zangetsu", Map.of(
                EtatZanpakuto.SHIKAI, List.of(new Technique("Getsuga Tenshō", 150, 20)),
                EtatZanpakuto.BANKAI, List.of(new Technique("Getsuga Tenshō noir", 200, 35))));
        return new Vizard("Ichigo Kurosaki", new Statistiques(250, 210, 22, 6, 17), zangetsu,
                new ProfilShinigami(Grade.REMPLACANT, ProfilShinigami.SANS_DIVISION,
                        EtatZanpakuto.SHIKAI, EtatZanpakuto.BANKAI, List.of()));
    }

    /** Rukia avant la guerre contre les Quincy : pas encore de bankai. */
    public static Shinigami rukia() {
        return new Shinigami("Rukia Kuchiki", new Statistiques(180, 150, 16, 4, 14), sodeNoShirayuki(),
                new ProfilShinigami(Grade.MEMBRE, 13, EtatZanpakuto.SCELLE, EtatZanpakuto.SHIKAI,
                        kidoDeRukia()));
    }

    /** Rukia à la fin du manga : capitaine de la 13e division, avec son bankai. */
    public static Capitaine rukiaCapitaine() {
        return new Capitaine("Rukia Kuchiki", new Statistiques(230, 210, 20, 6, 17), sodeNoShirayuki(),
                13, kidoDeRukia());
    }

    public static Capitaine byakuya() {
        Zanpakuto senbonzakura = new Zanpakuto("Senbonzakura", 20, "Senbonzakura Kageyoshi", Map.of(
                EtatZanpakuto.BANKAI, List.of(
                        new Technique("Gōkei", 130, 20),
                        new Technique("Senkei", 150, 30),
                        new Technique("Shūkei : Hakuteiken", 180, 50))));
        return new Capitaine("Byakuya Kuchiki", new Statistiques(250, 210, 21, 9, 18), senbonzakura, 6, List.of(
                new Technique("Senka (shunpo)", 115, 10),
                new Technique("Hadō n° 4 : Byakurai", 120, 15),
                new Technique("Hadō n° 33 : Sōkatsui", 130, 20)));
    }

    /** Un des rares lieutenants à maîtriser le bankai. */
    public static Shinigami renji() {
        Zanpakuto zabimaru = new Zanpakuto("Zabimaru", 17, "Hihiō Zabimaru", Map.of(
                EtatZanpakuto.SHIKAI, List.of(new Technique("Higa Zekkō", 140, 25)),
                EtatZanpakuto.BANKAI, List.of(new Technique("Hikotsu Taihō", 150, 30))));
        return new Shinigami("Renji Abarai", new Statistiques(205, 165, 18, 5, 14), zabimaru,
                new ProfilShinigami(Grade.LIEUTENANT, 6, EtatZanpakuto.SCELLE, EtatZanpakuto.BANKAI, List.of()));
    }

    /** Shinji pendant son exil. Son bankai n'apparaît que dans un roman, il s'arrête donc au shikai. */
    public static Vizard shinji() {
        Zanpakuto sakanade = new Zanpakuto("Sakanade", 22, "Sakanade", Map.of(
                EtatZanpakuto.SHIKAI, List.of(new Technique("Monde inversé", 160, 20))));
        return new Vizard("Shinji Hirako", new Statistiques(240, 210, 28, 7, 18), sakanade,
                new ProfilShinigami(Grade.EXILE, ProfilShinigami.SANS_DIVISION,
                        EtatZanpakuto.SCELLE, EtatZanpakuto.SHIKAI, List.of()));
    }

    private static Zanpakuto sodeNoShirayuki() {
        return new Zanpakuto("Sode no Shirayuki", 14, "Hakka no Togame", Map.of(
                EtatZanpakuto.SHIKAI, List.of(
                        new Technique("Some no mai : Tsukishiro", 130, 15),
                        new Technique("Tsugi no mai : Hakuren", 150, 25),
                        new Technique("San no mai : Shirafune", 120, 10)),
                EtatZanpakuto.BANKAI, List.of(new Technique("Zéro absolu", 180, 40))));
    }

    private static List<Technique> kidoDeRukia() {
        return List.of(new Technique("Hadō n° 73 : Sōren Sōkatsui", 140, 25));
    }

    // ----- Quincy et Fullbringer

    public static Quincy uryu() {
        return new Quincy("Uryū Ishida", new Statistiques(185, 165, 22, 4, 17), List.of(
                new Technique("Seele Schneider", 180, 20),
                new Technique("Licht Regen", 220, 35)), List.of());
    }

    /** Adversaire de Rukia et de Byakuya pendant la guerre contre les Quincy. */
    public static Quincy asNodt() {
        return new Quincy("Äs Nödt", new Statistiques(230, 195, 25, 5, 16),
                List.of(new Technique("Épines de la Peur", 190, 25)),
                List.of(new Forme("Tatarforas", 150, 40, 0, List.of(new Technique("La Peur", 190, 30)))));
    }

    public static Fullbringer chad() {
        return new Fullbringer("Yasutora Sado", new Statistiques(230, 135, 24, 7, 10), List.of(
                new Forme("Brazo Derecha de Gigante", 130, 15, 0, List.of(new Technique("El Directo", 150, 20))),
                new Forme("Brazo Izquierda del Diablo", 170, 20, 0, List.of(new Technique("La Muerte", 170, 30)))));
    }

    // ----- Arrancars

    public static Arrancar grimmjow() {
        return new Arrancar("Grimmjow Jaegerjaquez", new Statistiques(230, 180, 23, 5, 17),
                new ProfilArrancar(6, 30, 0, List.of(CERO, GRAN_REY_CERO), List.of(
                        new Forme("Pantera", 150, 40, 40, List.of(CERO, new Technique("Desgarrón", 240, 45))))));
    }

    /** Seul Arrancar connu à posséder une seconde libération, et à avoir gardé sa régénération. */
    public static Arrancar ulquiorra() {
        return new Arrancar("Ulquiorra Cifer", new Statistiques(240, 270, 25, 9, 17),
                new ProfilArrancar(4, 45, 12, List.of(CERO), List.of(
                        new Forme("Murciélago", 150, 40, 40, List.of(new Technique("Cero Oscuras", 220, 35))),
                        new Forme("Segunda Etapa", 200, 50, 20, List.of(
                                new Technique("Cero Oscuras", 220, 35),
                                new Technique("Lanza del Relámpago", 250, 50))))));
    }

    // ----- Hollows

    /** « Hollow #n » : délègue à hollow(String). */
    public static Hollow hollow(int numero) {
        return hollow("Hollow #" + numero);
    }

    public static Hollow hollow(String nom) {
        return new Hollow(nom, new Statistiques(105, 40, 12, 2, 8));
    }

    public static Menos gillian() {
        return new Menos("Gillian", new Statistiques(195, 60, 16, 4, 4), StadeMenos.GILLIAN);
    }

    public static Menos adjuchas() {
        return new Menos("Adjuchas", new Statistiques(205, 80, 18, 5, 12), StadeMenos.ADJUCHAS);
    }

    /** La transformation complète qui surgit pendant le second combat contre Ulquiorra. */
    public static Menos ichigoHollow() {
        return new Menos("Ichigo (Hollow complet)", new Statistiques(450, 300, 40, 25, 20), StadeMenos.VASTO_LORDE);
    }
}
