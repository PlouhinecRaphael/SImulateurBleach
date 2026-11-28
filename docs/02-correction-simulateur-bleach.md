# ✅ 02 — Correction : Simulateur de combat Bleach

> ⚠️ **Ouvre ce fichier après avoir essayé.** Utilise-le pour **comparer** (ta solution marche ? en quoi est-elle différente ?) et pour comprendre **pourquoi** le code est écrit ainsi — pas pour le recopier.
> Si tu bloques depuis plus de 30 minutes sur une étape, ouvre seulement la section de cette étape.

📁 Série : `00-installation-et-outils.md` · `01-guide-simulateur-bleach.md` · **`02-correction-simulateur-bleach.md` (ce fichier)**

## Sommaire

1. [Vue d'ensemble](#1-vue-densemble)
2. [Corrigé de la phase de réflexion](#2-corrigé-de-la-phase-de-réflexion)
3. [Le code, étape par étape](#3-le-code-étape-par-étape)
4. [Les tests](#4-les-tests)
5. [Résultat de l'exécution](#5-résultat-de-lexécution)
6. [Corrigés des bonus](#6-corrigés-des-bonus)
7. [Bilan : notions, DRY, SOLID, décisions de conception](#7-bilan--notions-dry-solid-décisions-de-conception)
8. [Pour aller plus loin](#8-pour-aller-plus-loin)

> ✔️ **Vérifié** : ce code a été compilé avec `-Xlint:all` **sans aucun avertissement**, et les 38 tests de la section 4 passent (vérification faite avec un JDK 21 et un exécuteur de tests compatible avec l'API JUnit). Il n'utilise que des fonctionnalités de Java 16 à 21 (records, `instanceof` avec motif, `toList()`, `getLast()`, types scellés), toutes disponibles en Java 25. **Lance `mvn test` chez toi** pour confirmer avec JUnit 6 et Java 25.

---

## 1. Vue d'ensemble

### 1.1 Arborescence

```text
src/main/java/com/bleachsim/
├── Main.java
├── modele/
│   ├── Combattant.java              classe abstraite (la racine)
│   ├── Shinigami.java               hérite de Combattant · implémente Liberable
│   ├── Capitaine.java               hérite de Shinigami
│   ├── Hollow.java                  hérite de Combattant
│   ├── Arrancar.java                hérite de Hollow · implémente Liberable
│   ├── Liberable.java               interface (une capacité)
│   ├── Zanpakuto.java               record
│   ├── EtatZanpakuto.java           enum
│   ├── Statistiques.java            record
│   ├── Attaque.java                 record
│   └── ResultatAttaque.java         record
├── exception/
│   ├── CombatException.java         (contrôlée)
│   ├── ReiatsuInsuffisantException.java
│   └── CibleInvalideException.java
├── combat/
│   ├── Equipe.java                  classe finale
│   ├── Combat.java
│   └── Journal.java                 interface fonctionnelle
└── fabrique/
    └── Personnages.java             classe utilitaire (méthodes statiques)
```

### 1.2 Diagramme de classes

*(à afficher avec l'extension « Markdown Preview Mermaid Support »)*

```mermaid
classDiagram
    direction TB

    class Combattant {
        <<abstract>>
        -String nom
        -Statistiques stats
        -int pv
        -int reiatsu
        #choisirAttaque(Combattant cible) Attaque
        +attaquer(Combattant cible) ResultatAttaque
        +subirDegats(int degatsBruts) int
        +recupererReiatsu(int quantite)
        #depenserReiatsu(int quantite)
        +estKO() boolean
    }
    class Shinigami {
        -Zanpakuto zanpakuto
        -EtatZanpakuto etat
        #getEtatMaximal() EtatZanpakuto
    }
    class Capitaine
    class Hollow
    class Arrancar {
        -boolean resurrectionLiberee
    }
    class Liberable {
        <<interface>>
        +peutLiberer() boolean
        +liberer()
        +essayerLiberer() boolean
    }
    class Zanpakuto {
        <<record>>
        +String nom
        +int puissance
    }
    class EtatZanpakuto {
        <<enumeration>>
        SCELLE
        SHIKAI
        BANKAI
    }
    class Statistiques {
        <<record>>
    }
    class Attaque {
        <<record>>
    }
    class ResultatAttaque {
        <<record>>
    }
    class Equipe
    class Combat
    class Journal {
        <<interface>>
        +ecrire(String message)
    }

    Combattant <|-- Shinigami
    Combattant <|-- Hollow
    Shinigami <|-- Capitaine
    Hollow <|-- Arrancar
    Liberable <|.. Shinigami
    Liberable <|.. Arrancar
    Shinigami --> Zanpakuto : manie
    Shinigami --> EtatZanpakuto
    Combattant --> Statistiques
    Combattant ..> Attaque : choisit
    Combattant ..> ResultatAttaque : produit
    Equipe "1" o-- "1..*" Combattant : membres
    Combat "1" --> "2" Equipe : oppose
    Combat --> Journal
```

**Comment le lire** : flèche pleine à triangle vide = *héritage* (`extends`) ; pointillé à triangle vide = *implémente une interface* ; losange vide = *agrégation* (l'équipe contient des combattants qui existent indépendamment d'elle) ; flèche simple = *« utilise / a un »*.

---

## 2. Corrigé de la phase de réflexion

### 2.A Noms et verbes → classes, attributs, méthodes

| Mot du cahier des charges | Verdict | Pourquoi |
|---|---|---|
| combattant | classe **abstraite** `Combattant` | concept commun à tous, mais « un combattant tout court » n'existe pas |
| Shinigami, Hollow, Capitaine, Arrancar | classes **filles** | types concrets, chacun avec sa façon d'agir |
| nom, PV, reiatsu | **attributs** de `Combattant` | état commun à tous |
| force, défense, vitesse, PV max, reiatsu max | record `Statistiques` | valeurs fixes qui voyagent ensemble → un « objet-paramètre » immuable |
| zanpakuto | record `Zanpakuto` | valeur immuable (nom + puissance) **possédée** par un Shinigami |
| scellé / shikai / bankai | **enum** `EtatZanpakuto` | ensemble fini de valeurs, chacune avec des données (pourcentage, coût) |
| attaque | record `Attaque` (le choix) + `ResultatAttaque` (la conséquence) | simples données, aucun comportement |
| attaquer, subir des dégâts, dépenser / récupérer du reiatsu | **méthodes** de `Combattant` | l'objet protège lui-même son état |
| libérer | méthode de l'**interface** `Liberable` | capacité partagée entre branches différentes |
| équipe | classe `Equipe` | collection avec des règles (pas de doublon, copie en lecture seule) |
| combat, tour | classe `Combat` | orchestration |
| journal | **interface** `Journal` | la sortie doit être remplaçable (console, liste de test, fichier…) |
| K.O. | méthode `estKO()` **calculée** (`pv == 0`) | une valeur dérivée ne se stocke pas : elle ne peut pas devenir incohérente |

### 2.B « Est-un » ou « a-un » ?

| Paire | Relation | Test de la phrase | Outil |
|---|---|---|---|
| Shinigami / Combattant | **est-un** | « Un Shinigami *est un* Combattant » ✔ | héritage |
| Capitaine / Shinigami | **est-un** | ✔ | héritage |
| Arrancar / Hollow | **est-un** | ✔ | héritage |
| Shinigami / Zanpakuto | **a-un** | « Un Shinigami *est un* zanpakuto » ✘ — « *possède* » ✔ | composition |
| Combattant / Statistiques | **a-un** | ✔ | composition |
| Equipe / Combattant | **a-des** | « Une équipe *est un* combattant » ✘ | agrégation (collection) |
| Combat / Equipe | **a-deux** | ✔ | composition |
| Combat / Journal | **utilise** | le combat *dépend* d'un journal qu'on lui **fournit** | dépendance injectée |

### 2.C Ce qui est commun, ce qui varie

| Comportement | Commun ? | Où le coder |
|---|---|---|
| vérifier que l'attaque est possible | ✅ commun | `Combattant` (méthode privée) |
| **choisir** l'attaque | ❌ **varie** | méthode **abstraite** `choisirAttaque`, redéfinie par chaque type |
| payer le coût en reiatsu | ✅ commun | `Combattant.depenserReiatsu` |
| appliquer les dégâts à la cible | ✅ commun | `Combattant.subirDegats` |
| formule de dégâts Shinigami / Hollow | ❌ varie | `choisirAttaque` de `Shinigami` / `Hollow` |
| +10 % du Capitaine | ❌ varie (spécialisation) | `Capitaine.choisirAttaque`, qui **appelle `super`** |
| Hierro de l'Arrancar | ❌ varie | `Arrancar.subirDegats`, qui **appelle `super`** |
| forme maximale (shikai / bankai) | ❌ varie un peu | « hook » `Shinigami.getEtatMaximal()` redéfini par `Capitaine` |
| libérer une forme | ➕ capacité partagée | interface `Liberable` (+ méthode `default essayerLiberer`) |

> 💡 **Le déclic** : *l'algorithme d'une attaque est identique pour tous*, seul **le choix de l'attaque** change. On écrit donc l'algorithme **une seule fois** dans la classe mère (`attaquer`, marquée `final`) et on laisse chaque classe fille fournir la seule pièce variable (`choisirAttaque`). C'est le patron **Template Method**.

### 2.D Classe abstraite ou interface ?

- **Peut-on créer un `Combattant` tout court ?** Non : il n'a pas de façon d'attaquer. → `abstract`.
- **Shinigami et Arrancar sont-ils de la même famille ?** Non (branches différentes), mais **tous deux savent libérer** une forme. Une capacité transversale = **interface** (`Liberable`). Un Java classe n'a qu'**un seul** parent, mais peut implémenter **plusieurs** interfaces.
- **Règle pratique** : *« qu'est-ce que c'est ? »* → classe (abstraite ou non) ; *« que sait-il faire ? »* → interface.
- **Ajouter un `Quincy`** : on ajoute **une classe** qui hérite de `Combattant` et définit `choisirAttaque`. **Aucune classe existante n'est modifiée** (principe ouvert/fermé — voir le bonus 1).

### 2.E Les erreurs possibles

| Situation | Nature | Exception | Contrôlée ? |
|---|---|---|---|
| PV max ≤ 0, statistique négative, nom vide, cible `null` | **bug de l'appelant** | `IllegalArgumentException` / `NullPointerException` (`requireNonNull`) | non |
| attaquer en étant K.O. ; libérer alors qu'il n'y a plus rien à libérer | **état incohérent** : bug de l'appelant | `IllegalStateException` | non |
| s'attaquer soi-même ; attaquer un K.O. | **règle du jeu**, récupérable | `CibleInvalideException` | **oui** |
| reiatsu insuffisant | **règle du jeu**, récupérable | `ReiatsuInsuffisantException` | **oui** |

*Critère* : si le code appelant **peut raisonnablement réagir** (choisir une autre cible, une autre attaque), l'exception est **contrôlée**. Si c'est une erreur de programmation, elle est **non contrôlée**.

### 2.F Plan de réalisation

On construit **du plus indépendant au plus dépendant**, pour pouvoir compiler et tester à chaque étape :

1. briques immuables (rien ne dépend d'elles de l'extérieur) → 2. exceptions → 3. `Combattant` (tout dépend de lui) → 4. `Liberable` → 5. `Shinigami`, `Capitaine` → 6. `Hollow`, `Arrancar` → 7. `Equipe`, `Journal` → 8. `Combat` (orchestre le reste) → 9. fabrique, `Main`, bilan.

---

## 3. Le code, étape par étape

### Étape 1 — Les briques immuables

#### 📄 `src/main/java/com/bleachsim/modele/Statistiques.java`

```java
package com.bleachsim.modele;

/**
 * Caractéristiques de base d'un combattant.
 *
 * <p>Regrouper ces cinq valeurs dans un « objet-paramètre » évite les constructeurs à rallonge.
 */
public record Statistiques(int pvMax, int reiatsuMax, int force, int defense, int vitesse) {

    public Statistiques {
        if (pvMax <= 0) {
            throw new IllegalArgumentException("Les PV max doivent être strictement positifs : " + pvMax);
        }
        if (reiatsuMax < 0 || force < 0 || defense < 0 || vitesse < 0) {
            throw new IllegalArgumentException("Les statistiques ne peuvent pas être négatives");
        }
    }
}
```

#### 📄 `src/main/java/com/bleachsim/modele/Zanpakuto.java`

```java
package com.bleachsim.modele;

/** L'arme spirituelle d'un Shinigami : un nom et une puissance (valeur immuable). */
public record Zanpakuto(String nom, int puissance) {

    public Zanpakuto {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du zanpakuto est obligatoire");
        }
        if (puissance < 0) {
            throw new IllegalArgumentException("La puissance ne peut pas être négative : " + puissance);
        }
        nom = nom.strip();
    }
}
```

#### 📄 `src/main/java/com/bleachsim/modele/EtatZanpakuto.java`

```java
package com.bleachsim.modele;

/** Les formes successives d'un zanpakuto, avec leur bonus de dégâts et leur coût de libération. */
public enum EtatZanpakuto {

    SCELLE(100, 0),
    SHIKAI(150, 20),
    BANKAI(250, 50);

    private final int pourcentageDegats;
    private final int coutReiatsu;

    EtatZanpakuto(int pourcentageDegats, int coutReiatsu) {
        this.pourcentageDegats = pourcentageDegats;
        this.coutReiatsu = coutReiatsu;
    }

    public int getCoutReiatsu() {
        return coutReiatsu;
    }

    /** Applique le multiplicateur de cette forme à des dégâts de base. */
    public int appliquerA(int degats) {
        return degats * pourcentageDegats / 100;
    }

    /** Forme suivante, ou la même forme si on est déjà au bout de l'évolution. */
    public EtatZanpakuto suivant() {
        EtatZanpakuto[] etats = values();
        return etats[Math.min(ordinal() + 1, etats.length - 1)];
    }
}
```

#### 📄 `src/main/java/com/bleachsim/modele/Attaque.java`

```java
package com.bleachsim.modele;

import java.util.Objects;

/** Une attaque choisie par un combattant : un nom, des dégâts bruts et un coût en reiatsu. */
public record Attaque(String nom, int degats, int cout) {

    public Attaque {
        Objects.requireNonNull(nom, "Le nom de l'attaque est obligatoire");
        if (degats < 0 || cout < 0) {
            throw new IllegalArgumentException("Les dégâts et le coût ne peuvent pas être négatifs");
        }
    }
}
```

**💡 À retenir**

- Un **`record`** est une classe de données **immuable** : Java génère le constructeur, les accesseurs (`pvMax()`), `equals`, `hashCode` et `toString`.
- Le **constructeur compact** (sans parenthèses) est l'endroit idéal pour **valider** : un objet invalide ne peut tout simplement pas exister. On peut même *normaliser* (`nom = nom.strip()` dans `Zanpakuto`).
- Un **`enum`** peut avoir des champs, un constructeur (toujours privé) et des méthodes : `EtatZanpakuto` contient les données **et** la logique `suivant()`, au lieu de les disperser chez l'appelant. `values()` et `ordinal()` sont fournis par Java.
- On calcule en **entiers** (`degats * 150 / 100`) : pas de `double`, donc pas d'erreurs d'arrondi flottant. ⚠️ **Multiplie d'abord, divise ensuite** (`degats * 150 / 100`) : `degats * (150 / 100)` donnerait `degats * 1`.

---

### Étape 2 — Les exceptions

#### 📄 `src/main/java/com/bleachsim/exception/CombatException.java`

```java
package com.bleachsim.exception;

import java.io.Serial;

/** Racine des erreurs « métier » du simulateur (exception contrôlée : le compilateur oblige à la gérer). */
public class CombatException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    public CombatException(String message) {
        super(message);
    }
}
```

#### 📄 `src/main/java/com/bleachsim/exception/ReiatsuInsuffisantException.java`

```java
package com.bleachsim.exception;

import java.io.Serial;

/** Levée quand un combattant n'a pas assez de reiatsu pour une action. */
public class ReiatsuInsuffisantException extends CombatException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final int requis;
    private final int disponible;

    public ReiatsuInsuffisantException(String nomCombattant, int requis, int disponible) {
        super(String.format("%s n'a pas assez de reiatsu : %d requis, %d disponible",
                nomCombattant, requis, disponible));
        this.requis = requis;
        this.disponible = disponible;
    }

    public int getRequis() {
        return requis;
    }

    public int getDisponible() {
        return disponible;
    }
}
```

#### 📄 `src/main/java/com/bleachsim/exception/CibleInvalideException.java`

```java
package com.bleachsim.exception;

import java.io.Serial;

/** Levée quand la cible d'une attaque n'est pas valide (déjà K.O., ou l'attaquant lui-même). */
public class CibleInvalideException extends CombatException {

    @Serial
    private static final long serialVersionUID = 1L;

    public CibleInvalideException(String message) {
        super(message);
    }
}
```

**💡 À retenir**

- `extends Exception` → exception **contrôlée** : le compilateur **oblige** l'appelant à la gérer (`try/catch`) ou à la déclarer (`throws`). `extends RuntimeException` serait non contrôlée.
- **Hiérarchie** : `catch (CombatException e)` attrape **aussi** les deux filles (polymorphisme des exceptions). Avec plusieurs `catch`, on met la **fille avant la mère**.
- `super(message)` : on transmet le message au constructeur de la classe mère. `ReiatsuInsuffisantException` ajoute des **données** (`requis`, `disponible`) que l'appelant peut exploiter.
- `@Serial` + `serialVersionUID` : une exception est « sérialisable » ; sans cette ligne, le compilateur (`-Xlint:all`) te prévient.

---

### Étape 3 — `Combattant`, la classe mère abstraite

#### 📄 `src/main/java/com/bleachsim/modele/Combattant.java`

```java
package com.bleachsim.modele;

import com.bleachsim.exception.CibleInvalideException;
import com.bleachsim.exception.CombatException;
import com.bleachsim.exception.ReiatsuInsuffisantException;
import java.util.Objects;

/**
 * Un combattant générique : il n'existe pas « en vrai », seuls ses types concrets
 * (Shinigami, Hollow...) peuvent être instanciés.
 *
 * <p>La classe fixe l'algorithme d'une attaque ({@link #attaquer}) et laisse chaque type
 * décider uniquement de ce qui varie : le choix de l'attaque ({@link #choisirAttaque}).
 */
public abstract class Combattant {

    private final String nom;
    private final Statistiques stats;
    private int pv;
    private int reiatsu;

    protected Combattant(String nom, Statistiques stats) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du combattant est obligatoire");
        }
        this.nom = nom.strip();
        this.stats = Objects.requireNonNull(stats, "Les statistiques sont obligatoires");
        this.pv = stats.pvMax();
        this.reiatsu = stats.reiatsuMax();
    }

    // ----- Ce qui VARIE selon le type de combattant (méthode « hook »)

    /** Choisit l'attaque à utiliser contre la cible. Doit renvoyer une attaque dont le coût est payable. */
    protected abstract Attaque choisirAttaque(Combattant cible);

    // ----- Ce qui est COMMUN à tous : l'algorithme (Template Method), impossible à redéfinir

    /**
     * Attaque la cible : vérifications, choix de l'attaque, paiement du reiatsu, dégâts.
     *
     * @throws CibleInvalideException si la cible est l'attaquant lui-même ou est déjà K.O.
     * @throws ReiatsuInsuffisantException si l'attaque choisie n'est pas payable
     */
    public final ResultatAttaque attaquer(Combattant cible) throws CombatException {
        verifierQueLAttaqueEstPossible(cible);
        Attaque attaque = choisirAttaque(cible);
        depenserReiatsu(attaque.cout());
        int degatsInfliges = cible.subirDegats(attaque.degats());
        return new ResultatAttaque(this, cible, attaque, degatsInfliges, cible.getPv());
    }

    /**
     * Encaisse des dégâts bruts (réduits par la défense, mais jamais en dessous de 1).
     *
     * @return les PV réellement perdus
     */
    public int subirDegats(int degatsBruts) {
        int degatsReels = Math.max(1, degatsBruts - stats.defense());
        int pvPerdus = Math.min(pv, degatsReels);
        pv -= pvPerdus;
        return pvPerdus;
    }

    public void recupererReiatsu(int quantite) {
        if (quantite < 0) {
            throw new IllegalArgumentException("La quantité de reiatsu ne peut pas être négative : " + quantite);
        }
        reiatsu = Math.min(stats.reiatsuMax(), reiatsu + quantite);
    }

    /** Réservé aux classes filles (protected) : seul un combattant dépense son propre reiatsu. */
    protected final void depenserReiatsu(int quantite) throws ReiatsuInsuffisantException {
        if (quantite > reiatsu) {
            throw new ReiatsuInsuffisantException(nom, quantite, reiatsu);
        }
        reiatsu -= quantite;
    }

    private void verifierQueLAttaqueEstPossible(Combattant cible) throws CibleInvalideException {
        if (estKO()) {
            throw new IllegalStateException(nom + " est K.O. et ne peut plus attaquer");
        }
        Objects.requireNonNull(cible, "La cible est obligatoire");
        if (equals(cible)) {
            throw new CibleInvalideException(nom + " ne peut pas s'attaquer lui-même");
        }
        if (cible.estKO()) {
            throw new CibleInvalideException(cible.getNom() + " est déjà K.O.");
        }
    }

    public boolean estKO() {
        return pv == 0;
    }

    public String getNom() {
        return nom;
    }

    public int getPv() {
        return pv;
    }

    public int getPvMax() {
        return stats.pvMax();
    }

    public int getReiatsu() {
        return reiatsu;
    }

    public int getReiatsuMax() {
        return stats.reiatsuMax();
    }

    public int getForce() {
        return stats.force();
    }

    public int getDefense() {
        return stats.defense();
    }

    public int getVitesse() {
        return stats.vitesse();
    }

    /** Deux combattants sont « le même » s'ils ont le même nom (les PV changent, pas l'identité). */
    @Override
    public final boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (autre == null || getClass() != autre.getClass()) {
            return false;
        }
        return nom.equals(((Combattant) autre).nom);
    }

    @Override
    public final int hashCode() {
        return nom.hashCode();
    }

    @Override
    public String toString() {
        return String.format("%s [%s] PV %d/%d | Reiatsu %d/%d",
                nom, getClass().getSimpleName(), pv, stats.pvMax(), reiatsu, stats.reiatsuMax());
    }
}
```

#### 📄 `src/main/java/com/bleachsim/modele/ResultatAttaque.java`

```java
package com.bleachsim.modele;

import java.util.Objects;

/** Photo d'une attaque réussie : qui a frappé qui, avec quoi, pour combien de PV perdus. */
public record ResultatAttaque(Combattant attaquant, Combattant cible, Attaque attaque,
                              int degatsInfliges, int pvRestants) {

    public ResultatAttaque {
        Objects.requireNonNull(attaquant, "L'attaquant est obligatoire");
        Objects.requireNonNull(cible, "La cible est obligatoire");
        Objects.requireNonNull(attaque, "L'attaque est obligatoire");
    }

    public boolean cibleKO() {
        return pvRestants == 0;
    }

    /** Phrase prête à être affichée dans le journal du combat. */
    public String decrire() {
        String texte = String.format("%s utilise %s sur %s : -%d PV (reste %d)",
                attaquant.getNom(), attaque.nom(), cible.getNom(), degatsInfliges, pvRestants);
        return cibleKO() ? texte + " - K.O. !" : texte;
    }
}
```

**💡 À retenir**

- **`abstract class`** : on ne peut pas faire `new Combattant(...)`. La classe fixe un **contrat** et une **partie du code** ; les filles complètent.
- **Encapsulation** : `pv` et `reiatsu` sont **privés**. On ne peut les modifier **que** par `subirDegats`, `recupererReiatsu`, `depenserReiatsu` : ces méthodes **protègent les règles** (jamais de PV négatifs, jamais plus que le max). `estKO()` est **calculé** à partir des PV.
- **Template Method** : `attaquer` est **`final`** (aucune fille ne peut casser l'algorithme) et délègue **un seul** point variable à la méthode **abstraite protégée** `choisirAttaque`. Écrit **une seule fois**, utilisé par tous : c'est l'anti-copier-coller.
- **`protected`** : visible des classes filles (et du même package), invisible du reste. `depenserReiatsu` est `protected final` : seul un combattant dépense **son propre** reiatsu, et personne ne peut changer ce comportement.
- **`equals` / `hashCode`** : deux combattants sont « le même » s'ils ont le même nom. Le contrat impose de redéfinir **les deux ensemble**. Ils sont `final` pour qu'aucune fille ne casse ce contrat. `getClass()` (et non `instanceof`) garantit la **symétrie** entre types différents.
- `attaquer` déclare `throws CombatException` : elle peut lever `CibleInvalideException` **ou** `ReiatsuInsuffisantException` (ses filles). Les bugs de programmation (attaquant K.O., cible `null`) lèvent des exceptions **non contrôlées**.
- **Ordre des opérations dans `attaquer`** : on vérifie, on choisit, on **paie**, puis on frappe. Si le paiement échoue, **rien** n'a changé (la cible est intacte).

---

### Étape 4 — L'interface `Liberable`

#### 📄 `src/main/java/com/bleachsim/modele/Liberable.java`

```java
package com.bleachsim.modele;

import com.bleachsim.exception.ReiatsuInsuffisantException;

/**
 * Capacité de « libérer » une forme plus puissante (shikai, bankai, resurreccion...).
 *
 * <p>Interface volontairement petite : elle ne décrit qu'une capacité, pas un type de combattant.
 */
public interface Liberable {

    /** Reste-t-il une forme à libérer ? (ne tient pas compte du reiatsu disponible) */
    boolean peutLiberer();

    /**
     * Libère la forme suivante et consomme le reiatsu nécessaire.
     *
     * @throws ReiatsuInsuffisantException si le combattant n'a pas assez de reiatsu
     */
    void liberer() throws ReiatsuInsuffisantException;

    /** Tente une libération sans lever d'exception. @return true si la libération a eu lieu. */
    default boolean essayerLiberer() {
        if (!peutLiberer()) {
            return false;
        }
        try {
            liberer();
            return true;
        } catch (ReiatsuInsuffisantException e) {
            return false;
        }
    }
}
```

**💡 À retenir**

- Une **interface** décrit un **contrat** (ce que l'on sait faire), sans état. Une classe peut en implémenter **plusieurs** — alors qu'elle n'a qu'**une** classe mère.
- La méthode **`default`** `essayerLiberer()` est écrite **une fois** dans l'interface et profite à **toutes** les implémentations : elle s'appuie sur les deux méthodes abstraites. Zéro duplication entre `Shinigami` et `Arrancar`.
- L'interface est **petite et ciblée** (principe de ségrégation des interfaces) : elle ne dit rien sur *ce qu'est* le combattant.

---

### Étape 5 — `Shinigami` et `Capitaine`

#### 📄 `src/main/java/com/bleachsim/modele/Shinigami.java`

```java
package com.bleachsim.modele;

import com.bleachsim.exception.ReiatsuInsuffisantException;
import java.util.Objects;

/** Un Shinigami : il manie un zanpakuto (composition) dont il peut libérer les formes. */
public class Shinigami extends Combattant implements Liberable {

    private final Zanpakuto zanpakuto;
    private EtatZanpakuto etat = EtatZanpakuto.SCELLE;

    public Shinigami(String nom, Statistiques stats, Zanpakuto zanpakuto) {
        super(nom, stats);
        this.zanpakuto = Objects.requireNonNull(zanpakuto, "Le zanpakuto est obligatoire");
    }

    @Override
    protected Attaque choisirAttaque(Combattant cible) {
        int degatsDeBase = getForce() + zanpakuto.puissance();
        return new Attaque("Coup de " + zanpakuto.nom() + " (" + etat + ")", etat.appliquerA(degatsDeBase), 0);
    }

    /** Forme maximale accessible : les classes filles peuvent la modifier (hook). */
    protected EtatZanpakuto getEtatMaximal() {
        return EtatZanpakuto.SHIKAI;
    }

    @Override
    public boolean peutLiberer() {
        return etat.compareTo(getEtatMaximal()) < 0;
    }

    @Override
    public void liberer() throws ReiatsuInsuffisantException {
        if (!peutLiberer()) {
            throw new IllegalStateException(getNom() + " ne peut pas libérer davantage son zanpakuto");
        }
        EtatZanpakuto suivant = etat.suivant();
        depenserReiatsu(suivant.getCoutReiatsu());
        etat = suivant;
    }

    public Zanpakuto getZanpakuto() {
        return zanpakuto;
    }

    public EtatZanpakuto getEtat() {
        return etat;
    }

    @Override
    public String toString() {
        return super.toString() + " | " + zanpakuto.nom() + " : " + etat;
    }
}
```

#### 📄 `src/main/java/com/bleachsim/modele/Capitaine.java`

```java
package com.bleachsim.modele;

/** Un capitaine : un Shinigami plus expérimenté (+10 % de dégâts) qui peut atteindre le bankai. */
public class Capitaine extends Shinigami {

    public Capitaine(String nom, Statistiques stats, Zanpakuto zanpakuto) {
        super(nom, stats, zanpakuto);
    }

    @Override
    protected Attaque choisirAttaque(Combattant cible) {
        Attaque attaqueDeBase = super.choisirAttaque(cible);
        return new Attaque(attaqueDeBase.nom(), attaqueDeBase.degats() * 110 / 100, attaqueDeBase.cout());
    }

    @Override
    protected EtatZanpakuto getEtatMaximal() {
        return EtatZanpakuto.BANKAI;
    }
}
```

**💡 À retenir**

- **Composition** : un Shinigami **possède** un `Zanpakuto` (un attribut), il n'*est* pas un zanpakuto.
- `extends Combattant implements Liberable` : une classe mère **et** une interface.
- **`super(nom, stats)`** en première instruction du constructeur : on appelle le constructeur de la classe mère.
- **`@Override`** : le compilateur vérifie que tu redéfinis bien quelque chose (une faute de frappe devient une erreur au lieu d'un bug silencieux).
- **`Capitaine`** écrit **deux** petites redéfinitions et **aucune formule dupliquée** : `choisirAttaque` appelle `super.choisirAttaque(...)` puis ajoute 10 %, et `getEtatMaximal()` (le « hook » prévu par `Shinigami`) autorise le bankai. `liberer()`, `peutLiberer()`… sont **hérités tels quels** : ils utilisent `getEtatMaximal()`, donc ils s'adaptent **tout seuls** au Capitaine. C'est le **polymorphisme** à l'intérieur même du code hérité.
- `toString` redéfini avec **`super.toString()`** : on complète, on ne réécrit pas.

---

### Étape 6 — `Hollow` et `Arrancar`

#### 📄 `src/main/java/com/bleachsim/modele/Hollow.java`

```java
package com.bleachsim.modele;

/** Un Hollow : il griffe, et lance un Cero dès qu'il a assez de reiatsu. */
public class Hollow extends Combattant {

    private static final int COUT_CERO = 30;

    public Hollow(String nom, Statistiques stats) {
        super(nom, stats);
    }

    @Override
    protected Attaque choisirAttaque(Combattant cible) {
        if (getReiatsu() >= COUT_CERO) {
            return new Attaque("Cero", getForce() * 2, COUT_CERO);
        }
        return new Attaque("Coup de griffes", getForce(), 0);
    }
}
```

#### 📄 `src/main/java/com/bleachsim/modele/Arrancar.java`

```java
package com.bleachsim.modele;

import com.bleachsim.exception.ReiatsuInsuffisantException;

/** Un Arrancar : un Hollow évolué, protégé par le Hierro, capable de libérer sa resurreccion. */
public class Arrancar extends Hollow implements Liberable {

    private static final int COUT_RESURRECCION = 40;

    private boolean resurrectionLiberee;

    public Arrancar(String nom, Statistiques stats) {
        super(nom, stats);
    }

    /** Le Hierro absorbe 30 % des dégâts avant le calcul habituel. */
    @Override
    public int subirDegats(int degatsBruts) {
        return super.subirDegats(degatsBruts * 70 / 100);
    }

    @Override
    protected Attaque choisirAttaque(Combattant cible) {
        Attaque attaqueDeBase = super.choisirAttaque(cible);
        if (!resurrectionLiberee) {
            return attaqueDeBase;
        }
        return new Attaque(attaqueDeBase.nom() + " (Resurreccion)",
                attaqueDeBase.degats() * 3 / 2, attaqueDeBase.cout());
    }

    @Override
    public boolean peutLiberer() {
        return !resurrectionLiberee;
    }

    @Override
    public void liberer() throws ReiatsuInsuffisantException {
        if (!peutLiberer()) {
            throw new IllegalStateException(getNom() + " a déjà libéré sa resurreccion");
        }
        depenserReiatsu(COUT_RESURRECCION);
        resurrectionLiberee = true;
    }

    public boolean isResurrectionLiberee() {
        return resurrectionLiberee;
    }

    @Override
    public String toString() {
        return resurrectionLiberee ? super.toString() + " | Resurreccion" : super.toString();
    }
}
```

**💡 À retenir**

- Même schéma qu'à l'étape 5 : une classe fille **courte**, qui ne définit que **ce qui varie**.
- **`Arrancar` est à la fois un `Hollow` et un `Liberable`** (héritage + interface) : on peut le ranger dans une `List<Combattant>`, un `Hollow`, ou un `Liberable` selon le besoin (*upcasting*, automatique).
- **Hierro** : `subirDegats` est redéfinie, réduit les dégâts **puis délègue** à `super.subirDegats`. La règle « au moins 1 dégât » et « jamais sous 0 PV » n'est **pas dupliquée**.
- Le coût du Cero (`COUT_CERO`) est une **constante** `private static final` : pas de « nombre magique » dans le code.

---

### Étape 7 — `Journal` et `Equipe`

#### 📄 `src/main/java/com/bleachsim/combat/Journal.java`

```java
package com.bleachsim.combat;

/**
 * Où écrire les événements du combat. Le combat ne sait pas si on écrit dans la console,
 * un fichier ou une liste de test : il dépend de cette interface, pas d'une implémentation.
 */
@FunctionalInterface
public interface Journal {

    void ecrire(String message);

    /** Journal qui écrit dans la console. */
    static Journal console() {
        return System.out::println;
    }
}
```

#### 📄 `src/main/java/com/bleachsim/combat/Equipe.java`

```java
package com.bleachsim.combat;

import com.bleachsim.modele.Combattant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Un groupe de combattants qui jouent ensemble. Classe finale : on ne l'étend pas. */
public final class Equipe {

    private final String nom;
    private final List<Combattant> membres = new ArrayList<>();

    /** Commodité : {@code new Equipe("A", ichigo, rukia)}. Délègue au constructeur de référence. */
    public Equipe(String nom, Combattant... combattants) {
        this(nom, List.of(combattants));
    }

    /** Constructeur de référence ; {@code ? extends Combattant} accepte une List&lt;Hollow&gt; comme une List&lt;Shinigami&gt;. */
    public Equipe(String nom, List<? extends Combattant> combattants) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'équipe est obligatoire");
        }
        this.nom = nom.strip();
        for (Combattant combattant : combattants) {
            ajouter(combattant);
        }
    }

    public void ajouter(Combattant combattant) {
        Objects.requireNonNull(combattant, "Le combattant est obligatoire");
        if (membres.contains(combattant)) {
            throw new IllegalArgumentException(combattant.getNom() + " fait déjà partie de l'équipe " + nom);
        }
        membres.add(combattant);
    }

    public boolean contient(Combattant combattant) {
        return membres.contains(combattant);
    }

    public String getNom() {
        return nom;
    }

    /** Copie non modifiable : impossible d'ajouter des membres en contournant {@link #ajouter}. */
    public List<Combattant> getMembres() {
        return List.copyOf(membres);
    }

    public List<Combattant> getSurvivants() {
        return membres.stream().filter(membre -> !membre.estKO()).toList();
    }

    public boolean estVaincue() {
        return getSurvivants().isEmpty();
    }

    public Optional<Combattant> premierSurvivant() {
        return getSurvivants().stream().findFirst();
    }
}
```

**💡 À retenir**

- **`@FunctionalInterface`** : une interface avec **une seule** méthode abstraite peut être implémentée par une **lambda** ou une **référence de méthode** (`System.out::println`). Une méthode **`static`** d'interface (`Journal.console()`) sert de fabrique.
- **Dépendre d'une abstraction** : le combat ne sait pas où il écrit. En test, on lui passe une liste ; en production, la console. C'est le **D** de SOLID (inversion de dépendance).
- **`final class Equipe`** : on ne l'étend pas, ce qui rend sans risque l'appel de `ajouter` depuis le constructeur.
- **Deux constructeurs** (*surcharge*) : le second est le constructeur de référence ; le premier (`Combattant...`, *varargs*) lui **délègue** via **`this(...)`** : aucune logique dupliquée. `List<? extends Combattant>` accepte une `List<Hollow>` comme une `List<Shinigami>` (*joker* de génériques).
- **Copie défensive** : `getMembres()` renvoie `List.copyOf(...)`, une liste **non modifiable**. L'extérieur ne peut pas contourner `ajouter` (donc la règle « pas de doublon »).
- **Streams** : `membres.stream().filter(...).toList()` exprime *quoi* (les survivants) plutôt que *comment* (une boucle). **`Optional`** dit honnêtement « il y a peut-être personne » au lieu de renvoyer `null`.

---

### Étape 8 — `Combat`, l'orchestrateur

#### 📄 `src/main/java/com/bleachsim/combat/Combat.java`

```java
package com.bleachsim.combat;

import com.bleachsim.exception.CombatException;
import com.bleachsim.modele.Combattant;
import com.bleachsim.modele.Liberable;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

/** Orchestre un combat au tour par tour entre deux équipes. */
public class Combat {

    private static final int NB_TOURS_PAR_DEFAUT = 50;
    private static final int REGENERATION_REIATSU = 5;

    private final Equipe equipeA;
    private final Equipe equipeB;
    private final Journal journal;

    public Combat(Equipe equipeA, Equipe equipeB, Journal journal) {
        this.equipeA = Objects.requireNonNull(equipeA, "L'équipe A est obligatoire");
        this.equipeB = Objects.requireNonNull(equipeB, "L'équipe B est obligatoire");
        this.journal = Objects.requireNonNull(journal, "Le journal est obligatoire");
        if (equipeA.getMembres().isEmpty() || equipeB.getMembres().isEmpty()) {
            throw new IllegalArgumentException("Chaque équipe doit avoir au moins un combattant");
        }
    }

    /** Lance le combat avec la limite de tours par défaut. */
    public Optional<Equipe> lancer() {
        return lancer(NB_TOURS_PAR_DEFAUT);
    }

    /**
     * Lance le combat.
     *
     * @param nbToursMax nombre maximal de tours (strictement positif)
     * @return l'équipe victorieuse, ou vide si la limite de tours est atteinte
     */
    public Optional<Equipe> lancer(int nbToursMax) {
        if (nbToursMax <= 0) {
            throw new IllegalArgumentException("Le nombre de tours maximum doit être strictement positif : " + nbToursMax);
        }
        journal.ecrire("=== " + equipeA.getNom() + " VS " + equipeB.getNom() + " ===");
        libererLesFormes();
        for (int tour = 1; tour <= nbToursMax && !combatTermine(); tour++) {
            journal.ecrire("--- Tour " + tour + " ---");
            jouerTour();
        }
        Optional<Equipe> vainqueur = determinerVainqueur();
        journal.ecrire(vainqueur.map(equipe -> "Victoire de " + equipe.getNom() + " !")
                .orElse("Match nul : limite de tours atteinte"));
        return vainqueur;
    }

    /** Tous ceux qui en sont capables libèrent leurs formes avant le premier tour. */
    private void libererLesFormes() {
        for (Combattant combattant : tousLesCombattants()) {
            if (combattant instanceof Liberable liberable) {
                while (liberable.essayerLiberer()) {
                    journal.ecrire(combattant.getNom() + " libère sa puissance !");
                }
            }
        }
    }

    private void jouerTour() {
        for (Combattant combattant : ordreDeJeu()) {
            if (combattant.estKO() || combatTermine()) {
                continue;
            }
            combattant.recupererReiatsu(REGENERATION_REIATSU);
            equipeAdverse(combattant).premierSurvivant()
                    .ifPresent(cible -> attaquer(combattant, cible));
        }
    }

    private void attaquer(Combattant attaquant, Combattant cible) {
        try {
            journal.ecrire(attaquant.attaquer(cible).decrire());
        } catch (CombatException e) {
            journal.ecrire("Action impossible : " + e.getMessage());
        }
    }

    /** Les plus rapides jouent en premier ; à vitesse égale, ordre alphabétique. */
    private List<Combattant> ordreDeJeu() {
        return tousLesCombattants().stream()
                .sorted(Comparator.comparingInt(Combattant::getVitesse).reversed()
                        .thenComparing(Combattant::getNom))
                .toList();
    }

    private List<Combattant> tousLesCombattants() {
        return Stream.concat(equipeA.getMembres().stream(), equipeB.getMembres().stream()).toList();
    }

    private Equipe equipeAdverse(Combattant combattant) {
        return equipeA.contient(combattant) ? equipeB : equipeA;
    }

    private boolean combatTermine() {
        return equipeA.estVaincue() || equipeB.estVaincue();
    }

    private Optional<Equipe> determinerVainqueur() {
        if (equipeB.estVaincue() && !equipeA.estVaincue()) {
            return Optional.of(equipeA);
        }
        if (equipeA.estVaincue() && !equipeB.estVaincue()) {
            return Optional.of(equipeB);
        }
        return Optional.empty();
    }
}
```

**💡 À retenir**

- **Polymorphisme en action** : la ligne `attaquant.attaquer(cible)` ne sait **pas** si l'attaquant est un Shinigami, un Capitaine, un Hollow ou un Arrancar. À l'exécution, Java appelle la **bonne** `choisirAttaque` (*liaison dynamique*). **Ajouter un type de combattant ne change pas une ligne de `Combat`.**
- **`instanceof` avec motif** : `combattant instanceof Liberable liberable` teste **et** convertit (*downcasting* sûr) en une seule expression.
- **Injection de dépendance** : le `Journal` arrive par le constructeur ; `Combat` ne crée jamais lui-même sa sortie.
- **Surcharge** : `lancer()` délègue à `lancer(int)` avec la valeur par défaut : la logique n'existe qu'une fois.
- **Découpage** : `lancer` raconte l'histoire, les méthodes privées (`jouerTour`, `ordreDeJeu`, `libererLesFormes`…) portent chacune **une** idée. Aucune ne dépasse quelques lignes.
- `Comparator.comparingInt(...).reversed().thenComparing(...)` : tri par vitesse décroissante, puis par nom. Le combat est **déterministe** (aucun hasard) : donc **testable**.

---

### Étape 9 — La fabrique et le `Main`

#### 📄 `src/main/java/com/bleachsim/fabrique/Personnages.java`

```java
package com.bleachsim.fabrique;

import com.bleachsim.modele.Arrancar;
import com.bleachsim.modele.Capitaine;
import com.bleachsim.modele.Hollow;
import com.bleachsim.modele.Shinigami;
import com.bleachsim.modele.Statistiques;
import com.bleachsim.modele.Zanpakuto;

/**
 * Fabrique de personnages prêts à combattre (statistiques inventées pour le jeu, pas canoniques).
 * Classe utilitaire : uniquement des méthodes statiques, aucune instance.
 */
public final class Personnages {

    private Personnages() {
        // classe utilitaire : on ne l'instancie jamais
    }

    public static Shinigami ichigo() {
        return new Shinigami("Ichigo Kurosaki", new Statistiques(140, 120, 22, 6, 15),
                new Zanpakuto("Zangetsu", 18));
    }

    public static Shinigami rukia() {
        return new Shinigami("Rukia Kuchiki", new Statistiques(100, 100, 16, 4, 14),
                new Zanpakuto("Sode no Shirayuki", 14));
    }

    public static Capitaine byakuya() {
        return new Capitaine("Byakuya Kuchiki", new Statistiques(120, 130, 20, 7, 16),
                new Zanpakuto("Senbonzakura", 20));
    }

    public static Arrancar grimmjow() {
        return new Arrancar("Grimmjow Jaegerjaquez", new Statistiques(130, 100, 24, 5, 17));
    }

    public static Arrancar ulquiorra() {
        return new Arrancar("Ulquiorra Cifer", new Statistiques(125, 120, 22, 8, 15));
    }

    public static Hollow hollow(int numero) {
        return hollow("Hollow #" + numero);
    }

    public static Hollow hollow(String nom) {
        return new Hollow(nom, new Statistiques(60, 40, 12, 2, 8));
    }
}
```

#### 📄 `src/main/java/com/bleachsim/Main.java`

```java
package com.bleachsim;

import com.bleachsim.combat.Combat;
import com.bleachsim.combat.Equipe;
import com.bleachsim.combat.Journal;
import com.bleachsim.fabrique.Personnages;

/** Point d'entrée : prépare deux équipes et lance le combat. */
public class Main {

    public static void main(String[] args) {
        Equipe soulSociety = new Equipe("Soul Society",
                Personnages.ichigo(), Personnages.rukia(), Personnages.byakuya());
        Equipe huecoMundo = new Equipe("Hueco Mundo",
                Personnages.grimmjow(), Personnages.ulquiorra(), Personnages.hollow(1), Personnages.hollow(2));

        afficher(soulSociety);
        afficher(huecoMundo);
        System.out.println();

        new Combat(soulSociety, huecoMundo, Journal.console()).lancer();
    }

    private static void afficher(Equipe equipe) {
        System.out.println("* " + equipe.getNom());
        equipe.getMembres().forEach(membre -> System.out.println("   - " + membre));
    }
}
```

**💡 À retenir**

- **Classe utilitaire** : `final` + constructeur **privé** + méthodes **`static`** → impossible de l'instancier ou de l'étendre. Ici, c'est une **fabrique** de personnages prêts à l'emploi.
- **Surcharge statique** : `hollow(int)` délègue à `hollow(String)`.
- `Main` ne contient **aucune règle** : il assemble et lance. Toute la logique est dans le modèle, donc **testable**.

---

## 4. Les tests

Les tests sont à **l'image du cahier des charges** : chaque règle (R1…R14) a au moins un test. Ils utilisent **JUnit 6** (`org.junit.jupiter.api`).

**Techniques à repérer**

- `@BeforeEach` : prépare un état neuf **avant chaque** test (les tests sont indépendants).
- `assertThrows(Classe.class, () -> ...)` : vérifie qu'une exception est bien levée.
- `@ParameterizedTest` + `@ValueSource` : le **même** test avec plusieurs valeurs.
- **Classe anonyme** (`CombattantTest`) : pour tester l'algorithme commun sans type concret, on fabrique à la volée un `Combattant` dont la seule attaque est fixée par le test — une **doublure de test**.
- **Lambda comme `Journal`** (`CombatTest`) : `messages::add` écrit dans une liste, que le test peut inspecter.
- **Visibilité *package-private*** : les classes de test n'ont pas de `public` ; placées dans le **même package** que le code testé, elles accèdent aussi à ses membres `protected`.

#### 📄 `src/test/java/com/bleachsim/modele/StatistiquesTest.java`

```java
package com.bleachsim.modele;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class StatistiquesTest {

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -50})
    void refuseDesPvMaxNonPositifs(int pvMax) {
        assertThrows(IllegalArgumentException.class, () -> new Statistiques(pvMax, 10, 10, 10, 10));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -10})
    void refuseDesStatistiquesNegatives(int valeur) {
        assertThrows(IllegalArgumentException.class, () -> new Statistiques(100, valeur, 10, 10, 10));
        assertThrows(IllegalArgumentException.class, () -> new Statistiques(100, 10, valeur, 10, 10));
        assertThrows(IllegalArgumentException.class, () -> new Statistiques(100, 10, 10, valeur, 10));
        assertThrows(IllegalArgumentException.class, () -> new Statistiques(100, 10, 10, 10, valeur));
    }
}
```

#### 📄 `src/test/java/com/bleachsim/modele/EtatZanpakutoTest.java`

```java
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
}
```

#### 📄 `src/test/java/com/bleachsim/modele/CombattantTest.java`

```java
package com.bleachsim.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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
    @DisplayName("une attaque inflige (dégâts - défense) et consomme du reiatsu")
    void attaquerAppliqueLesDegatsEtLeCout() throws CombatException {
        ResultatAttaque resultat = attaquant.attaquer(cible);

        assertEquals(17, resultat.degatsInfliges());       // 20 - 3 de défense
        assertEquals(83, cible.getPv());
        assertEquals(83, resultat.pvRestants());
        assertEquals(40, attaquant.getReiatsu());          // 50 - 10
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
    void deuxCombattantsDeMemeNomSontLeMemeCombattant() {
        assertEquals(combattant("Ichigo", 1, 0), combattant("Ichigo", 99, 5));
        assertEquals(combattant("Ichigo", 1, 0).hashCode(), combattant("Ichigo", 1, 0).hashCode());
        assertNotEquals(combattant("Ichigo", 1, 0), combattant("Rukia", 1, 0));
    }
}
```

#### 📄 `src/test/java/com/bleachsim/modele/ShinigamiTest.java`

```java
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
        assertEquals(20, shinigami.attaquer(sacDeFrappe).degatsInfliges());   // (10 + 10) x 100 %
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
    }
}
```

#### 📄 `src/test/java/com/bleachsim/modele/HollowTest.java`

```java
package com.bleachsim.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bleachsim.exception.CombatException;
import org.junit.jupiter.api.Test;

class HollowTest {

    private static final Statistiques STATS = new Statistiques(100, 40, 12, 0, 10);
    private static final Statistiques STATS_SAC = new Statistiques(10_000, 0, 1, 0, 1);

    @Test
    void lanceUnCeroTantQuIlADuReiatsuPuisGriffe() throws CombatException {
        Hollow hollow = new Hollow("Hollow", STATS);
        Hollow cible = new Hollow("Cible", STATS_SAC);

        ResultatAttaque premiere = hollow.attaquer(cible);
        assertEquals("Cero", premiere.attaque().nom());
        assertEquals(24, premiere.degatsInfliges());          // force x 2
        assertEquals(10, hollow.getReiatsu());                // 40 - 30

        ResultatAttaque seconde = hollow.attaquer(cible);
        assertEquals("Coup de griffes", seconde.attaque().nom());
        assertEquals(12, seconde.degatsInfliges());           // plus assez de reiatsu : simple griffure
    }

    @Test
    void leHierroDUnArrancarReduitLesDegatsDe30Pourcent() {
        Arrancar arrancar = new Arrancar("Grimmjow", new Statistiques(100, 100, 12, 0, 10));
        assertEquals(70, arrancar.subirDegats(100));
    }

    @Test
    void laResurreccionRenforceLesAttaques() throws CombatException {
        Arrancar arrancar = new Arrancar("Ulquiorra", new Statistiques(100, 100, 12, 0, 10));
        Hollow cible = new Hollow("Cible", STATS_SAC);

        assertTrue(arrancar.peutLiberer());
        arrancar.liberer();

        assertFalse(arrancar.peutLiberer());
        assertEquals(60, arrancar.getReiatsu());                       // 100 - 40
        ResultatAttaque resultat = arrancar.attaquer(cible);
        assertEquals(36, resultat.degatsInfliges());                   // Cero 12 x 2 = 24, puis x 1,5
        assertTrue(resultat.attaque().nom().contains("Resurreccion"));
    }

    @Test
    void unArrancarEstAussiUnHollowEtUnLiberable() {
        Combattant combattant = new Arrancar("Test", STATS);           // upcasting implicite
        assertTrue(combattant instanceof Hollow);
        assertTrue(combattant instanceof Liberable);
    }
}
```

#### 📄 `src/test/java/com/bleachsim/combat/EquipeTest.java`

```java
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
    }

    @Test
    void premierSurvivantIgnoreLesCombattantsKO() {
        Hollow ko = hollow("KO");
        Hollow vivant = hollow("Vivant");
        Equipe equipe = new Equipe("A", ko, vivant);
        ko.subirDegats(1_000);

        Combattant survivant = equipe.premierSurvivant().orElseThrow();
        assertEquals("Vivant", survivant.getNom());
        assertEquals(1, equipe.getSurvivants().size());
    }
}
```

#### 📄 `src/test/java/com/bleachsim/combat/CombatTest.java`

```java
package com.bleachsim.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
    void ilYAMatchNulQuandLaLimiteDeToursEstAtteinte() {
        Equipe a = new Equipe("A", hollow("A1", 1_000, 1, 10));
        Equipe b = new Equipe("B", hollow("B1", 1_000, 1, 10));

        assertTrue(new Combat(a, b, journal).lancer(3).isEmpty());   // surcharge : limite de 3 tours
        assertEquals("Match nul : limite de tours atteinte", messages.getLast());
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
        assertTrue(messages.contains("Ichigo libère sa puissance !"));
    }

    @Test
    void uneEquipeVideEstRefusee() {
        Equipe vide = new Equipe("Vide");
        Equipe equipe = new Equipe("A", hollow("A1", 10, 1, 1));

        assertThrows(IllegalArgumentException.class, () -> new Combat(vide, equipe, journal));
    }
}
```

Lance-les avec `mvn test` : tu dois obtenir **38 tests verts**.

---

## 5. Résultat de l'exécution

Avec les statistiques de `Personnages`, `Main` produit **exactement** ceci (le combat est déterministe). Si ta sortie diffère, compare tes formules aux règles R3 à R9 du guide.

```text
* Soul Society
   - Ichigo Kurosaki [Shinigami] PV 140/140 | Reiatsu 120/120 | Zangetsu : SCELLE
   - Rukia Kuchiki [Shinigami] PV 100/100 | Reiatsu 100/100 | Sode no Shirayuki : SCELLE
   - Byakuya Kuchiki [Capitaine] PV 120/120 | Reiatsu 130/130 | Senbonzakura : SCELLE
* Hueco Mundo
   - Grimmjow Jaegerjaquez [Arrancar] PV 130/130 | Reiatsu 100/100
   - Ulquiorra Cifer [Arrancar] PV 125/125 | Reiatsu 120/120
   - Hollow #1 [Hollow] PV 60/60 | Reiatsu 40/40
   - Hollow #2 [Hollow] PV 60/60 | Reiatsu 40/40

=== Soul Society VS Hueco Mundo ===
Ichigo Kurosaki libère sa puissance !
Rukia Kuchiki libère sa puissance !
Byakuya Kuchiki libère sa puissance !
Byakuya Kuchiki libère sa puissance !
Grimmjow Jaegerjaquez libère sa puissance !
Ulquiorra Cifer libère sa puissance !
--- Tour 1 ---
Grimmjow Jaegerjaquez utilise Cero (Resurreccion) sur Ichigo Kurosaki : -66 PV (reste 74)
Byakuya Kuchiki utilise Coup de Senbonzakura (BANKAI) sur Grimmjow Jaegerjaquez : -72 PV (reste 58)
Ichigo Kurosaki utilise Coup de Zangetsu (SHIKAI) sur Grimmjow Jaegerjaquez : -37 PV (reste 21)
Ulquiorra Cifer utilise Cero (Resurreccion) sur Ichigo Kurosaki : -60 PV (reste 14)
Rukia Kuchiki utilise Coup de Sode no Shirayuki (SHIKAI) sur Grimmjow Jaegerjaquez : -21 PV (reste 0) - K.O. !
Hollow #1 utilise Cero sur Ichigo Kurosaki : -14 PV (reste 0) - K.O. !
Hollow #2 utilise Cero sur Rukia Kuchiki : -20 PV (reste 80)
--- Tour 2 ---
Byakuya Kuchiki utilise Coup de Senbonzakura (BANKAI) sur Ulquiorra Cifer : -69 PV (reste 56)
Ulquiorra Cifer utilise Cero (Resurreccion) sur Rukia Kuchiki : -62 PV (reste 18)
Rukia Kuchiki utilise Coup de Sode no Shirayuki (SHIKAI) sur Ulquiorra Cifer : -23 PV (reste 33)
Hollow #1 utilise Coup de griffes sur Rukia Kuchiki : -8 PV (reste 10)
Hollow #2 utilise Coup de griffes sur Rukia Kuchiki : -8 PV (reste 2)
--- Tour 3 ---
Byakuya Kuchiki utilise Coup de Senbonzakura (BANKAI) sur Ulquiorra Cifer : -33 PV (reste 0) - K.O. !
Rukia Kuchiki utilise Coup de Sode no Shirayuki (SHIKAI) sur Hollow #1 : -43 PV (reste 17)
Hollow #1 utilise Coup de griffes sur Rukia Kuchiki : -2 PV (reste 0) - K.O. !
Hollow #2 utilise Coup de griffes sur Byakuya Kuchiki : -5 PV (reste 115)
--- Tour 4 ---
Byakuya Kuchiki utilise Coup de Senbonzakura (BANKAI) sur Hollow #1 : -17 PV (reste 0) - K.O. !
Hollow #2 utilise Coup de griffes sur Byakuya Kuchiki : -5 PV (reste 110)
--- Tour 5 ---
Byakuya Kuchiki utilise Coup de Senbonzakura (BANKAI) sur Hollow #2 : -60 PV (reste 0) - K.O. !
Victoire de Soul Society !
```

---

## 6. Corrigés des bonus

### Bonus 1 — Ajouter un `Quincy` **sans modifier aucune classe existante** (principe ouvert/fermé)

#### 📄 `src/main/java/com/bleachsim/modele/Quincy.java`

```java
package com.bleachsim.modele;

/**
 * Un Quincy : il tire des flèches spirituelles tant qu'il a du reiatsu.
 *
 * <p>Nouveau type de combattant ajouté SANS modifier Combattant, Equipe ni Combat
 * (principe ouvert/fermé : ouvert à l'extension, fermé à la modification).
 */
public class Quincy extends Combattant {

    private static final int COUT_FLECHE = 8;

    public Quincy(String nom, Statistiques stats) {
        super(nom, stats);
    }

    @Override
    protected Attaque choisirAttaque(Combattant cible) {
        if (getReiatsu() >= COUT_FLECHE) {
            return new Attaque("Fleche spirituelle", getForce() + 10, COUT_FLECHE);
        }
        return new Attaque("Tir a l'arc simple", getForce() / 2, 0);
    }
}
```

Il suffit de le mettre dans une équipe : `Combat` ne change pas.

```java
Quincy uryu = new Quincy("Uryu Ishida", new Statistiques(110, 90, 18, 4, 13));
Equipe alliance = new Equipe("Alliance", uryu, Personnages.rukia());
Equipe hollows = new Equipe("Hollows", Personnages.hollow(1), Personnages.hollow(2), Personnages.hollow(3));

new Combat(alliance, hollows, Journal.console()).lancer();
```

> 🔎 **Preuve par le test** : `git status` ne doit lister **que** `Quincy.java` comme nouveau fichier. Si tu as dû modifier `Combattant`, `Equipe` ou `Combat`, ta conception n'était pas assez ouverte.

### Bonus 2 — Une classe **générique** : `Registre<T extends Combattant>`

#### 📄 `src/main/java/com/bleachsim/combat/Registre.java`

```java
package com.bleachsim.combat;

import com.bleachsim.modele.Combattant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Registre générique : un Registre&lt;Hollow&gt; ne peut contenir que des Hollow (vérifié à la compilation),
 * et n'a besoin d'aucun cast pour en ressortir un.
 */
public class Registre<T extends Combattant> {

    private final Map<String, T> parNom = new LinkedHashMap<>();

    public void enregistrer(T combattant) {
        parNom.put(combattant.getNom(), combattant);
    }

    public Optional<T> trouver(String nom) {
        return Optional.ofNullable(parNom.get(nom));
    }

    public List<T> filtrer(Predicate<? super T> critere) {
        return parNom.values().stream().filter(critere).toList();
    }
}
```

```java
Registre<Hollow> bestiaire = new Registre<>();
bestiaire.enregistrer(Personnages.hollow(7));

Hollow h = bestiaire.trouver("Hollow #7").orElseThrow();       // aucun cast nécessaire
// bestiaire.enregistrer(Personnages.ichigo());                 // ✘ ne compile pas : Ichigo n'est pas un Hollow
List<Hollow> blesses = bestiaire.filtrer(c -> c.getPv() < 100);
```

- `T extends Combattant` : **borne** du paramètre de type (on peut appeler `getNom()` sur un `T`).
- Le **compilateur** interdit de mélanger les types : l'erreur est détectée à la compilation, pas à l'exécution.
- `Predicate<? super T>` : un critère écrit pour un `Combattant` marche aussi pour un `Hollow` (règle *PECS* : *Producer Extends, Consumer Super*).

### Bonus 3 — Un type **scellé** (`sealed`) et un `switch` à motifs

#### 📄 `src/main/java/com/bleachsim/combat/Issue.java`

```java
package com.bleachsim.combat;

import java.util.Optional;

/** Issue d'un combat : soit une victoire, soit un match nul. Aucune autre possibilité (sealed). */
public sealed interface Issue {

    record Victoire(Equipe vainqueur) implements Issue { }

    record MatchNul() implements Issue { }

    static Issue depuis(Optional<Equipe> vainqueur) {
        return vainqueur.<Issue>map(Victoire::new).orElseGet(MatchNul::new);
    }
}
```

```java
Issue issue = Issue.depuis(new Combat(alliance, hollows, Journal.console()).lancer());

String message = switch (issue) {
    case Issue.Victoire(Equipe vainqueur) -> "Victoire de " + vainqueur.getNom();
    case Issue.MatchNul n -> "Match nul";          // en Java 22+, tu peux écrire « Issue.MatchNul _ »
};
```

- `sealed interface` : la liste des cas est **fermée** ; le `switch` n'a **pas besoin de `default`** et le compilateur vérifie qu'aucun cas n'est oublié.
- Les `record` imbriqués (`Victoire`, `MatchNul`) sont des **classes imbriquées statiques**.
- `Issue.Victoire(Equipe vainqueur)` est un **motif de record** : il déconstruit l'objet directement.

### Bonus 4 — Classe anonyme, lambda, référence de méthode : trois écritures d'un même `Comparator`

```java
// 1) classe anonyme : on crée « à la volée » une classe qui implémente l'interface
Comparator<Combattant> anonyme = new Comparator<>() {
    @Override
    public int compare(Combattant x, Combattant y) {
        return Integer.compare(y.getPv(), x.getPv());
    }
};

// 2) lambda : même chose, sans cérémonie
Comparator<Combattant> lambda = (x, y) -> Integer.compare(y.getPv(), x.getPv());

// 3) référence de méthode + comparateur prêt à l'emploi
Comparator<Combattant> reference = Comparator.comparingInt(Combattant::getPv).reversed();
```

Les trois trient les combattants du plus en forme au plus blessé. Préfère la 3ᵉ ; comprends la 1ʳᵉ (tu la croiseras dans du code plus ancien).

### Bonus 5 et suivants — pistes (sans corrigé, à toi de jouer)

- **Hasard injecté** : un coup critique (×2) avec une interface `Hasard` ; en test, une implémentation « truquée » rend le combat déterministe.
- **`JournalFichier`** : une seconde implémentation de `Journal` qui écrit dans un fichier (`java.nio.file.Files`). Aucune autre classe ne doit changer.
- **`Builder`** pour `Statistiques` ou pour un combattant (nombreux paramètres, valeurs par défaut).
- **Classe imbriquée** `Combat.Bilan` (record : vainqueur, nombre de tours, total de dégâts).
- **Menu console** (`Scanner`) pour composer les équipes.
- Remplacer `Optional<Equipe>` par `Issue` partout (bonus 3) et adapter les tests.

---

## 7. Bilan : notions, DRY, SOLID, décisions de conception

### 7.1 Où chaque notion de POO apparaît

| Notion | Où la voir |
|---|---|
| Classe, objet, instanciation | `Equipe`, `Combat` ; les `new Shinigami(...)` de `Personnages` |
| Attributs, méthodes, `this` | partout |
| **Encapsulation** | `Combattant` (`pv`, `reiatsu` privés) ; `Equipe.getMembres()` = copie |
| **Constructeurs**, surcharge, `this(...)`, `super(...)` | `Equipe` (2 constructeurs) ; `Shinigami` → `super(...)` |
| **Surcharge** de méthodes | `Combat.lancer()` / `lancer(int)` ; `Personnages.hollow(int)` / `hollow(String)` |
| Membres **`static`**, constantes, classe utilitaire | `Personnages`, `COUT_CERO`, `Journal.console()` |
| **`final`** (classe, méthode, attribut) | `Equipe` ; `attaquer`, `equals`, `hashCode` ; champs `nom`, `stats`… |
| Visibilité **public / protected / private / package-private** | `choisirAttaque` (protected), champs (private), classes de test (package-private) |
| **Héritage** (mère/fille, multi-niveaux) | `Combattant` → `Shinigami` → `Capitaine` ; `Combattant` → `Hollow` → `Arrancar` |
| **Classe abstraite**, méthode abstraite | `Combattant.choisirAttaque` |
| **Redéfinition** `@Override`, `super.méthode()` | `Capitaine.choisirAttaque`, `Arrancar.subirDegats`, `toString` |
| **Polymorphisme d'inclusion** (exécution) | `Combat` appelle `attaquer` sans connaître le type ; `getEtatMaximal()` |
| Polymorphisme **ad hoc** (surcharge) | voir *Surcharge* |
| Polymorphisme **paramétrique** (génériques) | `Registre<T>` (bonus) ; `Optional<Equipe>`, `List<? extends Combattant>` |
| *Upcasting* / *downcasting*, `instanceof` | `Combat.libererLesFormes` ; tests (`Combattant c = new Arrancar(...)`) |
| **Interface** (`default`, `static`, plusieurs) | `Liberable`, `Journal` ; `Arrancar` = `Hollow` + `Liberable` |
| Classe abstraite **vs** interface | `Combattant` (identité) vs `Liberable` (capacité) |
| **Composition**, agrégation, dépendance | `Shinigami`–`Zanpakuto` ; `Equipe`–`Combattant` ; `Combat`–`Journal` |
| **Enum** avec champs et méthodes | `EtatZanpakuto` |
| **Record**, immuabilité | `Statistiques`, `Zanpakuto`, `Attaque`, `ResultatAttaque` |
| **Exceptions** (contrôlées / non, hiérarchie) | package `exception` ; `IllegalStateException` |
| Méthodes de **`Object`** | `equals`, `hashCode`, `toString` de `Combattant` |
| **Classes anonymes, lambdas**, interfaces fonctionnelles | tests (`CombattantTest`), `Journal`, bonus 4 |
| **Classes imbriquées**, types scellés | `Issue.Victoire` (bonus 3) |
| Collections, `Optional`, streams, varargs | `Equipe`, `Combat` |
| **Packages** | `modele`, `exception`, `combat`, `fabrique` |

### 7.2 Où la duplication a été évitée (DRY)

| Risque de copier-coller | Comment on l'a évité |
|---|---|
| La séquence « vérifier → choisir → payer → frapper » dans 4 types de combattants | écrite **une fois** dans `Combattant.attaquer` (Template Method) |
| `liberer()` / `peutLiberer()` pour Shinigami **et** Capitaine | écrites **une fois** dans `Shinigami` ; `Capitaine` ne change que `getEtatMaximal()` |
| `essayerLiberer()` pour Shinigami **et** Arrancar | méthode `default` **de l'interface** |
| La formule de dégâts du Shinigami dans le Capitaine | `super.choisirAttaque(...)` |
| La règle « au moins 1 dégât / jamais sous 0 PV » dans l'Arrancar | `super.subirDegats(...)` |
| Les validations répétées partout | constructeurs **compacts** des records (au seul endroit où l'objet naît) |
| Deux constructeurs d'`Equipe` | l'un **délègue** à l'autre (`this(...)`) |
| `lancer()` / `lancer(int)` | l'un **délègue** à l'autre |

### 7.3 Les principes SOLID, vérifiés

- **S** — *une seule raison de changer* : `Combattant` (règles d'un combattant), `Equipe` (gestion d'un groupe), `Combat` (déroulement), `Personnages` (fabrication), `Main` (assemblage). Chacune se décrit en **une phrase**.
- **O** — *ouvert à l'extension, fermé à la modification* : ajouter un `Quincy` = **un** fichier (bonus 1).
- **L** — *substitution* : un `Capitaine` peut être utilisé **partout** où un `Shinigami` est attendu ; un `Arrancar` partout où l'on attend un `Hollow`. Les filles ne cassent pas les promesses de la mère.
- **I** — *interfaces petites* : `Liberable` (3 méthodes) et `Journal` (1 méthode).
- **D** — *dépendre d'abstractions* : `Combat` dépend de `Journal`, pas de `System.out`.

### 7.4 Décisions de conception expliquées (et alternatives)

| Décision | Pourquoi | Alternative |
|---|---|---|
| **Template Method** (`attaquer` final + `choisirAttaque` abstraite) | une seule variation → un seul point d'extension | **Strategy** (composition) : un combattant *possède* un objet `StrategieAttaque` interchangeable. Plus souple (changer de stratégie en cours de combat), plus de classes. À choisir quand le comportement doit **changer à l'exécution**. |
| `equals` basé sur le **nom** | le nom identifie un combattant ; les PV changent mais pas l'identité | un identifiant généré (`UUID`) |
| Exceptions **contrôlées** pour les règles du jeu | l'appelant peut réagir | tout en non contrôlé (choix courant dans les frameworks modernes) — à discuter ! |
| **Entiers** pour les pourcentages | pas d'erreur d'arrondi flottant | `double` + arrondi explicite |
| `Equipe` **`final`** | appel sûr de `ajouter` dans le constructeur | classe non finale + `ajouter` final |
| `estKO()` **calculé** | pas de donnée redondante | champ booléen à synchroniser (source de bugs) |
| Noms en **français** | se concentrer sur les concepts | en entreprise, le code est généralement écrit en **anglais** : habitue-toi à le lire |

### 7.5 Erreurs fréquentes (à te reprocher gentiment)

- ❌ Un `switch` ou une chaîne de `if (x instanceof …)` pour calculer les dégâts selon le type → c'est le travail du **polymorphisme**.
- ❌ Des attributs `public` ou des *setters* pour tout (`setPv(...)`) → l'objet ne protège plus ses règles.
- ❌ Hériter **uniquement** pour réutiliser du code, sans relation « est-un » → utilise la composition.
- ❌ `System.out.println` dans le modèle → impossible à tester, impossible à rediriger.
- ❌ Des « nombres magiques » (`30`, `40`) sans nom → constantes `static final`.
- ❌ `null` partout → `Optional`, `requireNonNull`.
- ❌ Oublier `@Override` → une faute de frappe devient un nouveau (et inutile) nom de méthode.

---

## 8. Pour aller plus loin

- Lis le code de ta solution **à voix haute**, comme si tu l'expliquais à quelqu'un : tout passage où tu hésites est un endroit à simplifier.
- Passe **SonarQube for IDE** et **Checkstyle** sur le projet, et regarde chaque remarque.
- Essaie d'écrire l'**alternative Strategy** (tableau 7.4) dans une branche Git (`git switch -c strategy`) et compare les deux conceptions.
- Prochaine étape naturelle : **persister** les combats (fichier JSON, puis base de données) et en faire une **API web** (Spring Boot) — tout ce que tu as appris ici s'y applique.

🎉 Bravo : si tu as fini le projet, tu as pratiqué **toutes** les grandes notions de la programmation orientée objet.
