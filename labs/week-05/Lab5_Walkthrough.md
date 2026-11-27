# Lab 5 – Walkthrough: alle Schritte und Commands erklärt

Ergebnis: https://github.com/simeonjovicic/hello-greenfield (public, 4 Commits, nur du als Autor und Collaborator)

Ordnerstruktur danach:

```
labs/week-05/
├── Lab_5-_Starting_a_Greenfield_Project_with_Git.docx   # Angabe
├── hello-greenfield.zip                                 # Starter-Projekt vom Moodle
├── hello-greenfield/                                    # eigenes Git-Repo (→ GitHub)
├── Lab5_Answers.md                                      # Antworten Q1–Q3 (Englisch, zum Abgeben)
└── Lab5_Walkthrough.md                                  # diese Datei
```

`hello-greenfield/` ist ein **eigenes** Git-Repository mit eigenem `.git`-Ordner, das zufällig in
deinem Labs-Repo liegt. Git-Befehle, die du *in* `hello-greenfield/` ausführst, betreffen nur dieses
Repo. Die Antworten liegen bewusst *außerhalb*, damit sie nicht auf GitHub landen.

---

## Setup – Starter-Projekt holen und bauen

```bash
cd labs/week-05
unzip hello-greenfield.zip
cd hello-greenfield
```

`unzip` entpackt das Archiv. Es entsteht der Ordner `hello-greenfield/` mit:

```
pom.xml                                            # Maven-Konfiguration
README.md
src/main/java/uk/ac/lancashire/co3408/App.java     # das Programm
src/test/java/uk/ac/lancashire/co3408/AppTest.java # JUnit-Test
```

### Maven

Du hast kein `mvn` im Terminal (`which mvn` → nichts gefunden). IntelliJ bringt aber ein eigenes
Maven mit, und das hab ich direkt aufgerufen:

```bash
"/Applications/IntelliJ IDEA.app/Contents/plugins/maven-plugin/lib/maven3/bin/mvn" package
```

Das macht dasselbe wie `mvn package` auf dem Angabeblatt. Wenn du `mvn` in Zukunft direkt tippen
willst: `brew install maven`.

`mvn package` läuft die Maven-Phasen der Reihe nach durch:
1. **compile**: kompiliert `src/main/java` nach `target/classes`
2. **test**: kompiliert und startet `AppTest` (JUnit). Schlägt ein Test fehl, bricht der Build ab.
3. **package**: packt alles in `target/hello-greenfield-1.0.0.jar`

```bash
java -jar target/hello-greenfield-1.0.0.jar
# Hello, World!
```

`java -jar` startet die Jar-Datei. Welche Klasse die `main`-Methode hat, steht im Manifest der Jar.
Das konfiguriert das `maven-jar-plugin` in der `pom.xml` (`<mainClass>uk.ac.lancashire.co3408.App</mainClass>`).

> **Ab hier gibt es einen `target/`-Ordner.** Der ist wichtig für Task 1.

**In IntelliJ:** *File → Open →* den Ordner `hello-greenfield` wählen, dann wird er als
Maven-Projekt erkannt. Zum Ausführen `App.java` öffnen und auf den grünen Play-Pfeil neben `main`
klicken. Maven-Befehle findest du rechts im *Maven*-Tool-Window (*Lifecycle → package*).

---

## Task 1 – Ordner zum Git-Repository machen

### 1. Repository anlegen

```bash
git init -b main
git status
```

- `git init` legt den versteckten Ordner `.git/` an. Darin liegt die komplette Versionsgeschichte.
  Ab jetzt ist der Ordner ein Repository.
- `-b main` heißt der erste Branch `main` (ohne das Flag wäre es je nach Git-Konfiguration `master`).
- `git status` zeigt, was Git sieht:

```
No commits yet
Untracked files:
	README.md
	pom.xml
	src/
	target/
```

„Untracked“ heißt: die Dateien liegen im Ordner, aber Git verfolgt sie noch nicht. `target/` ist
Build-Output und soll **nie** ins Repo (siehe Q1).

### 2. `.gitignore` anlegen

Die Datei `.gitignore` mit genau den Zeilen vom Blatt:

```
target/        # Maven Build-Output
.idea/         # IntelliJ-Projekteinstellungen
*.iml          # IntelliJ-Moduldatei
.classpath     # Eclipse
.project       # Eclipse
.settings/     # Eclipse
```

(Die Kommentare hier sind nur zur Erklärung, in der echten Datei stehen nur die Muster.)

Angelegt hab ich sie mit:

```bash
printf 'target/\n.idea/\n*.iml\n.classpath\n.project\n.settings/\n' > .gitignore
git status
```

`printf … > .gitignore` schreibt den Text in die Datei, `\n` ist ein Zeilenumbruch. Im Editor neu
anlegen wäre genau dasselbe.

Danach `git status`: `target/` ist weg, dafür taucht `.gitignore` selbst auf:

```
Untracked files:
	.gitignore
	README.md
	pom.xml
	src/
```

### 3. Die zwei ersten Commits

```bash
git add .gitignore
git commit -m "chore: add .gitignore"
```

- `git add <datei>` legt die Datei in die **Staging Area**. Das ist die Liste dessen, was im
  nächsten Commit landet.
- `git commit -m "…"` speichert alles aus der Staging Area als neuen Commit mit dieser Nachricht.
- `chore:` ist ein Präfix aus *Conventional Commits*. Es steht für eine Wartungsarbeit, kein Feature.

```bash
git add .
git status          # Kontrolle: kein target/ in der Liste
git commit -m "feat: add hello world starter project"
git log --oneline
```

- `git add .` staged **alles** im aktuellen Ordner, außer dem, was `.gitignore` ausschließt.
- `git status` hat vor dem Commit gezeigt:

```
Changes to be committed:
	new file:   README.md
	new file:   pom.xml
	new file:   src/main/java/uk/ac/lancashire/co3408/App.java
	new file:   src/test/java/uk/ac/lancashire/co3408/AppTest.java
```

  Kein `target/`, die Ignore-Regel greift also.
- `feat:` steht für ein neues Feature.
- `git log --oneline` zeigt die History, eine Zeile pro Commit (neuester oben):

```
fb59198 feat: add hello world starter project
4db41ae chore: add .gitignore
```

---

## Task 2 – Feature auf einem Branch (`git switch`)

### 1. Branch anlegen

```bash
git branch                         # * main
git switch -c feature/greet-by-name
git branch                         # * feature/greet-by-name
                                   #   main
```

- `git branch` listet alle lokalen Branches auf, `*` markiert den aktuellen.
- `git switch -c <name>` legt einen neuen Branch an (`-c` = create) und wechselt gleich darauf.
  Der neue Branch zeigt zunächst auf denselben Commit wie `main`.
- Ein Branch ist nur ein **Zeiger auf einen Commit**. Neue Commits schieben diesen Zeiger weiter,
  `main` bleibt stehen.

### 2. `App.java` ändern

Vorher:

```java
public static void main(String[] args) {
    System.out.println(greet("World"));
}
```

Nachher:

```java
public static void main(String[] args) {
    String name = (args.length > 0) ? args[0] : "World";
    System.out.println(greet(name));
}
```

`args` sind die Kommandozeilenargumente. Wenn eins übergeben wird, wird es als Name verwendet,
sonst `"World"` (ternärer Operator `bedingung ? a : b`).

### 3. Bauen, testen, committen

```bash
mvn package
java -jar target/hello-greenfield-1.0.0.jar Simeon   # Hello, Simeon!
java -jar target/hello-greenfield-1.0.0.jar          # Hello, World!  (Default funktioniert noch)
git status
git diff
git add src/main/java/uk/ac/lancashire/co3408/App.java
git commit -m "feat: greet the name given on the command line"
```

- Auf dem Blatt steht `Asia`, ich hab `Simeon` genommen, wie verlangt („with your own name“).
- `git status` zeigt `modified: src/main/java/.../App.java` unter „Changes not staged for commit“:
  die Datei hat sich geändert, ist aber noch nicht gestaged.
- `git diff` zeigt die genaue Änderung (`-` = entfernte Zeile, `+` = neue Zeile):

```diff
     public static void main(String[] args) {
-        System.out.println(greet("World"));
+        String name = (args.length > 0) ? args[0] : "World";
+        System.out.println(greet(name));
     }
```

- Committet wird **nur** `App.java`, gezielt mit vollem Pfad statt `git add .`.

### 4. Zwischen Branches hin und her

```bash
git switch main
git log --oneline
git switch feature/greet-by-name
```

Auf `main` steht in `App.java` wieder `greet("World")`, und `git log` zeigt nur die 2 ersten Commits.
Zurück auf dem Feature-Branch ist die neue Version wieder da. Statt im Editor nachzuschauen hab ich
mit `grep -n "println" src/main/java/uk/ac/lancashire/co3408/App.java` die relevante Zeile angezeigt:

```
main:                  14:        System.out.println(greet("World"));
feature/greet-by-name: 15:        System.out.println(greet(name));
```

`git switch` tauscht die Dateien im Arbeitsordner gegen den Stand des Ziel-Branches aus. Die
Änderung ist nicht weg, sie liegt im Commit auf dem Feature-Branch (siehe Q2).

> In IntelliJ siehst du das live: die Datei im Editor ändert sich beim Branch-Wechsel von selbst.

### 5. Mergen und Branch löschen

```bash
git switch main
git merge feature/greet-by-name
git branch -d feature/greet-by-name
git log --oneline
```

Ausgabe von `git merge`:

```
Updating fb59198..876b033
Fast-forward
 src/main/java/uk/ac/lancashire/co3408/App.java | 3 ++-
```

- `git merge <branch>` holt die Commits von `<branch>` in den aktuellen Branch (`main`).
- **Fast-forward:** Auf `main` ist seit dem Abzweigen nichts passiert, deshalb schiebt Git den
  `main`-Zeiger einfach auf den neuesten Commit des Feature-Branches. Ein Merge-Commit ist nicht nötig.
- `git branch -d` löscht den Branch-Zeiger. Die Commits bleiben, weil `main` jetzt auf sie zeigt.
  `-d` (klein) löscht nur Branches, die schon gemergt sind, als Schutz vor Datenverlust.
  `-D` (groß) würde auch ungemergte Branches löschen.

```
876b033 feat: greet the name given on the command line
fb59198 feat: add hello world starter project
4db41ae chore: add .gitignore
```

---

## Task 3 – Dasselbe mit `git checkout`

`git checkout` ist der ältere Allzweck-Befehl. `git switch` (seit Git 2.23) kann nur Branches
wechseln und ist deshalb eindeutiger. Die beiden Varianten entsprechen sich so:

| neu                   | alt                     |
|-----------------------|-------------------------|
| `git switch -c <name>`| `git checkout -b <name>`|
| `git switch <name>`   | `git checkout <name>`   |

### 1. Docs-Branch

```bash
git checkout -b docs/how-to-run
```

### 2. README erweitern und committen

Am Ende von `README.md` hab ich mit einem Heredoc (`cat >> README.md <<'EOF' … EOF`) angehängt.
`>>` hängt an, `>` würde die Datei überschreiben. Im Editor ans Ende schreiben wäre dasselbe.

````markdown
## How to build and run

Compile, test and build the jar, then run it:

```
mvn package
java -jar target/hello-greenfield-1.0.0.jar
```

This prints `Hello, World!`. You can also pass a name to the program as the first
command-line argument and it will greet that name instead:

```
java -jar target/hello-greenfield-1.0.0.jar Simeon      # Hello, Simeon!
```
````

```bash
git status                 # modified: README.md
git add README.md
git commit -m "docs: add build and run instructions"
```

`docs:` steht für eine reine Dokumentationsänderung.

### 3. Zurück, mergen, aufräumen

```bash
git checkout main
git merge docs/how-to-run          # wieder Fast-forward
git branch -d docs/how-to-run
git log --oneline
git status                         # nothing to commit, working tree clean
```

```
53683e9 docs: add build and run instructions
876b033 feat: greet the name given on the command line
fb59198 feat: add hello world starter project
4db41ae chore: add .gitignore
```

Vier Commits, wie verlangt.

---

## Task 4 – Auf GitHub veröffentlichen

### 1. Leeres Repo auf GitHub anlegen

Auf dem Blatt steht: im Browser *New repository* klicken, `hello-greenfield` als Namen und **kein**
README, `.gitignore` oder Licence ankreuzen. Ich hab dasselbe mit der GitHub-CLI gemacht (du bist
mit `gh` schon eingeloggt):

```bash
gh repo view simeonjovicic/hello-greenfield   # Kontrolle vorher: existiert noch nicht
gh repo create hello-greenfield --public
```

`gh repo create` ohne weitere Optionen legt ein **komplett leeres** Repo an, genau wie das Formular
ohne Häkchen. Warum leer: siehe Q3.

### 2. Remote verbinden und pushen

```bash
git remote add origin https://github.com/simeonjovicic/hello-greenfield.git
git remote -v
git push -u origin main
```

- `git remote add origin <url>` speichert die GitHub-Adresse unter dem Kurznamen `origin`.
  `origin` ist nur die Konvention für das Haupt-Remote.
- `git remote -v` zeigt die gespeicherten Remotes (fetch = holen, push = hochladen):

```
origin	https://github.com/simeonjovicic/hello-greenfield.git (fetch)
origin	https://github.com/simeonjovicic/hello-greenfield.git (push)
```

- `git push -u origin main` lädt den Branch `main` mit allen Commits zu `origin` hoch.
  `-u` (= `--set-upstream`) merkt sich, dass dein lokales `main` zu `origin/main` gehört.
  Danach reicht einfach `git push` bzw. `git pull`.

```
 * [new branch]      main -> main
branch 'main' set up to track 'origin/main'.
```

### 3. Kontrolle auf GitHub

Statt im Browser hab ich über die GitHub-API geprüft:

```bash
gh api repos/simeonjovicic/hello-greenfield/commits --jq '...'        # Commits + Autor
gh api repos/simeonjovicic/hello-greenfield/contents --jq '.[].name'  # Dateien im Root
gh api repos/simeonjovicic/hello-greenfield/collaborators --jq '.[].login'
```

Ergebnis:
- **Commits:** alle 4, mit genau den Messages vom Blatt. Autor ist überall
  `simeonjovicic <simeon.jovicic@outlook.com>`, ohne `Co-Authored-By`-Zeilen.
- **Dateien:** `.gitignore`, `README.md`, `pom.xml`, `src`, also **kein `target/`**.
- **Collaborators:** nur `simeonjovicic`, es ist niemand anderes eingetragen.
- **Sichtbarkeit:** public.

---

## Cheat Sheet

| Befehl | Was er macht |
|---|---|
| `git init -b main` | neues Repo mit Branch `main` anlegen |
| `git status` | was ist geändert / gestaged / untracked |
| `git add <datei>` / `git add .` | Datei(en) für den nächsten Commit vormerken |
| `git commit -m "msg"` | gestagte Änderungen als Commit speichern |
| `git log --oneline` | History kompakt anzeigen |
| `git diff` | ungestagte Änderungen zeilenweise anzeigen |
| `git branch` | Branches auflisten |
| `git switch -c <b>` / `git checkout -b <b>` | Branch anlegen und wechseln |
| `git switch <b>` / `git checkout <b>` | Branch wechseln |
| `git merge <b>` | `<b>` in den aktuellen Branch mergen |
| `git branch -d <b>` | gemergten Branch löschen |
| `git remote add origin <url>` | Remote-Repo verbinden |
| `git remote -v` | Remotes anzeigen |
| `git push -u origin main` | hochladen und Upstream setzen |

## Hinweis zum Labs-Repo

`hello-greenfield/` (und `week-04/Simple-Java-Calculator/`) haben einen eigenen `.git`-Ordner.
Ein `git add .` im übergeordneten Labs-Repo würde sie nur als „embedded repository“ (Gitlink, ohne
Dateien) eintragen und eine Warnung ausgeben. Am besten trägst du sie in die `.gitignore` des
Labs-Repos ein:

```
labs/week-04/Simple-Java-Calculator/
labs/week-05/hello-greenfield/
```
