# 🧰 00 — Installation & outils

> **Projet** : Simulateur de combat Bleach (Java · POO) · **Éditeur** : VS Code · **Build** : Maven
> **Versions relevées le 27 novembre 2026** sur les sites officiels. Revérifie-les le jour où tu installes (liens en fin de fichier).

📁 Série de fichiers : **`00-installation-et-outils.md` (ce fichier)** · `01-guide-simulateur-bleach.md` (le projet, version guide) · `02-correction-simulateur-bleach.md` (la correction — à ouvrir en dernier).

---

## 1. Ce qu'il faut installer

| # | Outil | Version à installer | LTS ? | Rôle |
|---|-------|---------------------|-------|------|
| 1 | **JDK** (Java Development Kit) — distribution *Eclipse Temurin* (ou Oracle JDK) | **Java 25**, mise à jour **25.0.5** (oct. 2026) | ✅ **LTS** | `javac` pour compiler, `java` pour exécuter |
| 2 | **Visual Studio Code** | **1.147** (18 nov. 2026) | ❌ pas de LTS : prends la « Stable » | l'éditeur |
| 3 | **Apache Maven** | **3.10.2** | ❌ pas de LTS (la branche 3.9.x, en 3.9.16, est encore maintenue) | build, dépendances, lancement des tests |
| 4 | **Git** | **2.56.0** | ❌ pas de LTS | historique du projet (1 commit par étape) |
| 5 | **JUnit Jupiter** *(bibliothèque : Maven la télécharge, rien à installer)* | **6.1.3** | ❌ | tests unitaires |
| 6 | Plugins Maven *(déclarés dans le `pom.xml`)* | `maven-compiler-plugin` **3.15.0** · `maven-surefire-plugin` **3.6.1** | – | compiler / lancer les tests |

### À retenir sur les versions

- **LTS** = *Long-Term Support* : une version de Java maintenue longtemps. **Java 25 est la LTS actuelle.** Java 27 existe déjà mais n'est **pas** une LTS : ne l'utilise pas pour apprendre. La prochaine LTS est attendue en septembre 2027.
- **Maven 4** est encore en *release candidate* (4.0.0-rc-7) : reste sur la 3.10.2.
- **JUnit 6.2.0** n'est qu'en *milestone* : prends la 6.1.3 (stable).
- VS Code, Maven et Git n'ont pas de « LTS » : la règle est *dernière version stable*.
- Ne confonds pas **JRE** (exécute seulement) et **JDK** (compile **et** exécute) : il te faut le **JDK**.

---

## 2. Installation pas à pas

### 2.1 Windows (PowerShell)

```powershell
winget install --id Git.Git -e --source winget
winget install --id Microsoft.VisualStudioCode -e
winget search Temurin
winget install --id EclipseAdoptium.Temurin.25.JDK -e
```

- Si l'identifiant du JDK 25 est différent, prends celui affiché par `winget search Temurin`.
- **Ferme et rouvre le terminal** après chaque installation (le `PATH` n'est relu qu'au démarrage).
- Avec l'installeur graphique de Temurin, coche *Set JAVA_HOME variable* et *Add to PATH*.

**Maven sur Windows** (installation manuelle) :

1. Télécharge l'archive *Binary zip* `apache-maven-3.10.2-bin.zip` sur <https://maven.apache.org/download.cgi>.
2. Décompresse-la, par exemple dans `C:\tools\apache-maven-3.10.2`.
3. Ajoute `C:\tools\apache-maven-3.10.2\bin` à la variable d'environnement `Path`.
4. Vérifie que `JAVA_HOME` pointe sur le dossier du JDK 25.
5. Rouvre un terminal, puis `mvn -v`.

### 2.2 macOS / Linux / WSL (avec SDKMAN!)

[SDKMAN!](https://sdkman.io) installe et change de version de Java et de Maven en une commande, sans toucher au système.

```bash
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"

sdk list java                    # repère la ligne « 25.x.x » de la distribution Temurin (tem)
sdk install java 25.0.5-tem      # adapte l'identifiant à celui affiché par la commande précédente
sdk install maven                # dernière version stable proposée
```

Git : `brew install git` (macOS) ou `sudo apt install git` (Debian/Ubuntu).
VS Code : <https://code.visualstudio.com/download> (ou `brew install --cask visual-studio-code`).

### 2.3 Vérifier que tout fonctionne

```bash
java -version      # doit afficher une version 25.0.x
javac -version     # javac 25.0.x  (si « command not found » : tu as un JRE, pas un JDK)
mvn -v             # Apache Maven 3.10.x ... et « Java version: 25.0.x »
git --version      # git version 2.56.x
code --version     # 1.147.x
```

Configure Git une fois pour toutes (nécessaire pour commiter) :

```bash
git config --global user.name "Ton Nom"
git config --global user.email "ton.email@exemple.fr"
git config --global init.defaultBranch main
```

---

## 3. VS Code : extensions et réglages

### 3.1 Les extensions

| Priorité | Extension | Identifiant | Pourquoi |
|----------|-----------|-------------|----------|
| ⭐ indispensable | **Extension Pack for Java** (Microsoft) | `vscjava.vscode-java-pack` | Le socle : support du langage Java, débogueur, lanceur de tests, Maven, gestion de projet. Un seul clic installe aussi les extensions listées juste après. |
| ↳ incluses dans le pack | Language Support for Java™ by Red Hat · Debugger for Java · Test Runner for Java · Maven for Java · Project Manager for Java | `redhat.java` · `vscjava.vscode-java-debug` · `vscjava.vscode-java-test` · `vscjava.vscode-maven` · `vscjava.vscode-java-dependency` | Liste indicative : elle évolue avec le pack, regarde l'onglet *Extension Pack* de sa fiche. |
| 👍 recommandée | **Checkstyle for Java** | `shengchen.vscode-checkstyle` | Vérifie le style (nommage, accolades, Javadoc) en direct. |
| 👍 recommandée | **SonarQube for IDE** (ex-SonarLint) | `SonarSource.sonarlint-vscode` | Détecte bugs, vulnérabilités et « code smells » (code trop complexe, littéraux répétés…) pendant que tu tapes. |
| 👍 recommandée | **Error Lens** | `usernamehw.errorlens` | Affiche l'erreur à côté de la ligne fautive. |
| 👍 recommandée | **Todo Tree** | `Gruntfuggly.todo-tree` | Liste tous les `// TODO` du squelette : ta feuille de route. |
| 👍 recommandée | **Markdown Preview Mermaid Support** | `bierner.markdown-mermaid` | Affiche les diagrammes UML (Mermaid) des guides dans l'aperçu Markdown. |
| 👍 recommandée | **Markdown All in One** | `yzhang.markdown-all-in-one` | Sommaire, raccourcis, cases à cocher pour tes notes de réflexion. |
| 👍 recommandée | **Code Spell Checker** + dictionnaire français | `streetsidesoftware.code-spell-checker` · `streetsidesoftware.code-spell-checker-french` | Repère les fautes dans les noms et les commentaires. |
| 👍 recommandée | **EditorConfig for VS Code** | `EditorConfig.EditorConfig` | Applique le fichier `.editorconfig` du projet. |
| ➕ optionnelle | **GitLens** | `eamodio.gitlens` | Historique Git enrichi (qui a changé quoi, quand). |
| ➕ optionnelle | **Git Graph** | `mhutchie.git-graph` | Visualise tes commits sous forme de graphe. |
| ➕ optionnelle | **Draw.io Integration** | `hediet.vscode-drawio` | Dessine ton diagramme de classes dans un fichier `.drawio`. |
| ➕ optionnelle | **Material Icon Theme** | `PKief.material-icon-theme` | Icônes de fichiers plus lisibles. |

> 🎓 **Conseil d'apprentissage** : pendant que tu apprends, **n'active pas** les assistants qui écrivent le code à ta place (GitHub Copilot et équivalents). Tu progresses en écrivant, pas en validant des suggestions. Le réglage `editor.inlineSuggest.enabled: false` ci-dessous coupe les suggestions « fantômes ».

Installation en ligne de commande (toutes d'un coup) :

```bash
code --install-extension vscjava.vscode-java-pack
code --install-extension shengchen.vscode-checkstyle
code --install-extension SonarSource.sonarlint-vscode
code --install-extension usernamehw.errorlens
code --install-extension Gruntfuggly.todo-tree
code --install-extension bierner.markdown-mermaid
code --install-extension yzhang.markdown-all-in-one
code --install-extension streetsidesoftware.code-spell-checker
code --install-extension streetsidesoftware.code-spell-checker-french
code --install-extension EditorConfig.EditorConfig
code --install-extension eamodio.gitlens
```

### 3.2 Les fichiers `.vscode` du projet

**`.vscode/extensions.json`** : VS Code proposera d'installer ces extensions à l'ouverture du dossier.

```json
{
  "recommendations": [
    "vscjava.vscode-java-pack",
    "shengchen.vscode-checkstyle",
    "SonarSource.sonarlint-vscode",
    "usernamehw.errorlens",
    "Gruntfuggly.todo-tree",
    "streetsidesoftware.code-spell-checker",
    "streetsidesoftware.code-spell-checker-french",
    "EditorConfig.EditorConfig",
    "yzhang.markdown-all-in-one",
    "bierner.markdown-mermaid",
    "eamodio.gitlens"
  ]
}
```

**`.vscode/settings.json`** :

```json
{
  "editor.formatOnSave": true,
  "editor.rulers": [100],
  "editor.inlineSuggest.enabled": false,
  "files.encoding": "utf8",
  "files.eol": "\n",
  "files.insertFinalNewline": true,
  "files.trimTrailingWhitespace": true,
  "java.configuration.updateBuildConfiguration": "automatic",
  "java.saveActions.organizeImports": true,
  "cSpell.language": "en,fr"
}
```

### 3.3 Les gestes utiles pour Java dans VS Code

- ▶ **Run / Debug** : les liens cliquables apparaissent au-dessus de `main` et de chaque test.
- 🧪 **Vue « Testing »** (icône éprouvette) : lance un test, une classe ou tous les tests, avec le résultat vert/rouge.
- 🗂️ Vues **Java Projects** et **Maven** : structure du projet, lancement des commandes Maven en un clic.
- `F12` aller à la définition · `Maj+F12` voir les références · `F2` renommer partout · `Ctrl+.` (⌘`.` sur Mac) actions rapides (créer une méthode, implémenter les méthodes abstraites, ajouter un import…).
- Éditeur qui affiche de fausses erreurs ? `Ctrl+Maj+P` → **Java: Clean Java Language Server Workspace** → *Restart and delete*.

---

## 4. Créer le projet

### 4.1 Arborescence cible

```text
bleach-sim/
├── pom.xml
├── .gitignore
├── .editorconfig
├── .vscode/
│   ├── extensions.json
│   └── settings.json
├── docs/
│   └── reflexion.md              ← tes réponses de la phase de réflexion (guide, partie 2)
└── src/
    ├── main/java/com/bleachsim/
    │   ├── Main.java
    │   ├── modele/
    │   ├── exception/
    │   ├── combat/
    │   └── fabrique/
    └── test/java/com/bleachsim/
        ├── modele/
        └── combat/
```

> Pourquoi cette organisation ? Un **package par responsabilité** (`modele`, `exception`, `combat`, `fabrique`) et le même découpage dans `src/test`. Maven attend exactement cette structure (`src/main/java`, `src/test/java`).

### 4.2 Créer les dossiers

**macOS / Linux / WSL / Git Bash :**

```bash
mkdir bleach-sim && cd bleach-sim
mkdir -p .vscode docs
mkdir -p src/main/java/com/bleachsim/modele src/main/java/com/bleachsim/exception \
         src/main/java/com/bleachsim/combat src/main/java/com/bleachsim/fabrique
mkdir -p src/test/java/com/bleachsim/modele src/test/java/com/bleachsim/combat
git init
```

**Windows (PowerShell) :**

```powershell
mkdir bleach-sim; cd bleach-sim
mkdir .vscode, docs
mkdir src/main/java/com/bleachsim/modele, src/main/java/com/bleachsim/exception, src/main/java/com/bleachsim/combat, src/main/java/com/bleachsim/fabrique
mkdir src/test/java/com/bleachsim/modele, src/test/java/com/bleachsim/combat
git init
```

Ouvre ensuite le dossier `bleach-sim` dans VS Code (`code .`).

### 4.3 `pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <groupId>com.bleachsim</groupId>
  <artifactId>bleach-sim</artifactId>
  <version>1.0.0-SNAPSHOT</version>
  <name>Simulateur de combat Bleach</name>

  <properties>
    <!-- Java 25 (LTS) : le compilateur refuse tout ce qui n'existe pas en Java 25 -->
    <maven.compiler.release>25</maven.compiler.release>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <junit.version>6.1.3</junit.version>
  </properties>

  <dependencies>
    <!-- JUnit Jupiter : API de test + moteur d'exécution + tests paramétrés -->
    <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter</artifactId>
      <version>${junit.version}</version>
      <scope>test</scope>
    </dependency>
  </dependencies>

  <build>
    <plugins>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-compiler-plugin</artifactId>
        <version>3.15.0</version>
        <configuration>
          <showWarnings>true</showWarnings>
          <compilerArgs>
            <!-- Affiche tous les avertissements : apprends à les lire, ils t'enseignent beaucoup -->
            <arg>-Xlint:all</arg>
          </compilerArgs>
        </configuration>
      </plugin>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-surefire-plugin</artifactId>
        <version>3.6.1</version>
      </plugin>
    </plugins>
  </build>
</project>
```

Ce que dit ce fichier :
- `maven.compiler.release` = **25** : on compile pour Java 25 et le compilateur refuse tout ce qui n'y existe pas.
- **une seule dépendance**, JUnit Jupiter, limitée au scope `test` (elle n'est pas livrée avec le programme).
- `-Xlint:all` : le compilateur te signale tous les avertissements. Lis-les : ce sont des cours gratuits.
- Les versions des deux plugins sont **fixées** : un build reproductible ne dépend pas de ce que Maven choisit ce jour-là.

### 4.4 `.gitignore` et `.editorconfig`

**`.gitignore`**

```gitignore
# Maven
target/

# VS Code : on partage seulement la configuration utile
.vscode/*
!.vscode/settings.json
!.vscode/extensions.json

# Autres éditeurs / système
.idea/
*.iml
.classpath
.project
.settings/
.DS_Store

# Fichiers générés
*.class
*.log
```

**`.editorconfig`**

```ini
root = true

[*]
charset = utf-8
end_of_line = lf
insert_final_newline = true
trim_trailing_whitespace = true
indent_style = space
indent_size = 4

[*.{xml,json,yml,yaml}]
indent_size = 2

[*.md]
trim_trailing_whitespace = false
```

### 4.5 Le test de fumée (vérifier toute la chaîne d'un coup)

**`src/main/java/com/bleachsim/Main.java`**

```java
package com.bleachsim;

public class Main {

    public static void main(String[] args) {
        System.out.println("Bleach Sim : environnement OK (Java " + Runtime.version().feature() + ")");
    }
}
```

**`src/test/java/com/bleachsim/FumeeTest.java`**

```java
package com.bleachsim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FumeeTest {

    @Test
    void laChaineDOutilsFonctionne() {
        assertEquals(4, 2 + 2);
    }
}
```

```bash
mvn clean test                                # doit finir par BUILD SUCCESS et « Tests run: 1 »
mvn -q compile
java -cp target/classes com.bleachsim.Main    # Bleach Sim : environnement OK (Java 25)
```

Si ces trois commandes passent, ton environnement est prêt. Supprime `FumeeTest.java` (ou garde-le, il est inoffensif), puis fais ton premier commit :

```bash
git add .
git commit -m "chore: initialise le projet Maven (Java 25, JUnit 6)"
```

---

## 5. Les commandes du quotidien

| Je veux… | Commande |
|----------|----------|
| Compiler | `mvn -q compile` |
| Lancer **tous** les tests | `mvn test` |
| Lancer **une classe** de test | `mvn test -Dtest=CombattantTest` |
| Lancer **une méthode** de test | `mvn test -Dtest=CombattantTest#unNouveauCombattantEstEnPleineForme` |
| Repartir de zéro | `mvn clean` |
| Exécuter le programme | `java -cp target/classes com.bleachsim.Main` |
| Voir ce qui a changé | `git status` puis `git diff` |
| Commiter une étape | `git add .` puis `git commit -m "feat: étape 3 - Combattant"` |
| Relire l'historique | `git log --oneline` |

**Messages de commit** (convention simple) : `feat:` (nouvelle fonctionnalité) · `test:` (tests) · `refactor:` (réorganisation sans changer le comportement) · `docs:` (documentation) · `chore:` (outillage).

---

## 6. Dépannage

| Symptôme | Cause probable | Solution |
|----------|----------------|----------|
| `javac` introuvable | JRE installé au lieu du JDK, ou `PATH` pas relu | Installe le **JDK**, rouvre le terminal, vérifie `JAVA_HOME` |
| `mvn` introuvable | le dossier `bin` de Maven n'est pas dans le `PATH` | Ajoute-le (voir 2.1) ou installe via SDKMAN! |
| `release version 25 not supported` | Maven utilise un JDK plus ancien | `mvn -v` affiche le JDK utilisé ; règle `JAVA_HOME` sur le JDK 25 |
| `Could not transfer artifact …` | pas de réseau, ou proxy | Vérifie ta connexion ; configure le proxy dans `~/.m2/settings.xml` |
| Fausses erreurs rouges dans VS Code | cache du serveur Java | *Java: Clean Java Language Server Workspace* (voir 3.3) |
| VS Code ne trouve pas le bon JDK | plusieurs JDK installés | Règle `java.jdt.ls.java.home` (le serveur de langage Java veut un JDK récent, 21 ou plus : le JDK 25 convient) |
| Les tests n'apparaissent pas dans la vue *Testing* | projet non importé | Ouvre le dossier qui contient le `pom.xml` et attends la fin de l'import (barre d'état en bas) |
| Accents illisibles ou `?` à la place de « ō » (`Had?`) dans la console Windows | encodage de la console | `Main` passe déjà la console en UTF-8 au démarrage ; sinon `chcp 65001` (cmd) ou `[Console]::OutputEncoding = [Text.Encoding]::UTF8` (PowerShell) |

---

## 7. Sources officielles (pour vérifier les versions)

- JDK : <https://www.oracle.com/java/technologies/downloads/> · distribution Temurin : <https://adoptium.net>
- VS Code : <https://code.visualstudio.com/updates>
- Maven : <https://maven.apache.org/download.cgi>
- Git : <https://git-scm.com/downloads>
- JUnit : <https://docs.junit.org> (notes de version)
- Extension Pack for Java : <https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack>
- SonarQube for IDE (VS Code) : <https://docs.sonarsource.com/sonarqube-for-vs-code>

➡️ **Suite** : ouvre `01-guide-simulateur-bleach.md`.
