# SImulateurBleach

Simulateur de combat au tour par tour dans l'univers de *Bleach*, en Java 25.

## Lancer le projet

```bash
mvn test                                        # tests
mvn compile
java -cp target/classes com.bleachsim.Main      # combat de démonstration
```

Sous Windows, la console ne connaît souvent pas le « ō » : le programme écrit alors « Hado » au lieu de « Hadō ».
Pour voir les vrais noms, tape `chcp 65001` dans PowerShell avant de lancer le programme.

## Règles du combat

- Les plus rapides jouent d'abord et attaquent le premier adversaire encore debout.
- Chaque combattant récupère 5 de reiatsu par tour (10 pour un Quincy).
- Chacun utilise sa technique la plus puissante, en gardant assez de reiatsu pour ses prochaines libérations.
- Un combattant cache son jeu : il libère une forme par tour, à partir de 75 % de ses PV ou moins, puis attaque.
- Le shikai multiplie les dégâts par 1,5 et le bankai par 3.

| Type | Particularité |
| --- | --- |
| `Shinigami`, `Capitaine` | Zanpakuto, kidō, grade et division. Le bankai dépend du personnage, pas du grade. |
| `Vizard` | Masque de Hollow après la dernière forme : 3 tours, une fois par combat. |
| `Hollow` | Griffes seulement. |
| `Menos` | Cero. Trois stades : Gillian, Adjuchas, Vasto Lorde. |
| `Arrancar` | Hierro et Resurrección, qui rend une partie des PV. |
| `Quincy` | Flèches spirituelles, absorption de reiatsu, Vollständig pour certains. |
| `Fullbringer` | Fait évoluer son Fullbring pendant le combat. |

Les personnages sont dans `fabrique/Personnages.java`. Les noms et les techniques viennent de Bleach, mais les
statistiques sont inventées.

Les guides du dossier `docs/` décrivent la première version du projet : les règles et la sortie ont changé depuis.
