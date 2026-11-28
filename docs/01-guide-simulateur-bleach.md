# ⚔️ 01 — Simulateur de combat Bleach · Projet POO Java

## Version **GUIDE** (sans correction)

> 📁 Série : `00-installation-et-outils.md` (outils, versions, plugins, création du projet) · **`01-guide-simulateur-bleach.md` (ce fichier)** · `02-correction-simulateur-bleach.md` (⚠️ à n'ouvrir **qu'après** avoir essayé).

⏱️ **Durée estimée** : 8 à 10 heures (2 à 4 jours) · 🎓 **Prérequis** : les bases de Java (voir le [mémo](#7-mémo)) · ☕ Java 25 · Maven · JUnit

## 🧭 Par où commencer ? (à lire en premier)

Le TP **ne commence pas** avec le cahier des charges (partie 1.1) : c'est un **document de référence**, comme les règles d'un jeu de société. On les **consulte** au besoin, on ne les « fait » pas, et il n'y a **rien à apprendre par cœur**.

| Quand | Ce que tu fais | Durée | Où |
|-------|----------------|-------|----|
| **Maintenant** | Lire l'idée du projet, le résumé en 4 phrases et l'exemple de résultat | 10 min | parties 1 et 1.2 |
| **Ensuite** | **Phase 1 — Réflexion** : répondre aux exercices A à F, par écrit, dans `docs/reflexion.md` (ou sur papier). **C'est le vrai début du travail**, sans écrire de code | 45 min | partie 2 |
| **Puis** | **Étape 1** : tes premières lignes de code (4 petites classes) | 45 min | partie 4, Étape 1 |
| **Après** | Étapes 2 à 9, une par une. À chaque étape, le guide te dit **quelles règles R relire** | le reste | partie 4 |

> 💡 Si tu bloques sur un exercice de réflexion, c'est normal : réponds au mieux, puis passe à l'étape 1. Tu corrigeras ta réflexion au fil du code.

## Sommaire

0. [Comment utiliser ce guide](#0-comment-utiliser-ce-guide)
1. [Le projet en bref](#1-le-projet-en-bref) — cahier des charges, résultat attendu, carte des notions
2. [🧠 Phase 1 — Réflexion](#phase-1)
3. [🛠️ Phase 2 — Mise en place](#phase-2)
4. [🧱 Phase 3 — Réalisation, étape par étape](#phase-3)
5. [✅ Phase 4 — Revue finale](#phase-4)
6. [🚀 Phase 5 — Bonus](#phase-5)
7. [📒 Mémo](#7-mémo) — bases de Java, API utiles, JUnit

---

## 0. Comment utiliser ce guide

1. **Réfléchis avant de coder.** La phase 1 se fait sur papier (ou dans `docs/reflexion.md`). Elle rend le code **plus court et plus simple**.
2. **Une étape = un cycle** : lire le cours express → répondre aux questions → écrire le code → écrire les tests → `mvn test` → `git commit`.
3. **Les 💡 indices sont progressifs** : ouvre-les un par un, **seulement** si tu bloques depuis environ 15 minutes.
4. **Les signatures données sont un contrat** (les « fonctions que tu dois écrire et utiliser »). Ce qu'il y a **dedans**, c'est à toi de le trouver.
5. **La correction sert à comparer**, pas à copier. Ouvre-la après avoir terminé une étape.
6. **Légende** : 🎯 objectif · 📚 cours express · 🧰 outils Java à connaître · ✍️ à écrire · ❓ questions · ✅ validation · 💡 indices · ⚠️ pièges.

---

## 1. Le projet en bref

Tu vas coder un **simulateur de combat au tour par tour** dans l'univers de *Bleach* : des équipes de **Shinigami**, de **Hollows** et d'**Arrancars** s'affrontent. Chacun a sa **façon d'attaquer**, et pourtant la boucle de combat ne sait jamais à qui elle a affaire. Objectif de qualité : **aucune ligne dupliquée**.

> ℹ️ Les noms viennent de l'univers de *Bleach* ; les **statistiques et les règles sont inventées** pour le jeu (elles ne sont pas canoniques).

### 1.1 Cahier des charges (règles R1 à R14)

> 📌 **Ce n'est pas une partie à faire maintenant.** Lis seulement le résumé ci-dessous. Les règles détaillées servent de **référence** : à chaque étape, le guide t'indique celles à relire (« Règles à relire »).

**En 4 phrases**
1. Des **combattants** (Shinigami, Capitaine, Hollow, Arrancar) ont des PV, du *reiatsu* (une énergie), une force, une défense et une vitesse.
2. Chacun **attaque à sa façon** : le Shinigami avec son zanpakuto, le Hollow avec ses griffes ou un Cero…
3. Deux **équipes** s'affrontent **tour par tour**, les plus rapides d'abord, jusqu'à ce qu'une équipe n'ait plus de survivant.
4. Un **journal** raconte le combat.

Le combat est **déterministe** (aucun hasard) : avec les mêmes règles, tu dois obtenir **exactement** la même sortie que l'exemple du paragraphe 1.2.

#### Les règles, une par une

**R1 — Statistiques** *(étape 1)*
- `pvMax` > 0 ; `reiatsuMax`, `force`, `defense`, `vitesse` ≥ 0.
- Sinon : `IllegalArgumentException`.

**R2 — Le combattant** *(étape 3)*
- Nom obligatoire (non vide, espaces de début et de fin retirés).
- Il démarre avec ses **PV et son reiatsu au maximum**.
- Deux combattants sont « le même » s'ils ont le **même nom** et la **même classe**.

**R3 — Attaquer** *(étape 3)* — la séquence est **identique pour tous** les types de combattants :
1. **Vérifier** : l'attaquant n'est pas K.O. (sinon `IllegalStateException`) ; la cible n'est pas `null`, n'est pas l'attaquant lui-même et n'est pas K.O. (sinon `CibleInvalideException`).
2. **Choisir l'attaque** : cette étape dépend du type de combattant.
3. **Payer** le coût en reiatsu (sinon `ReiatsuInsuffisantException`, et **rien ne change**).
4. La cible **subit** les dégâts.
5. **Renvoyer** un `ResultatAttaque` : attaquant, cible, attaque, PV perdus par la cible, PV restants de la cible.

**R4 — Dégâts subis** *(étape 3)*
- `dégâts réels = max(1, dégâts bruts − défense)`.
- La cible perd `min(PV actuels, dégâts réels)`.
- La méthode renvoie les **PV réellement perdus**.

**R5 — Reiatsu** *(étape 3)*
- `recupererReiatsu(q)` ajoute `q` (≥ 0, sinon `IllegalArgumentException`), sans dépasser le maximum.

**R6 — Shinigami** *(étape 5)*
- Il possède un **zanpakuto** (nom + puissance ≥ 0) et une **forme** :

| Forme | Dégâts | Coût pour la libérer |
|-------|-------:|---------------------:|
| `SCELLE` | × 100 % | 0 |
| `SHIKAI` | × 150 % | 20 |
| `BANKAI` | × 250 % | 50 |

- Son attaque s'appelle `"Coup de <zanpakuto> (<FORME>)"`, coûte 0, et inflige : forme appliquée à `(force + puissance du zanpakuto)`.
- Un Shinigami ordinaire peut libérer **jusqu'au SHIKAI**.
- Libérer une forme coûte le coût de **la forme atteinte** ; si le reiatsu ne suffit pas, ça échoue **sans rien changer**.

**R7 — Capitaine** *(étape 5)*
- C'est un Shinigami qui peut aller **jusqu'au BANKAI**.
- Ses dégâts sont augmentés de 10 % (`dégâts × 110 / 100`).

**R8 — Hollow** *(étape 6)*
- Reiatsu ≥ 30 → `"Cero"` : dégâts = `force × 2`, coût 30.
- Sinon → `"Coup de griffes"` : dégâts = `force`, coût 0.

**R9 — Arrancar** *(étape 6)*
- C'est un Hollow.
- **Hierro** : les dégâts bruts qu'il reçoit sont d'abord multipliés par 70 % (`bruts × 70 / 100`), puis la règle R4 s'applique.
- **Resurreccion** : une seule fois, coût 40. Ensuite ses attaques ont `dégâts × 3 / 2` et leur nom se termine par `" (Resurreccion)"`.

**R10 — Libérable** *(étapes 4 à 6)* — la capacité commune au Shinigami et à l'Arrancar :
- `peutLiberer()` : reste-t-il une forme à libérer ?
- `liberer()` : `ReiatsuInsuffisantException` si pas assez de reiatsu ; `IllegalStateException` s'il n'y a plus rien à libérer.
- `essayerLiberer()` : ne lève **aucune exception** et dit si la libération a eu lieu.

**R11 — Équipe** *(étape 7)*
- Nom obligatoire ; **pas deux membres identiques** (`IllegalArgumentException`).
- La liste des membres exposée est **en lecture seule**.
- On peut obtenir les survivants, savoir si l'équipe est vaincue (tous K.O.), et obtenir son premier survivant (qui peut ne pas exister).

**R12 — Combat** *(étape 8)* — deux équipes **non vides** (sinon `IllegalArgumentException`) et un journal :
- **Avant le tour 1** : tout ce qui est libérable libère **tout ce qu'il peut**.
- **À chaque tour** : les combattants **vivants** jouent par **vitesse décroissante** (à égalité : ordre alphabétique des noms). Chacun **récupère 5 reiatsu**, puis attaque le **premier survivant** de l'équipe adverse. Un combattant devenu K.O. ne joue pas.
- **Fin** : une équipe est vaincue, ou la limite de tours est atteinte (50 par défaut, modifiable, strictement positive) → **match nul**.
- Le combat renvoie l'équipe gagnante (ou « rien »).

**R13 — Journal** *(étape 7)*
- Une interface à **une seule méthode** `ecrire(String)`, avec un moyen d'obtenir un journal qui écrit dans la console.
- Le combat ne connaît que cette interface.

**R14 — Messages du journal** *(étapes 3 et 8)* — format exact :
- `=== A VS B ===`
- `<nom> libère sa puissance !`
- `--- Tour n ---`
- `<attaquant> utilise <attaque> sur <cible> : -<dégâts> PV (reste <pv>)`, suivi de `" - K.O. !"` si la cible tombe
- `Victoire de <équipe> !`
- `Match nul : limite de tours atteinte`

### 1.2 Résultat attendu (extrait)

Avec les personnages du tableau de l'étape 9, la fin de `Main` doit afficher **exactement** :

```text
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
...
--- Tour 5 ---
Byakuya Kuchiki utilise Coup de Senbonzakura (BANKAI) sur Hollow #2 : -60 PV (reste 0) - K.O. !
Victoire de Soul Society !
```

*(L'affichage de la composition des équipes avant le combat est libre.)* Si ta sortie diffère, c'est un **indicateur précieux** : un nombre faux désigne la règle mal appliquée.

### 1.3 Carte des notions de POO

Rien n'est laissé de côté. Coche chaque notion **quand tu l'as écrite toi-même** :

| ☐ | Notion | Où la pratiquer | Étape |
|---|--------|-----------------|-------|
| ☐ | Classe, objet, instanciation, attributs, méthodes, `this` | partout | 1–9 |
| ☐ | **Encapsulation** (`private`, méthodes qui protègent les règles) | `Combattant`, `Equipe` | 3, 7 |
| ☐ | **Constructeurs**, surcharge, `this(...)`, `super(...)` | `Equipe`, `Shinigami` | 5, 7 |
| ☐ | Membres **`static`**, constantes, classe utilitaire | `Personnages`, constantes | 6, 9 |
| ☐ | **`final`** (attribut, méthode, classe) | `attaquer`, `Equipe` | 3, 7 |
| ☐ | Visibilité **public / protected / private / package-private** | `Combattant`, tests | 3 |
| ☐ | **Héritage** (mère → fille → petite-fille) | `Combattant` → `Shinigami` → `Capitaine` | 3, 5, 6 |
| ☐ | **Classe abstraite** et méthode abstraite | `Combattant` | 3 |
| ☐ | **Redéfinition** (`@Override`, `super.méthode()`) | `Capitaine`, `Arrancar` | 5, 6 |
| ☐ | **Polymorphisme** d'inclusion (exécution) | `Combat` | 8 |
| ☐ | Polymorphisme **ad hoc** (surcharge de méthodes) | `Combat.lancer`, `Personnages.hollow` | 8, 9 |
| ☐ | Polymorphisme **paramétrique** (génériques) | `Equipe`, bonus | 7, bonus |
| ☐ | *Upcasting*, *downcasting*, `instanceof` | `Combat` | 8 |
| ☐ | **Interface** (`default`, `static`, plusieurs interfaces) | `Liberable`, `Journal` | 4, 7 |
| ☐ | Classe abstraite **ou** interface ? | choix de conception | phase 1 |
| ☐ | **Composition**, agrégation, dépendance | `Shinigami`, `Equipe`, `Combat` | 5, 7, 8 |
| ☐ | **Enum** avec données et méthodes | `EtatZanpakuto` | 1 |
| ☐ | **Record** et immuabilité | `Statistiques`… | 1, 3 |
| ☐ | **Exceptions** (contrôlées / non, hiérarchie) | package `exception` | 2 |
| ☐ | Méthodes de **`Object`** : `equals`, `hashCode`, `toString` | `Combattant` | 3 |
| ☐ | **Classes anonymes**, lambdas, interfaces fonctionnelles | tests, `Journal` | 3, 7 |
| ☐ | Collections, `Optional`, streams, varargs | `Equipe`, `Combat` | 7, 8 |
| ☐ | **Packages** | tout le projet | phase 2 |
| ☐ | Patrons : **Template Method**, fabrique statique, injection de dépendance | `Combattant`, `Personnages`, `Combat` | 3, 8, 9 |
| ☐ | **DRY** et **SOLID** | tout le projet | phase 4 |

### 1.4 Glossaire *Bleach* ↔ POO

| Terme de POO | Dans le simulateur |
|---|---|
| **Classe** | le *moule* : « ce qu'est un Shinigami » |
| **Objet** (instance) | *Ichigo*, en personne, avec ses PV du moment |
| **Attribut** | les PV, le reiatsu, le nom |
| **Méthode** | ce qu'il sait faire : attaquer, subir des dégâts |
| **Encapsulation** | on ne retire pas des PV « à la main » : on passe par `subirDegats`, qui applique la défense |
| **Héritage** | « un Capitaine **est un** Shinigami, avec quelque chose en plus » |
| **Classe abstraite** | « Combattant » : un concept, pas un personnage qu'on croise |
| **Polymorphisme** | tu ordonnes « attaque ! » à toute l'équipe : **chacun attaque à sa façon** |
| **Interface** | une **capacité** : « sait libérer sa puissance » |
| **Composition** | un Shinigami **a un** zanpakuto |

---

<a id="phase-1"></a>

## 2. 🧠 Phase 1 — Réflexion (avant de coder)

> 🎯 **But** : décider **quelles classes**, **quelles relations** et **dans quel ordre** construire, **avant** d'écrire du code. Réponds par écrit dans `docs/reflexion.md` (copie les tableaux). **Ne regarde pas la correction** : c'est le moment où tu apprends le plus.

### 2.1 La méthode en 7 temps

1. **Souligner** dans le cahier des charges les **noms** (futures classes / attributs) et les **verbes** (futures méthodes).
2. **Trier** : qui a une identité et un état qui change ? (*entité*) · qui est une simple valeur qui ne change jamais ? (*valeur*) · qui orchestre ? (*service*).
3. Pour chaque paire de concepts : **« est-un »** (héritage) ou **« a-un »** (composition) ? *Astuce* : dis la phrase à voix haute.
4. Séparer **ce qui est commun** de **ce qui varie**. Le commun va dans la classe mère ; ce qui varie devient une méthode **abstraite** ou **redéfinie**.
5. **Classe abstraite ou interface ?** *« Qu'est-ce que c'est ? »* → classe. *« Que sait-il faire ? »* → interface.
6. **Prévoir les erreurs** : quelles règles peuvent être violées ? Qui est fautif ? Peut-on réagir ?
7. **Dessiner**, **planifier** l'ordre de construction, **prévoir les tests**.

### 2.2 Exercice A — Noms et verbes

Classe chaque mot : **classe**, **attribut**, **méthode**, **enum**, **record** (donnée immuable), **interface** ? *Justifie en une phrase.*

| Mot du cahier des charges | Ta réponse | Pourquoi |
|---|---|---|
| combattant | | |
| Shinigami, Hollow, Capitaine, Arrancar | | |
| nom, PV, reiatsu | | |
| force, défense, vitesse, PV max, reiatsu max | | |
| zanpakuto | | |
| scellé / shikai / bankai | | |
| attaque (le choix) · résultat d'une attaque | | |
| attaquer · subir des dégâts · dépenser du reiatsu | | |
| libérer | | |
| équipe | | |
| combat · tour | | |
| journal | | |
| K.O. | | *indice : faut-il vraiment **stocker** cette information ?* |

### 2.3 Exercice B — « Est-un » ou « a-un » ?

| Paire | Relation (héritage / composition / autre) | Ta phrase de test |
|---|---|---|
| Shinigami / Combattant | | |
| Capitaine / Shinigami | | |
| Arrancar / Hollow | | |
| Shinigami / Zanpakuto | | |
| Combattant / Statistiques | | |
| Equipe / Combattant | | |
| Combat / Equipe | | |
| Combat / Journal | | |

### 2.4 Exercice C — Ce qui est commun, ce qui varie

C'est **l'exercice le plus important** du projet. Remplis :

| Comportement | Identique pour tous ? | Où le coder ? |
|---|---|---|
| vérifier que l'attaque est possible | | |
| choisir l'attaque | | |
| payer le coût en reiatsu | | |
| appliquer les dégâts à la cible | | |
| calculer les dégâts d'un Shinigami / d'un Hollow | | |
| le bonus de 10 % du Capitaine | | |
| le Hierro de l'Arrancar | | |
| la forme maximale que l'on peut libérer | | |
| libérer une forme | | |

> ❓ **Question-clé** : dans les règles R3 à R9, **quelle est la seule étape** de l'attaque qui change d'un type de combattant à l'autre ? Si tu la trouves, tu as trouvé la **structure de tout le projet**.

### 2.5 Exercice D — Classe abstraite ou interface ?

Réponds en 2 ou 3 phrases chacune :

1. Peut-on créer un `Combattant` tout court ? Pourquoi (pas) ?
2. `Shinigami` et `Arrancar` savent tous deux libérer une forme, mais ne sont **pas** de la même famille. Comment le modéliser sans les faire hériter l'un de l'autre ?
3. Une classe Java peut-elle avoir **deux** classes mères ? **Deux** interfaces ?
4. Demain on ajoute un `Quincy`. **Quelles classes existantes** devras-tu modifier avec ta conception ? *(Si la réponse n'est pas « aucune », cherche pourquoi.)*

### 2.6 Exercice E — Les erreurs

| Situation | Qui est fautif ? (le programmeur / une règle du jeu) | Récupérable ? | Exception contrôlée ou non ? | Laquelle ? |
|---|---|---|---|---|
| `pvMax` négatif | | | | |
| nom vide, cible `null` | | | | |
| attaquer alors qu'on est K.O. | | | | |
| s'attaquer soi-même / attaquer un K.O. | | | | |
| reiatsu insuffisant | | | | |
| libérer alors qu'il n'y a plus de forme | | | | |

### 2.7 Exercice F — Le diagramme de classes

Dessine-le (papier, Draw.io, ou Mermaid ci-dessous). Place **toutes** les classes, interfaces, enum et records ; relie-les avec les bonnes flèches (héritage, implémentation, composition, dépendance). Affiche-le avec l'extension *Markdown Preview Mermaid Support*.

```mermaid
classDiagram
    direction TB
    class Combattant
    %% À toi : ajoute les classes, les attributs, les méthodes et les relations
    %% Héritage : Mere <|-- Fille      Interface : Contrat <|.. Classe      Composition : A --> B
```

### 2.8 Plan de réalisation, tests et Git

**Ordre de construction.** On construit **du plus indépendant au plus dépendant** : tu peux ainsi compiler et tester à chaque étape. Écris ici **ton** ordre et **pourquoi** (compare ensuite avec la phase 3).

| Étape | Livrable | Définition de « terminé » |
|---|---|---|
| 1 → 9 | *(à compléter)* | ✔ compile sans avertissement · ✔ tests verts · ✔ commit |

**Stratégie de tests.** Pour chaque règle R1…R14, écris **au moins un test**. Un bon test a un nom qui se lit comme une phrase (`unCombattantKONePeutPasAttaquer`) et ne vérifie **qu'une** chose.

**Stratégie Git.** Un commit par étape terminée, message clair (`feat: étape 3 - Combattant abstrait`). Si une étape se passe mal : `git restore .` ou `git switch -c essai`.

### 2.9 Auto-évaluation : « ma conception est bonne si… »

- ☐ **Aucun `if` / `switch` sur le type** (`instanceof`, `getClass()`…) pour calculer des dégâts : c'est le rôle du polymorphisme.
- ☐ **Ajouter un type de combattant = ajouter une classe**, et rien d'autre.
- ☐ La séquence **vérifier → choisir → payer → frapper** n'est écrite **qu'une fois**.
- ☐ Les **attributs sont privés** ; l'état ne change que par des méthodes qui **protègent** les règles.
- ☐ Les classes de **données** sont **immuables**.
- ☐ Le combat dépend de **`Journal`** (une abstraction), pas de `System.out`.
- ☐ Chaque classe a **une seule responsabilité** que tu sais dire **en une phrase**.

### 2.10 Pièges classiques à éviter dès maintenant

- ⚠️ **Copier-coller** la logique d'attaque entre `Shinigami` et `Hollow`.
- ⚠️ **Setters** pour tout (`setPv`, `setReiatsu`) : l'objet ne protège plus rien.
- ⚠️ Hériter **juste pour réutiliser du code**, sans relation « est-un ».
- ⚠️ `static` partout « pour que ça marche ».
- ⚠️ `System.out.println` dans le modèle.

---

<a id="phase-2"></a>

## 3. 🛠️ Phase 2 — Mise en place

Tout est détaillé dans **`00-installation-et-outils.md`**. Checklist :

- ☐ **JDK 25** installé (`java -version` et `javac -version` affichent 25.0.x)
- ☐ **Maven 3.10.x** installé (`mvn -v` affiche aussi Java 25)
- ☐ **Git** installé et configuré (nom, e-mail)
- ☐ **VS Code** + **Extension Pack for Java** (+ Todo Tree, Mermaid, SonarQube for IDE…)
- ☐ Projet `bleach-sim` créé : dossiers, `pom.xml`, `.gitignore`, `.editorconfig`, `.vscode/`
- ☐ **Test de fumée** réussi (`mvn clean test` → `BUILD SUCCESS`)
- ☐ Premier commit fait
- ☐ `docs/reflexion.md` rempli (phase 1)

---

<a id="phase-3"></a>

## 4. 🧱 Phase 3 — Réalisation, étape par étape

Chaque fichier ci-dessous va dans `src/main/java/com/bleachsim/<package>/`. Un bloc de code peut regrouper plusieurs types pour la lecture : **un type public = un fichier `.java`**. Les squelettes sont des **contrats** : `// TODO` marque ce que tu dois écrire (l'extension **Todo Tree** les liste tous). Quand une méthode doit renvoyer une valeur, le squelette lève `UnsupportedOperationException` pour que le code **compile dès le départ**.

---

### Étape 1 — Les briques immuables

**Fichiers** : `modele/Statistiques.java` · `modele/Zanpakuto.java` · `modele/EtatZanpakuto.java` · `modele/Attaque.java`

**Règles à relire** : R1, et la table des formes de R6 (pour l'enum).

🎯 **Objectif** : créer des objets de données **impossibles à créer dans un état invalide** et **impossibles à modifier ensuite**.

📚 **Cours express**
- Un **`record`** est une classe de données immuable : Java génère le constructeur, les accesseurs (`pvMax()`), `equals`, `hashCode`, `toString`. Son **constructeur compact** (`public Statistiques { ... }`) sert à **valider** (et même à normaliser) les valeurs *avant* qu'elles soient rangées dans les champs.
- Un **`enum`** est un ensemble **fini** de valeurs. Il peut avoir des champs, un constructeur (privé) et des méthodes : les données **et** la logique qui s'y rapporte vivent au même endroit.

🧰 **Outils Java** : `record`, constructeur compact, `Objects.requireNonNull(valeur, "message")`, `String.isBlank()`, `String.strip()`, `IllegalArgumentException`, `enum` (`values()`, `ordinal()`, `compareTo`), `Math.min`.

✍️ **À écrire**

```java
package com.bleachsim.modele;

/** Règle R1. */
public record Statistiques(int pvMax, int reiatsuMax, int force, int defense, int vitesse) {
    // TODO : constructeur compact qui valide les valeurs
}

/** Règle R6 : un nom (obligatoire, sans espaces autour) et une puissance (>= 0). */
public record Zanpakuto(String nom, int puissance) {
    // TODO : constructeur compact (validation + normalisation du nom)
}

/** Règle R6 : les formes successives d'un zanpakuto. */
public enum EtatZanpakuto {
    // TODO : SCELLE, SHIKAI, BANKAI — chacun avec un pourcentage de dégâts et un coût de libération

    public int getCoutReiatsu() {
        throw new UnsupportedOperationException("TODO");
    }

    /** Applique le multiplicateur de cette forme à des dégâts de base. */
    public int appliquerA(int degats) {
        throw new UnsupportedOperationException("TODO");
    }

    /** La forme suivante, ou la même forme si on est déjà à la dernière. */
    public EtatZanpakuto suivant() {
        throw new UnsupportedOperationException("TODO");
    }
}

/** Une attaque choisie : un nom, des dégâts bruts, un coût en reiatsu (jamais négatifs). */
public record Attaque(String nom, int degats, int cout) {
    // TODO : constructeur compact
}
```

❓ **Questions**
1. Pourquoi un `record` plutôt qu'une classe classique avec des getters ? Qu'est-ce que tu **n'as pas à écrire** ?
2. Si quelqu'un écrit `new Statistiques(-5, 10, 10, 10, 10)`, **où** doit-on refuser, et **quand** ?
3. Pourquoi stocker `150` (un entier, en pourcentage) plutôt que `1.5` (un `double`) ?
4. Pourquoi la logique `suivant()` est-elle **dans l'enum** plutôt que chez celui qui l'appelle ?

✅ **Validation — tests à écrire**
- `pvMax` à `0`, `-1`, `-50` → `IllegalArgumentException` *(utilise un test **paramétré**)*.
- Une statistique négative (reiatsu, force, défense, vitesse) → `IllegalArgumentException`.
- `SCELLE.suivant()` = `SHIKAI` ; `SHIKAI.suivant()` = `BANKAI` ; `BANKAI.suivant()` = `BANKAI`.
- Pour des dégâts de base de `20` : `SCELLE` → `20`, `SHIKAI` → `30`, `BANKAI` → `50`.

💡 **Indices**

<details><summary>Indice 1 — valider dans un record</summary>

Un constructeur compact s'écrit `public Statistiques { if (...) throw new IllegalArgumentException("..."); }` : pas de parenthèses, pas d'affectations aux champs (Java s'en charge à la fin).
</details>

<details><summary>Indice 2 — normaliser un paramètre</summary>

Dans un constructeur compact, tu peux **réaffecter le paramètre** : `nom = nom.strip();`. C'est la valeur réaffectée qui sera stockée.
</details>

<details><summary>Indice 3 — l'enum avec des données</summary>

`SHIKAI(150, 20)` appelle le constructeur de l'enum `EtatZanpakuto(int pourcentageDegats, int coutReiatsu)`. `values()` renvoie un tableau des constantes dans l'ordre de déclaration ; `ordinal()` donne la position.
</details>

⚠️ **Piège** : `degats * 150 / 100` ✔ mais `degats * (150 / 100)` ✘ (la division entière `150 / 100` vaut `1`). **Multiplie d'abord, divise ensuite.**

📝 **Commit** : `feat: étape 1 - statistiques, zanpakuto, états, attaque`

---

### Étape 2 — Les exceptions

**Fichiers** : `exception/CombatException.java` · `exception/ReiatsuInsuffisantException.java` · `exception/CibleInvalideException.java`

**Règles à relire** : R3 (les cas d'erreur) et R10.

🎯 **Objectif** : représenter les erreurs **métier** récupérables par une petite **hiérarchie** d'exceptions.

📚 **Cours express**
- `extends Exception` → exception **contrôlée** : le compilateur **oblige** à la gérer (`try/catch`) ou à la déclarer (`throws`). `extends RuntimeException` → **non** contrôlée (bug du programmeur).
- Une exception **fille** peut être attrapée par un `catch` de sa **mère**. Quand on écrit plusieurs `catch`, on met la **fille avant la mère**.
- Le constructeur d'une exception transmet son message à la mère avec `super(message)`.

🧰 **Outils Java** : `extends`, `super(message)`, `String.format("... %d ...", valeur)`, `@Serial` + `serialVersionUID` (sans cette ligne, `-Xlint:all` te prévient).

✍️ **À écrire**

```java
package com.bleachsim.exception;

/** Racine des erreurs métier du simulateur. */
public class CombatException extends Exception {
    // TODO : constructeur (String message)
}

/** Reiatsu insuffisant pour une action. Conserve les valeurs en cause. */
public class ReiatsuInsuffisantException extends CombatException {
    public ReiatsuInsuffisantException(String nomCombattant, int requis, int disponible) {
        // TODO
    }

    public int getRequis() { throw new UnsupportedOperationException("TODO"); }
    public int getDisponible() { throw new UnsupportedOperationException("TODO"); }
}

/** Cible invalide : l'attaquant lui-même, ou un combattant déjà K.O. */
public class CibleInvalideException extends CombatException {
    // TODO : constructeur (String message)
}
```

❓ **Questions**
1. Pourquoi `CombatException` est-elle une **classe mère** commune ? Que fait `catch (CombatException e)` ?
2. Dans quel cas utilise-t-on une exception **contrôlée**, et dans quel cas une exception **non contrôlée** ? *(Reviens à ton exercice E.)*
3. Pourquoi `ReiatsuInsuffisantException` garde-t-elle `requis` et `disponible` dans des attributs, au lieu de seulement les mettre dans le message ?

✅ **Validation** : crée un objet de chaque exception et vérifie le message et les getters (un petit test suffit). Le projet doit compiler **sans avertissement**.

💡 **Indices**

<details><summary>Indice 1</summary>

Le message de `ReiatsuInsuffisantException` doit être construit **avant** l'appel `super(...)` : donne directement à `super` le résultat de `String.format(...)`.
</details>

📝 **Commit** : `feat: étape 2 - hiérarchie d'exceptions`

---

### Étape 3 — `Combattant`, la classe mère abstraite (cœur du projet)

**Fichiers** : `modele/Combattant.java` · `modele/ResultatAttaque.java`

**Règles à relire** : R2, R3, R4, R5 et, pour `decrire()`, R14.

🎯 **Objectif** : écrire **une seule fois** tout ce qui est commun aux combattants, et **isoler** le point unique qui varie.

📚 **Cours express**
- **Classe abstraite** : un modèle qu'on **ne peut pas instancier** (`new Combattant(...)` est interdit). Elle peut contenir du code **et** des méthodes **abstraites** (sans corps) que les filles **doivent** écrire.
- **Encapsulation** : attributs **privés** ; l'extérieur passe par des méthodes qui **vérifient les règles**. Une valeur qu'on peut **calculer** (comme « est K.O. ») ne se **stocke pas**.
- **Visibilité** : `private` (la classe seule) · *rien* (le package) · `protected` (package **+ classes filles**) · `public` (tout le monde).
- **`final`** sur une méthode : aucune fille ne peut la redéfinir.
- **`equals` / `hashCode`** : on les redéfinit **toujours ensemble** ; deux objets égaux doivent avoir le même `hashCode`.
- Un test de la classe mère sans classe concrète ? On crée à la volée une **classe anonyme** : `new Combattant("X", stats) { /* méthode manquante */ }`.

🧰 **Outils Java** : `abstract`, `protected`, `final`, `Objects.requireNonNull`, `Math.max`, `Math.min`, `String.format`, `getClass()`, `getClass().getSimpleName()`, `@Override`.

✍️ **À écrire**

```java
package com.bleachsim.modele;

import com.bleachsim.exception.CombatException;

public abstract class Combattant {

    // TODO : attributs (nom, statistiques, PV courants, reiatsu courant)
    //        lesquels sont `final` ? lesquels sont modifiables ? tous privés.

    /** Règles R1 et R2 : nom obligatoire (espaces retirés) ; PV et reiatsu au maximum au départ. */
    protected Combattant(String nom, Statistiques stats) {
        // TODO
    }

    // TODO : où mettre ce qui varie selon le type de combattant ? (exercice C de la phase 1 ; indices plus bas)

    /**
     * Règle R3 : l'algorithme complet d'une attaque, identique pour tous les types.
     * @throws CibleInvalideException si la cible est l'attaquant ou est déjà K.O.
     * @throws ReiatsuInsuffisantException si l'attaque choisie n'est pas payable
     */
    public /* quels modificateurs ? */ ResultatAttaque attaquer(Combattant cible) throws CombatException {
        throw new UnsupportedOperationException("TODO");
    }

    /** Règle R4. @return les PV réellement perdus */
    public int subirDegats(int degatsBruts) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Règle R5. */
    public void recupererReiatsu(int quantite) {
        // TODO
    }

    // TODO : comment un combattant paie-t-il son reiatsu ? Qui a le droit de le faire ? (indices plus bas)

    public boolean estKO()        { throw new UnsupportedOperationException("TODO"); }
    public String getNom()        { throw new UnsupportedOperationException("TODO"); }
    public int getPv()            { throw new UnsupportedOperationException("TODO"); }
    public int getPvMax()         { throw new UnsupportedOperationException("TODO"); }
    public int getReiatsu()       { throw new UnsupportedOperationException("TODO"); }
    public int getReiatsuMax()    { throw new UnsupportedOperationException("TODO"); }
    public int getForce()         { throw new UnsupportedOperationException("TODO"); }
    public int getDefense()       { throw new UnsupportedOperationException("TODO"); }
    public int getVitesse()       { throw new UnsupportedOperationException("TODO"); }

    // TODO : equals, hashCode, toString (règle R2 : même nom ET même classe ; toString au format libre)
}
```

```java
package com.bleachsim.modele;

/** Photo d'une attaque réussie (règle R3 ⑤). */
public record ResultatAttaque(Combattant attaquant, Combattant cible, Attaque attaque,
                              int degatsInfliges, int pvRestants) {
    // TODO : constructeur compact (aucune référence null)

    public boolean cibleKO() {
        throw new UnsupportedOperationException("TODO");
    }

    /** Phrase du journal, au format exact de la règle R14 (avec le « - K.O. ! » éventuel). */
    public String decrire() {
        throw new UnsupportedOperationException("TODO");
    }
}
```

❓ **Questions**
1. Pourquoi `Combattant` est-elle **abstraite** ? Quelle partie de `attaquer` **ne peut pas** être écrite dans la classe mère ?
2. Qu'est-ce qui **varie** d'un type de combattant à l'autre ? Qu'est-ce qui est **identique** ? *(exercice C)*
3. Pourquoi `attaquer` doit-elle être `final` ? Que se passerait-il sinon ?
4. Pourquoi `subirDegats` renvoie-t-elle les PV **réellement perdus** plutôt que `void` ?
5. Dans `attaquer`, **dans quel ordre** faut-il vérifier / choisir / payer / frapper ? Que doit-il se passer si le paiement échoue ?
6. Pourquoi `estKO()` est-elle une **méthode** et non un attribut ?
7. Pourquoi `equals` compare-t-il `getClass()` plutôt que d'utiliser `instanceof` ? Que se passerait-il entre un `Capitaine` et un `Shinigami` de même nom ?
8. Pourquoi l'accès au reiatsu en écriture est-il limité aux classes **filles** ?

✅ **Validation — tests à écrire** (avec un combattant de test **anonyme** qui a une seule attaque aux dégâts et au coût choisis ; statistiques `new Statistiques(100, 50, 10, 3, 5)`)
- Un combattant neuf : 100 PV, 50 reiatsu, pas K.O.
- Attaque de 20 dégâts / coût 10 : la cible perd **17** PV (défense 3, reste 83) ; l'attaquant garde **40** reiatsu ; `ResultatAttaque` cohérent.
- `subirDegats(2)` avec défense 3 → **1** PV perdu (jamais moins de 1).
- `subirDegats(500)` → perd exactement **100**, reste à 0, K.O.
- Attaquer une cible K.O. → `CibleInvalideException`.
- S'attaquer soi-même → `CibleInvalideException`.
- Un attaquant K.O. qui attaque → `IllegalStateException`.
- Attaque dont le coût dépasse le reiatsu (60 > 50) → `ReiatsuInsuffisantException`, **cible intacte**, reiatsu intact.
- Récupérer 100 reiatsu après en avoir dépensé 10 → plafonné à **50**.
- Même nom → égaux **et** même `hashCode` ; noms différents → non égaux.

💡 **Indices**

<details><summary>Indice 1 — la méthode qui varie</summary>

Il te faut **une méthode abstraite**, `protected`, qui **reçoit la cible** et **renvoie une `Attaque`** (le record de l'étape 1). Chaque type de combattant la définira à sa manière.
</details>

<details><summary>Indice 2 — le nom à lui donner</summary>

Appelle-la **`choisirAttaque`** (les tests de la correction utilisent ce nom). Signature : `protected abstract Attaque choisirAttaque(Combattant cible);`
</details>

<details><summary>Indice 3 — la structure de attaquer</summary>

`attaquer` = *vérifier* (méthode **privée**) → `choisirAttaque(cible)` → *payer* le coût de l'attaque → `cible.subirDegats(...)` → construire le `ResultatAttaque`. Le tout en **une** méthode `final` courte.
</details>

<details><summary>Indice 4 — payer le reiatsu</summary>

Une méthode `protected final void depenserReiatsu(int quantite) throws ReiatsuInsuffisantException` : elle compare à ce qu'il reste **avant** de retirer. Ainsi, en cas d'échec, **rien n'a changé**.
</details>

<details><summary>Indice 5 — equals</summary>

Schéma classique : même référence ? → `true` ; `null` ou classe différente (`getClass() != autre.getClass()`) ? → `false` ; sinon compare le **nom**. `hashCode` doit utiliser **le même champ**. Marque les deux `final`.
</details>

⚠️ **Pièges**
- Mettre `pv` en `public` ou ajouter `setPv(...)` : tu perds l'encapsulation.
- Oublier que `Math.max(1, bruts - défense)` garantit **au moins 1** dégât.
- `equals` sans `hashCode` : compile, mais casse les `HashMap` / `HashSet`.

📝 **Commit** : `feat: étape 3 - Combattant abstrait (Template Method) + tests`

---

### Étape 4 — L'interface `Liberable`

**Fichier** : `modele/Liberable.java`

**Règles à relire** : R10.

🎯 **Objectif** : exprimer une **capacité** partagée par des classes qui n'ont **aucun lien de parenté**.

📚 **Cours express**
- Une **interface** est un **contrat** : une liste de méthodes que les classes qui l'*implémentent* doivent fournir. Pas d'état. Une classe peut en implémenter **plusieurs**.
- Une méthode **`default`** a un **corps** dans l'interface et profite à **toutes** les implémentations. Elle s'appuie sur les méthodes abstraites de l'interface.
- Classe abstraite *(« qu'est-ce que c'est ? »)* ou interface *(« que sait-il faire ? »)* : ici, c'est une **capacité**.

🧰 **Outils Java** : `interface`, `default`, `try / catch`, exception contrôlée.

✍️ **À écrire**

```java
package com.bleachsim.modele;

import com.bleachsim.exception.ReiatsuInsuffisantException;

/** Capacité de « libérer » une forme plus puissante (règle R10). */
public interface Liberable {

    /** Reste-t-il une forme à libérer ? (ne tient pas compte du reiatsu disponible) */
    boolean peutLiberer();

    /** Libère la forme suivante et consomme le reiatsu nécessaire. */
    void liberer() throws ReiatsuInsuffisantException;

    /** Tente une libération SANS lever d'exception. @return true si la libération a eu lieu. */
    default boolean essayerLiberer() {
        throw new UnsupportedOperationException("TODO");
    }
}
```

❓ **Questions**
1. Pourquoi `essayerLiberer` peut-elle être écrite **dans l'interface** alors qu'elle ne connaît ni `Shinigami` ni `Arrancar` ?
2. Pourquoi une **interface** plutôt qu'une classe abstraite `Liberateur` dont hériteraient `Shinigami` et `Arrancar` ? *(Regarde leurs classes mères.)*
3. Que se passerait-il si on ajoutait 8 autres méthodes à cette interface ? *(piste : ségrégation des interfaces)*

✅ **Validation** : le fichier compile. Les tests de `essayerLiberer` viendront avec `Shinigami` (étape 5).

💡 **Indices**

<details><summary>Indice 1</summary>

Trois cas : plus rien à libérer ; libération réussie ; libération impossible faute de reiatsu. Que doit répondre `essayerLiberer` dans chacun ? Un `try / catch` te permet de transformer une exception en simple `false`.
</details>

📝 **Commit** : `feat: étape 4 - interface Liberable`

---

### Étape 5 — `Shinigami` et `Capitaine` (héritage, composition, redéfinition)

**Fichiers** : `modele/Shinigami.java` · `modele/Capitaine.java`

**Règles à relire** : R6, R7 et R10.

🎯 **Objectif** : écrire deux classes filles **courtes**, sans recopier ni la logique d'attaque, ni la logique de libération.

📚 **Cours express**
- **`extends`** : la fille hérite des attributs et méthodes de la mère. **`super(...)`** appelle le constructeur de la mère (première instruction).
- **`@Override`** : tu redéfinis une méthode héritée ; le compilateur vérifie que tu l'as bien écrite. **`super.methode()`** appelle la version de la mère pour **la compléter** au lieu de la recopier.
- **Composition** : un Shinigami **a un** zanpakuto → un **attribut**.
- **Polymorphisme** : si le code *hérité* appelle une méthode que la fille redéfinit, **c'est la version de la fille qui s'exécute** (liaison dynamique).

🧰 **Outils Java** : `extends`, `implements`, `super(...)`, `super.methode()`, `@Override`, `Objects.requireNonNull`, `compareTo` sur un enum.

✍️ **À écrire**

```java
package com.bleachsim.modele;

import com.bleachsim.exception.ReiatsuInsuffisantException;

public class Shinigami extends Combattant implements Liberable {

    // TODO : attributs (le zanpakuto, sa forme courante — au départ SCELLE)

    public Shinigami(String nom, Statistiques stats, Zanpakuto zanpakuto) {
        super(nom, stats);
        // TODO
    }

    // TODO : @Override de la méthode abstraite de Combattant (règle R6)

    // TODO : une méthode « protected » qui dit jusqu'à quelle forme on peut aller (SHIKAI ici) — voir indices

    @Override
    public boolean peutLiberer() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void liberer() throws ReiatsuInsuffisantException {
        // TODO : IllegalStateException s'il n'y a plus rien à libérer ; sinon paie le coût de la forme atteinte
    }

    public Zanpakuto getZanpakuto() { throw new UnsupportedOperationException("TODO"); }
    public EtatZanpakuto getEtat()  { throw new UnsupportedOperationException("TODO"); }

    @Override
    public String toString() {
        // TODO : réutilise super.toString() et ajoute le zanpakuto et sa forme
        throw new UnsupportedOperationException("TODO");
    }
}
```

```java
package com.bleachsim.modele;

public class Capitaine extends Shinigami {

    public Capitaine(String nom, Statistiques stats, Zanpakuto zanpakuto) {
        super(nom, stats, zanpakuto);
    }

    // TODO : règle R7 — SANS recopier la formule de Shinigami
}
```

❓ **Questions**
1. Un `Shinigami` **est-il** un zanpakuto ? En a-t-il un ? Quel outil objet en découle ?
2. Qu'est-ce qui **diffère** entre un Shinigami et un Capitaine ? **Combien de méthodes** dois-tu redéfinir dans `Capitaine` ?
3. Comment ajouter les 10 % **sans recopier** la formule de dégâts du Shinigami ?
4. `liberer()` et `peutLiberer()` sont écrites **une seule fois**, dans `Shinigami`. Comment le Capitaine peut-il quand même aller jusqu'au bankai ?
5. **À l'exécution** : `Combattant c = new Capitaine(...); c.attaquer(cible);` — quelle version de la méthode « ce qui varie » est appelée ? Celle de `Combattant`, de `Shinigami` ou de `Capitaine` ?
6. Pourquoi `Shinigami.toString()` commence-t-il par `super.toString()` ?

✅ **Validation — tests à écrire** (statistiques `new Statistiques(100, 100, 10, 0, 10)`, zanpakuto de puissance 10, cible : un Hollow à 10 000 PV, défense 0)
- Dégâts `SCELLE` = **20** ; après `liberer()` (SHIKAI) = **30**.
- Un Shinigami ordinaire : après un `liberer()`, état `SHIKAI`, `peutLiberer()` faux ; un second `liberer()` → `IllegalStateException`.
- Un **Capitaine** : deux `liberer()` → `BANKAI`, reiatsu restant **30** (100 − 20 − 50), dégâts **55** (20 × 250 % × 110 %).
- Capitaine en `SCELLE` : dégâts **22** (20 + 10 %).
- Reiatsu max 10 : `liberer()` → `ReiatsuInsuffisantException`, forme **inchangée**, reiatsu **inchangé**.
- `essayerLiberer()` renvoie `false` sans exception avec 10 de reiatsu, `true` avec 100.

💡 **Indices**

<details><summary>Indice 1 — la méthode qui varie</summary>

Redéfinis la méthode abstraite de `Combattant` (celle de l'indice de l'étape 3). Dégâts de base = `getForce() + puissance du zanpakuto` ; applique ensuite le multiplicateur de la forme courante (méthode de l'enum) ; coût **0**.
</details>

<details><summary>Indice 2 — la forme maximale (point d'extension)</summary>

Comment le Capitaine pourrait-il changer **une seule valeur** (la forme maximale) sans toucher au reste ? Prévois dans `Shinigami` une petite méthode `protected` qui répond à « jusqu'à quelle forme peut-on aller ? » (nom utilisé par la correction : `getEtatMaximal`). `peutLiberer()` compare la forme courante à sa réponse (`compareTo` fonctionne sur les enums). **`Capitaine` n'aura qu'à la redéfinir.**
</details>

<details><summary>Indice 3 — le Capitaine</summary>

Deux redéfinitions : `getEtatMaximal()` (renvoie `BANKAI`) et la méthode de choix d'attaque, qui **appelle `super`** puis recrée une `Attaque` avec `degats * 110 / 100`.
</details>

<details><summary>Indice 4 — liberer()</summary>

`si !peutLiberer()` → `IllegalStateException` ; sinon : forme suivante (`etat.suivant()`), **paie** son coût (méthode de l'étape 3), **puis** change la forme (ainsi, si le paiement échoue, la forme n'a pas bougé).
</details>

⚠️ **Pièges**
- Recopier la formule de dégâts du Shinigami dans le Capitaine → c'est **exactement** ce que le projet veut t'apprendre à éviter.
- Changer la forme **avant** de payer : en cas d'échec, l'objet est incohérent.

📝 **Commit** : `feat: étape 5 - Shinigami et Capitaine + tests`

---

### Étape 6 — `Hollow` et `Arrancar`

**Fichiers** : `modele/Hollow.java` · `modele/Arrancar.java`

**Règles à relire** : R8, R9 et R10.

🎯 **Objectif** : refaire la même chose qu'à l'étape 5 pour la **deuxième branche** de l'arbre — et constater que c'est devenu **facile** (c'est le but de l'héritage bien conçu).

📚 **Cours express**
- Une classe peut **hériter d'une classe et implémenter une interface** : `Arrancar` **est un** `Hollow` **et** sait `Liberable`.
- Redéfinir **en appelant `super`** : tu **ajoutes** à la logique de la mère sans la recopier — y compris pour des méthodes comme `subirDegats`.
- **Upcasting** : un `Arrancar` peut être rangé dans une variable de type `Hollow`, `Combattant` ou `Liberable` — conversion automatique.
- Les nombres magiques (`30`, `40`) deviennent des **constantes** `private static final`.

🧰 **Outils Java** : `static final`, `super.methode()`, `implements`, `boolean`, `@Override`.

✍️ **À écrire**

```java
package com.bleachsim.modele;

public class Hollow extends Combattant {

    // TODO : constante pour le coût du Cero

    public Hollow(String nom, Statistiques stats) {
        super(nom, stats);
    }

    // TODO : @Override de la méthode qui varie (règle R8)
}
```

```java
package com.bleachsim.modele;

import com.bleachsim.exception.ReiatsuInsuffisantException;

public class Arrancar extends Hollow implements Liberable {

    // TODO : constante (coût de la resurreccion) et attribut (déjà libérée ?)

    public Arrancar(String nom, Statistiques stats) {
        super(nom, stats);
    }

    /** Règle R9 : Hierro. */
    @Override
    public int subirDegats(int degatsBruts) {
        throw new UnsupportedOperationException("TODO");
    }

    // TODO : @Override de la méthode qui varie — compléter celle de Hollow, sans la recopier (règle R9)

    @Override
    public boolean peutLiberer() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void liberer() throws ReiatsuInsuffisantException {
        // TODO
    }

    public boolean isResurrectionLiberee() { throw new UnsupportedOperationException("TODO"); }

    @Override
    public String toString() {
        // TODO : réutilise super.toString()
        throw new UnsupportedOperationException("TODO");
    }
}
```

❓ **Questions**
1. En quoi cette étape est-elle plus **courte** que l'étape 5 ? Qu'est-ce qui a été **réutilisé** ?
2. Un `Arrancar` utilise la méthode de choix d'attaque de `Hollow` : comment la **compléter** sans la recopier ?
3. Pour le Hierro : pourquoi appeler `super.subirDegats(...)` plutôt que réécrire « au moins 1 dégât, jamais sous 0 PV » ?
4. Un `Arrancar` peut-il être mis dans une `List<Hollow>` ? Dans une `List<Combattant>` ? Dans une `List<Liberable>` ?
5. Quelle est la différence entre `Combattant c = new Arrancar(...)` et `Arrancar a = (Arrancar) c` ?

✅ **Validation — tests à écrire** (statistiques `new Statistiques(100, 40, 12, 0, 10)` pour le Hollow, `new Statistiques(100, 100, 12, 0, 10)` pour l'Arrancar)
- Hollow à 40 reiatsu : **1ʳᵉ** attaque `"Cero"`, **24** dégâts, reiatsu restant **10** ; **2ᵉ** attaque `"Coup de griffes"`, **12** dégâts.
- Hierro : `subirDegats(100)` sur un Arrancar à défense 0 → **70** PV perdus.
- Resurreccion : `peutLiberer()` vrai ; après `liberer()`, faux, reiatsu **60** ; puis une attaque (Cero) inflige **36** (24 × 3/2) et son nom contient `"Resurreccion"`.
- `Combattant c = new Arrancar(...)` : `c instanceof Hollow` **et** `c instanceof Liberable` sont vrais.

💡 **Indices**

<details><summary>Indice 1 — Hollow</summary>

Deux cas, selon le reiatsu disponible (`getReiatsu()`, hérité de `Combattant`) ; chacun renvoie une `Attaque` (nom, dégâts, coût) conforme à la règle R8. Le coût du Cero doit être une **constante nommée**.
</details>

<details><summary>Indice 2 — Arrancar.choisir…</summary>

Récupère l'attaque de base par `super.<la méthode>(cible)`. Si la resurreccion n'est **pas** libérée, renvoie-la telle quelle. Sinon construis une nouvelle `Attaque` : même coût, nom complété, `degats * 3 / 2`.
</details>

<details><summary>Indice 3 — Hierro</summary>

Tu n'as pas à réécrire la règle R4 : réduis d'abord les dégâts bruts de 30 %, puis **délègue** à la version de la classe mère (mot-clé `super`). Une seule ligne.
</details>

📝 **Commit** : `feat: étape 6 - Hollow et Arrancar + tests`

---

### Étape 7 — `Journal` et `Equipe`

**Fichiers** : `combat/Journal.java` · `combat/Equipe.java`

**Règles à relire** : R11 et R13.

🎯 **Objectif** : manipuler des **collections** de façon sûre, et **découpler** le combat de la console.

📚 **Cours express**
- **Interface fonctionnelle** (`@FunctionalInterface`) : **une seule** méthode abstraite → on peut la fournir par une **lambda** (`message -> ...`) ou une **référence de méthode** (`System.out::println`). Une interface peut aussi avoir des méthodes **`static`**.
- **Copie défensive** : ne renvoie jamais ta liste interne ; renvoie une **copie non modifiable** (`List.copyOf`). Sinon n'importe qui contourne tes règles.
- **Surcharge de constructeurs** et **`this(...)`** : un constructeur peut **déléguer** à un autre de la même classe → aucune logique dupliquée.
- **Varargs** (`Combattant...`) : un nombre variable d'arguments (reçus comme un tableau).
- **`final class`** : une classe qu'on ne peut pas étendre.
- **Optional** : une boîte qui contient **peut-être** une valeur ; plus honnête que `null`.

🧰 **Outils Java** : `ArrayList`, `List.of(...)`, `List.copyOf(...)`, `list.contains(...)`, `stream().filter(...).toList()`, `stream().findFirst()`, `Optional`, `List<? extends Combattant>` (jokers), `Objects.requireNonNull`.

✍️ **À écrire**

```java
package com.bleachsim.combat;

/** Règle R13. */
@FunctionalInterface
public interface Journal {

    void ecrire(String message);

    /** Un journal qui écrit dans la console. */
    static Journal console() {
        throw new UnsupportedOperationException("TODO");
    }
}
```

```java
package com.bleachsim.combat;

import com.bleachsim.modele.Combattant;
import java.util.List;
import java.util.Optional;

/** Règle R11. Classe finale. */
public final class Equipe {

    // TODO : attributs (nom, liste des membres)

    /** Commodité : new Equipe("A", ichigo, rukia). Délègue au constructeur de référence. */
    public Equipe(String nom, Combattant... combattants) {
        // TODO : une seule ligne, avec this(...)
    }

    /** Constructeur de référence. */
    public Equipe(String nom, List<? extends Combattant> combattants) {
        // TODO
    }

    /** @throws IllegalArgumentException si le combattant (ou un « même » combattant) est déjà membre */
    public void ajouter(Combattant combattant) { /* TODO */ }

    public boolean contient(Combattant combattant)         { throw new UnsupportedOperationException("TODO"); }
    public String getNom()                                 { throw new UnsupportedOperationException("TODO"); }

    /** Copie NON MODIFIABLE des membres. */
    public List<Combattant> getMembres()                   { throw new UnsupportedOperationException("TODO"); }

    public List<Combattant> getSurvivants()                { throw new UnsupportedOperationException("TODO"); }
    public boolean estVaincue()                            { throw new UnsupportedOperationException("TODO"); }
    public Optional<Combattant> premierSurvivant()         { throw new UnsupportedOperationException("TODO"); }
}
```

❓ **Questions**
1. Pourquoi le combat dépend-il de `Journal` plutôt que d'appeler directement `System.out.println` ? Comment tester un combat si c'était `System.out` ?
2. Que se passe-t-il si `getMembres()` renvoie la **vraie** liste interne ? Écris un exemple de « triche ».
3. Pourquoi `premierSurvivant()` renvoie-t-elle un `Optional` plutôt qu'un `Combattant` (ou `null`) ?
4. À quoi sert `? extends Combattant` dans le second constructeur ? *(Essaie sans et passe une `List<Hollow>`.)*
5. Pourquoi marquer `Equipe` **`final`** ? Quel risque évite-t-on en appelant `ajouter` depuis le constructeur ?
6. La règle « pas de doublon » repose sur quelle méthode de `Combattant` ? *(Reviens à l'étape 3.)*

✅ **Validation — tests à écrire**
- Deux combattants de même nom → `IllegalArgumentException`.
- `getMembres().add(...)` → `UnsupportedOperationException`.
- Équipe créée depuis une **liste** (`List<Hollow>`) de 2 membres : 2 membres.
- Vaincue seulement quand **tous** les membres sont K.O. (le premier K.O., puis le second).
- `premierSurvivant()` **ignore** les K.O. ; `getSurvivants()` n'en contient que les vivants.

💡 **Indices**

<details><summary>Indice 1 — Journal.console()</summary>

Cherche du côté des *références de méthode* : une méthode existante de `System.out` accepte déjà un `String` et ne renvoie rien — comme `ecrire`.
</details>

<details><summary>Indice 2 — les survivants</summary>

Un `stream()` sur la liste, un `filter(...)` dont la condition est « n'est pas K.O. », puis `toList()`. `estVaincue()` et `premierSurvivant()` se déduisent de `getSurvivants()` (pense à `isEmpty()` et à `findFirst()`).
</details>

<details><summary>Indice 3 — le constructeur varargs</summary>

Un tableau se convertit en liste avec `List.of(...)` ; ton constructeur varargs n'a plus qu'à **appeler l'autre constructeur** (`this(...)`, en première instruction).
</details>

📝 **Commit** : `feat: étape 7 - Journal et Equipe + tests`

---

### Étape 8 — `Combat`, l'orchestrateur (le polymorphisme en action)

**Fichier** : `combat/Combat.java`

**Règles à relire** : R12 et R14.

🎯 **Objectif** : écrire la boucle de combat **sans jamais** demander « de quel type est ce combattant ? » pour calculer quoi que ce soit.

📚 **Cours express**
- **Polymorphisme d'inclusion** : tu écris `combattant.attaquer(cible)` ; Java choisit **à l'exécution** la bonne version selon le **vrai** type de l'objet.
- **`instanceof` avec motif** : `if (combattant instanceof Liberable liberable) { ... }` teste **et** convertit (*downcasting* sûr) en une seule expression.
- **Injection de dépendance** : le journal arrive par le **constructeur**, le combat ne le crée jamais.
- **Surcharge** : `lancer()` et `lancer(int)` — la première délègue à la seconde (aucune logique dupliquée).
- **Découpage** : une méthode publique qui raconte l'histoire, des méthodes privées qui portent **une idée** chacune.

🧰 **Outils Java** : `Comparator.comparingInt(...)`, `.reversed()`, `.thenComparing(...)`, `Stream.concat(...)`, `Optional` (`ifPresent`, `map`, `orElse`), boucle `for` avec condition composée, `try / catch`.

✍️ **À écrire**

```java
package com.bleachsim.combat;

import java.util.Optional;

/** Règle R12. */
public class Combat {

    // TODO : constantes (limite de tours par défaut, reiatsu récupéré par tour) et attributs (2 équipes, journal)

    public Combat(Equipe equipeA, Equipe equipeB, Journal journal) {
        // TODO : aucune valeur null ; chaque équipe doit avoir au moins un membre
    }

    /** Lance le combat avec la limite de tours par défaut. */
    public Optional<Equipe> lancer() {
        throw new UnsupportedOperationException("TODO : délègue à lancer(int)");
    }

    /** @param nbToursMax strictement positif @return l'équipe gagnante, ou vide en cas de match nul */
    public Optional<Equipe> lancer(int nbToursMax) {
        throw new UnsupportedOperationException("TODO");
    }

    // TODO : méthodes PRIVÉES — libérer les formes de départ, jouer un tour, faire attaquer un combattant
    //        (gestion de l'exception contrôlée dans le journal), calculer l'ordre de jeu,
    //        trouver l'équipe adverse, savoir si le combat est terminé, déterminer le vainqueur
}
```

❓ **Questions**
1. Dans `Combat`, **où** et **pourquoi** n'as-tu **pas** besoin de savoir si un combattant est un Shinigami ou un Hollow ? Combien de `if (… instanceof Shinigami)` y a-t-il ? *(Zéro.)*
2. Pourquoi l'exception contrôlée est-elle **attrapée dans `Combat`** et non relancée ? Que fait le combat quand elle survient ?
3. Pourquoi calculer l'ordre de jeu **une fois par tour** plutôt qu'à chaque attaque ? Que se passe-t-il pour un combattant qui devient K.O. en cours de tour ?
4. Pourquoi `lancer()` **délègue** à `lancer(int)` plutôt que de recopier le code ?
5. Le combat est **déterministe**. Quel avantage pour les tests ?
6. Comment trier par **vitesse décroissante**, puis par **nom croissant** en cas d'égalité ?

✅ **Validation — tests à écrire** (utilise un journal de test : `List<String> messages = new ArrayList<>(); Journal j = messages::add;`, et des Hollows **sans reiatsu**, donc sans Cero : leurs dégâts = leur force)
- L'équipe qui **résiste** gagne (message `"Victoire de Forts !"` dans le journal).
- Deux combattants qui se tuent **chacun en un coup** : le plus **rapide** gagne.
- `lancer(3)` avec des combattants à 1 000 PV et 1 de force → **match nul** (`Optional` vide) ; dernier message `"Match nul : limite de tours atteinte"`.
- `lancer(0)` → `IllegalArgumentException`.
- Un Shinigami avec assez de reiatsu a libéré son shikai **avant le tour 1** ; le journal contient `"Ichigo libère sa puissance !"`.
- Une équipe vide → `IllegalArgumentException`.

💡 **Indices**

<details><summary>Indice 1 — libérer les formes</summary>

Pour chaque combattant **des deux équipes** : est-il un `Liberable` ? (`instanceof` avec motif) Si oui, **tant que** `essayerLiberer()` répond `true`, écris une ligne dans le journal. La boucle s'arrête d'elle-même : à un moment, `essayerLiberer()` répond `false`.
</details>

<details><summary>Indice 2 — l'ordre de jeu</summary>

Les outils : `Stream.concat(...)` pour réunir les deux équipes, `sorted(...)`, et `Comparator.comparingInt(...)`, `.reversed()`, `.thenComparing(...)` pour décrire « vitesse décroissante, puis nom ».
</details>

<details><summary>Indice 3 — un tour</summary>

Pour chaque combattant (dans l'ordre) : **passe** s'il est K.O. ou si le combat est terminé ; sinon il **récupère** du reiatsu, puis `equipeAdverse(combattant).premierSurvivant().ifPresent(cible -> ...)`.
</details>

<details><summary>Indice 4 — trouver l'équipe adverse</summary>

Tu as `contient` dans `Equipe` : si l'équipe A contient le combattant, son adversaire est l'équipe B, sinon c'est A. (C'est ici que ton `equals` sert.)
</details>

⚠️ **Piège** : modifier une liste **pendant** qu'on la parcourt → `ConcurrentModificationException`. Ici, on parcourt des **copies** (`getMembres()` renvoie une copie).

📝 **Commit** : `feat: étape 8 - Combat (tour par tour) + tests`

---

### Étape 9 — La fabrique de personnages, le `Main`, la finalisation

**Fichiers** : `fabrique/Personnages.java` · `Main.java`

**À relire** : le tableau des personnages ci-dessous et l'exemple de sortie (partie 1.2).

🎯 **Objectif** : assembler le tout et **comparer ta sortie** à l'exemple du paragraphe 1.2.

📚 **Cours express**
- **Classe utilitaire** : `final` + constructeur **privé** + méthodes **`static`** → on ne peut ni l'instancier, ni l'étendre. Ici, une **fabrique** de personnages prêts à l'emploi.
- **Surcharge statique** : `hollow(int)` et `hollow(String)` ; l'une **délègue** à l'autre.
- `Main` ne contient **aucune règle** : il assemble et lance.

✍️ **À écrire**

```java
package com.bleachsim.fabrique;

import com.bleachsim.modele.Arrancar;
import com.bleachsim.modele.Capitaine;
import com.bleachsim.modele.Hollow;
import com.bleachsim.modele.Shinigami;

/** Fabrique de personnages. Classe utilitaire : uniquement des méthodes statiques. */
public final class Personnages {

    // TODO : constructeur privé (classe non instanciable)

    public static Shinigami ichigo()    { throw new UnsupportedOperationException("TODO"); }
    public static Shinigami rukia()     { throw new UnsupportedOperationException("TODO"); }
    public static Capitaine byakuya()   { throw new UnsupportedOperationException("TODO"); }
    public static Arrancar grimmjow()   { throw new UnsupportedOperationException("TODO"); }
    public static Arrancar ulquiorra()  { throw new UnsupportedOperationException("TODO"); }

    /** « Hollow #n » : délègue à hollow(String). */
    public static Hollow hollow(int numero)   { throw new UnsupportedOperationException("TODO"); }
    public static Hollow hollow(String nom)   { throw new UnsupportedOperationException("TODO"); }
}
```

**Les personnages** *(statistiques inventées pour le jeu)* :

| Personnage | Classe | PV | Reiatsu | Force | Défense | Vitesse | Zanpakuto (puissance) |
|---|---|---:|---:|---:|---:|---:|---|
| Ichigo Kurosaki | `Shinigami` | 140 | 120 | 22 | 6 | 15 | Zangetsu (18) |
| Rukia Kuchiki | `Shinigami` | 100 | 100 | 16 | 4 | 14 | Sode no Shirayuki (14) |
| Byakuya Kuchiki | `Capitaine` | 120 | 130 | 20 | 7 | 16 | Senbonzakura (20) |
| Grimmjow Jaegerjaquez | `Arrancar` | 130 | 100 | 24 | 5 | 17 | — |
| Ulquiorra Cifer | `Arrancar` | 125 | 120 | 22 | 8 | 15 | — |
| Hollow #n (tout `Hollow` standard) | `Hollow` | 60 | 40 | 12 | 2 | 8 | — |

```java
package com.bleachsim;

public class Main {

    public static void main(String[] args) {
        // TODO : Soul Society = Ichigo, Rukia, Byakuya  ·  Hueco Mundo = Grimmjow, Ulquiorra, Hollow #1, Hollow #2
        //        affiche la composition des équipes (format libre), puis lance le combat avec Journal.console()
    }
}
```

❓ **Questions**
1. Pourquoi `Personnages` est-elle `final` avec un constructeur **privé** ?
2. Qu'est-ce qui rend ce `Main` **court** ? Où est passée la logique ?
3. Si tu changes la force d'Ichigo, quels fichiers doivent changer ? *(Un seul.)*

✅ **Validation**
- ☐ `mvn clean test` : **tout est vert**, aucun avertissement du compilateur.
- ☐ La sortie de `Main` correspond **ligne à ligne** à l'extrait du paragraphe 1.2.
- ☐ Tu peux expliquer **à voix haute** pourquoi aucune classe ne contient de `switch` sur le type.
- ☐ `git log --oneline` raconte ton projet en 9 commits.

📝 **Commit** : `feat: étape 9 - fabrique de personnages et Main`

---

<a id="phase-4"></a>

## 5. ✅ Phase 4 — Revue finale

### 5.1 Revue de POO

- ☐ Chaque **notion** de la carte (1.3) est cochée.
- ☐ Aucun `if (x instanceof Type)` / `switch` sur le type pour **calculer** quelque chose (hors le *downcasting* de capacité dans `Combat`).
- ☐ **Substitution** : un `Capitaine` peut remplacer un `Shinigami` **partout** sans rien casser ; un `Arrancar`, un `Hollow`.
- ☐ Aucun attribut `public` ; aucun *setter* qui contourne une règle.
- ☐ `equals` et `hashCode` sont cohérents.

### 5.2 Revue « zéro duplication » (DRY)

Cherche, dans **ton** code, des blocs qui se ressemblent. Laisse **SonarQube for IDE** te signaler les littéraux répétés et les méthodes trop complexes. Pour chaque ressemblance, demande-toi : *« peut-on l'écrire une seule fois (classe mère, méthode `default`, méthode privée, délégation) ? »*

| Je vois… | Je devrais… |
|---|---|
| la séquence vérifier / choisir / payer / frapper écrite plusieurs fois | la mettre dans **une** méthode `final` de la classe mère |
| `liberer()` identique dans deux classes | la factoriser (héritage) ou la déplacer dans une méthode `default` |
| un test de condition répété dans plusieurs constructeurs | une seule méthode de validation, ou un constructeur de record |
| deux constructeurs / méthodes qui font presque pareil | l'un **délègue** à l'autre (`this(...)`, appel de la surcharge) |

### 5.3 Revue de qualité

- ☐ Noms clairs ; **Javadoc** sur les classes et les méthodes publiques non triviales.
- ☐ **Aucun nombre magique** (constantes `static final` nommées).
- ☐ Pas de `System.out` hors `Main` et `Journal.console()`.
- ☐ **Checkstyle** et **SonarQube for IDE** n'affichent rien de grave.
- ☐ Les tests couvrent R1 à R14 ; **un test = une idée** ; noms lisibles.
- ☐ `git status` est propre ; l'historique est lisible.

---

<a id="phase-5"></a>

## 6. 🚀 Phase 5 — Bonus

À faire **dans cet ordre**, chacun dans une branche (`git switch -c bonus-quincy`).

1. **Le test de l'ouvert/fermé** : ajoute un **`Quincy`** (il tire des flèches spirituelles tant qu'il a du reiatsu, sinon un tir plus faible). *Contrainte : tu ne dois modifier **aucune** classe existante.* `git status` te le prouvera.
2. **Génériques** : écris un **`Registre<T extends Combattant>`** (enregistrer, trouver par nom → `Optional<T>`, filtrer par critère). Vérifie qu'un `Registre<Hollow>` **refuse** un `Shinigami` **à la compilation**.
3. **Types scellés** : un `sealed interface Issue` (victoire / match nul) avec des `record` imbriqués ; affiche le résultat avec un **`switch` à motifs** sans `default`.
4. **Trois écritures d'un `Comparator`** : classe anonyme, lambda, référence de méthode — pour classer les combattants par PV restants.
5. **Hasard injecté** : un coup critique (× 2) via une interface `Hasard` ; en test, une implémentation « truquée » garde le combat déterministe.
6. **`JournalFichier`** : une deuxième implémentation de `Journal` qui écrit dans un fichier. **Rien d'autre ne doit changer.**
7. **`Builder`** pour construire un combattant avec de nombreux paramètres optionnels.
8. **Classe imbriquée** `Combat.Bilan` (record : vainqueur, nombre de tours, dégâts totaux).
9. **Alternative « composition »** : réécris la partie « choix de l'attaque » avec une interface `StrategieAttaque` *possédée* par le combattant, au lieu de la méthode abstraite. Compare les deux conceptions : laquelle préfères-tu, et pourquoi ?

---

## 7. Mémo

### 7.1 Les bases de Java en 5 minutes

```java
// Types simples et constantes
int pv = 100;            long grand = 10_000_000_000L;      double ratio = 0.5;
boolean ko = false;      char lettre = 'x';                  String nom = "Ichigo";
final int PV_MAX = 100;                    // constante locale : impossible de la réaffecter
var liste = new ArrayList<String>();       // `var` : le compilateur devine le type

// Opérateurs et pièges
int a = 7 / 2;         // 3     (division ENTIÈRE)
int b = 7 % 2;         // 1     (reste)
double c = 7 / 2.0;    // 3.5
a++;  a += 2;                                // incrément, opérateurs composés
boolean ok = (pv > 0) && !ko;                // && (et)   || (ou)   ! (non)

// Conditions
if (pv <= 0) {
    // K.O.
} else if (pv < 20) {
    // blessé
} else {
    // en forme
}
String etat = (pv == 0) ? "K.O." : "en vie";                      // ternaire
String libelle = switch (etat) { case "K.O." -> "tombé"; default -> "debout"; };   // switch moderne

// Boucles
for (int i = 0; i < 3; i++) { /* ... */ }
for (String n : liste) { /* for-each */ }
while (pv > 0) { pv -= 10; }

// Méthodes
static int additionner(int x, int y) { return x + y; }     // renvoie un int
static void saluer(String qui) { System.out.println("Bonjour " + qui); }   // ne renvoie rien

// Tableaux et listes
int[] degats = {10, 20, 30};   degats[0];   degats.length;
List<String> noms = new ArrayList<>();
noms.add("Rukia");   noms.get(0);   noms.size();   noms.contains("Rukia");   noms.remove("Rukia");

// Chaînes
nom.length();  nom.toUpperCase();  nom.isBlank();  nom.strip();  nom.contains("ch");
"Ichigo".equals(nom);                    // ✔ pour comparer des chaînes (jamais ==)
String.format("%s a %d PV (%.1f %%)", nom, pv, 12.5);     // %s texte  %d entier  %.1f décimal

// Math
Math.max(a, b);   Math.min(a, b);   Math.abs(-3);
```

### 7.2 Anatomie d'une classe *(exemple sans rapport avec le projet)*

```java
public class Potion {

    private final String nom;          // attribut privé et final (non modifiable)
    private int charges;               // attribut privé, modifiable (par la classe seule)

    public Potion(String nom, int charges) {         // constructeur : même nom que la classe, pas de type de retour
        if (charges < 0) {
            throw new IllegalArgumentException("Charges négatives");
        }
        this.nom = nom;                                // this = « cet objet-ci »
        this.charges = charges;
    }

    public String getNom() { return nom; }             // accesseur (getter)

    public boolean boire() {                           // comportement qui protège la règle
        if (charges == 0) {
            return false;
        }
        charges--;
        return true;
    }

    @Override
    public String toString() { return nom + " (" + charges + ")"; }
}

Potion soin = new Potion("Soin", 3);     // instanciation : on crée un objet
soin.boire();                             // appel de méthode sur l'objet
```

### 7.3 Visibilité

| Modificateur | La classe | Le package | Les classes filles | Tout le monde |
|---|:-:|:-:|:-:|:-:|
| `private` | ✔ | ✘ | ✘ | ✘ |
| *(rien)* — « package-private » | ✔ | ✔ | ✘ | ✘ |
| `protected` | ✔ | ✔ | ✔ | ✘ |
| `public` | ✔ | ✔ | ✔ | ✔ |

### 7.4 API utiles

| Besoin | Outil |
|---|---|
| refuser `null` | `Objects.requireNonNull(valeur, "message")` |
| texte vide ou que des espaces | `texte == null \|\| texte.isBlank()` |
| retirer les espaces autour | `texte.strip()` |
| liste non modifiable (copie) | `List.copyOf(maListe)` · `List.of(a, b, c)` |
| filtrer une liste | `liste.stream().filter(x -> condition).toList()` |
| premier élément (peut manquer) | `stream.findFirst()` → `Optional` |
| valeur **peut-être** absente | `Optional<T>` : `isPresent()`, `isEmpty()`, `ifPresent(...)`, `map(...)`, `orElse(...)`, `orElseThrow()` |
| trier | `Comparator.comparingInt(X::getY).reversed().thenComparing(X::getNom)` |
| convertir un enum | `valeur.name()`, `valeur.ordinal()`, `MonEnum.values()`, `MonEnum.valueOf("NOM")` |
| comparer des enums | `==` ; l'ordre : `a.compareTo(b)` |
| type d'un objet | `objet.getClass()` · `objet.getClass().getSimpleName()` |

### 7.5 JUnit 6 — aide-mémoire

```java
package com.bleachsim.modele;

import static org.junit.jupiter.api.Assertions.*;       // assertEquals, assertTrue, assertThrows…

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PotionTest {                         // pas de « public » : package-private suffit

    private Potion potion;

    @BeforeEach                            // s'exécute AVANT CHAQUE test : un état neuf à chaque fois
    void preparer() {
        potion = new Potion("Soin", 1);
    }

    @Test
    void boireUneFoisFonctionne() {
        assertTrue(potion.boire());        // la valeur attendue, puis la valeur obtenue : assertEquals(attendu, obtenu)
        assertFalse(potion.boire());       // plus de charge
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -50})         // le même test, plusieurs valeurs
    void refuseDesChargesNegatives(int charges) {
        assertThrows(IllegalArgumentException.class, () -> new Potion("Soin", charges));
    }
}
```

| Assertion | Vérifie que… |
|---|---|
| `assertEquals(attendu, obtenu)` | les deux valeurs sont égales (`equals`) |
| `assertTrue(cond)` / `assertFalse(cond)` | la condition est vraie / fausse |
| `assertThrows(X.class, () -> code)` | le code lève une exception de type `X` |
| `assertSame(a, b)` | `a` et `b` sont **le même objet** |
| `assertNotEquals(a, b)` | `a` et `b` sont différents |

**Lancer** : `mvn test` · une classe : `mvn test -Dtest=PotionTest` · ou la vue **Testing** de VS Code.

### 7.6 Concepts en une phrase

| Concept | En une phrase |
|---|---|
| Template Method | la classe mère écrit l'algorithme (`final`) et laisse les filles fournir **une pièce** |
| Composition | « a-un » : un objet **contient** un autre |
| Polymorphisme | un même appel, des comportements **différents** selon le vrai type |
| Injection de dépendance | on **fournit** à un objet ce dont il a besoin, il ne le fabrique pas |
| Immuabilité | un objet qui ne change plus après sa création : sûr, simple à raisonner |
| Principe ouvert/fermé | on **ajoute** du code pour étendre, on ne **modifie** pas l'existant |

---

➡️ Quand tu as **terminé** (ou que tu bloques vraiment) : `02-correction-simulateur-bleach.md`.

Bon courage — et que ton reiatsu soit avec toi ! ⚔️
