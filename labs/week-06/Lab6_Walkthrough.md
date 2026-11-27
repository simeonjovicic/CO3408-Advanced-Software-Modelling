# Lab 6 – Walkthrough: Concurrency in Java, alle Schritte erklärt

Ordnerstruktur:

```
labs/week-06/
├── Lab_6-_Exploring_Concurrency_in_Java(1).docx   # Angabe
├── Lab6_Answers.md                                 # Antworten (Englisch, zum Abgeben)
├── Lab6_Walkthrough.md                             # diese Datei
└── src/
    ├── HelloThreads.java       # Task 1 mit start()
    ├── HelloThreadsRun.java    # Task 1 mit run()
    ├── RaceDemo.java           # Task 2 (Race Condition)
    ├── RaceDemoSync.java       # Task 3 (synchronized)
    └── RaceDemoTimed.java      # "Finished early?" (3 Threads + Zeitmessung)
```

Statt den Code für jeden Schritt umzuschreiben, gibt es für jede Variante eine eigene Datei. So
kannst du alles jederzeit nochmal laufen lassen und vergleichen.

---

## Programme ausführen

### Im Terminal (so wie in der Angabe)

```bash
cd labs/week-06/src
java HelloThreads.java
```

Seit Java 11 kann `java` eine einzelne `.java`-Datei direkt starten: es kompiliert sie im
Speicher und führt sie aus, ohne dass eine `.class`-Datei entsteht. Darum braucht man kein `javac`.
Wichtig: Dateiname = Klassenname (`RaceDemo.java` → `public class RaceDemo`).

### In IntelliJ

1. *File → Open* → den Ordner `week-06` öffnen.
2. Rechtsklick auf `src` → *Mark Directory as → Sources Root* (falls der Ordner nicht schon blau ist).
3. Falls oben ein gelber Balken "Project JDK is not defined" erscheint: *Setup SDK* → JDK 25 wählen.
4. Datei öffnen → grüner Play-Pfeil neben `public static void main` → *Run*.

Mehrmals laufen lassen: einfach nochmal auf den Play-Pfeil (oder `Ctrl+R`).

---

## Task 1 – Zwei Threads gleichzeitig

### Was passiert im Code

```java
Runnable task = () -> { ... };
```

Ein `Runnable` ist einfach "ein Stück Arbeit", hier als Lambda geschrieben. Es zählt von 1 bis 5,
gibt jedes Mal den Namen des aktuellen Threads aus und schläft 200 ms (`Thread.sleep(200)`).
`Thread.currentThread().getName()` liefert den Namen des Threads, der den Code *gerade ausführt*.

```java
Thread a = new Thread(task, "Thread-A");
Thread b = new Thread(task, "Thread-B");
```

Zwei Thread-Objekte mit derselben Aufgabe und unterschiedlichen Namen. Hier läuft noch nichts.

```java
a.start();
b.start();
```

`start()` erzeugt einen echten neuen Thread und lässt `run()` des Runnables **in diesem neuen
Thread** laufen. `start()` kehrt sofort zurück, `main` wartet nicht.

### Ergebnis mit `start()`

Die Reihenfolge war in beiden Runs anders (Run 1: B zuerst, Run 2: A zuerst). Grund: der
**Scheduler** des Betriebssystems entscheidet, welcher Thread wann auf einem CPU-Kern läuft. Beide
Threads schlafen gleich lang und wachen fast gleichzeitig auf, wer dann zuerst druckt, ist Zufall.

"main finished starting threads" kommt *meistens* zuerst, weil `main` nach `start()` sofort
weitermacht, während die neuen Threads erst gestartet werden müssen. Garantiert ist das aber
nicht: in Run 2 kam "Thread-A count 1" sogar davor. Auch das ist schon ein kleines Race.

Das Programm läuft weiter, obwohl `main` fertig ist, weil die JVM erst beendet wird, wenn alle
normalen (nicht-Daemon-)Threads fertig sind.

### Ergebnis mit `run()` (`HelloThreadsRun.java`)

`run()` ist ein ganz normaler Methodenaufruf, es wird **kein** neuer Thread gestartet. Alles läuft
im `main`-Thread, darum steht in jeder Zeile "main count" und nicht "Thread-A". Zuerst zählt
`a.run()` komplett bis 5, dann `b.run()`, und erst dann kommt die "main finished"-Zeile.
Dauer ≈ 2 Sekunden statt ≈ 1 Sekunde.

**Merksatz:** `start()` = neuer Thread, parallel. `run()` = normaler Aufruf, sequenziell.

---

## Task 2 – Race Condition

```java
static int count = 0;
static void increment() { count++; }
```

Zwei Threads rufen je 100.000 Mal `increment()` auf → erwartet 200.000.

Meine Werte: **105746, 197325, 168634**, also jedes Mal falsch und jedes Mal anders.

### Warum?

`count++` sieht aus wie ein Befehl, sind aber drei Schritte:

1. `count` aus dem Speicher **lesen**
2. **1 addieren**
3. Ergebnis zurück **schreiben**

Wenn zwei Threads gleichzeitig dran sind:

| Thread 1 | Thread 2 | count |
|---|---|---|
| liest 500 | | 500 |
| | liest 500 | 500 |
| schreibt 501 | | 501 |
| | schreibt 501 | 501 |

Zwei Erhöhungen, aber der Zähler ist nur um 1 gestiegen: ein **Lost Update**. Das passiert
tausende Male, darum ist das Ergebnis zu niedrig. Das nennt man **Race Condition**: das Ergebnis
hängt davon ab, wer das "Rennen" um den Speicher gewinnt.

### `join()`

```java
t1.join(); t2.join();
```

`join()` heißt "warte, bis dieser Thread fertig ist". Ohne `join()` würde `main` den Wert sofort
nach dem Starten ausgeben, also 0 oder irgendeinen Zwischenstand, weil die Threads noch zählen.

---

## Task 3 – Fix mit `synchronized` (`RaceDemoSync.java`)

```java
static synchronized void increment() { count++; }
```

Ergebnis: **200000, 200000, 200000**, immer richtig.

`synchronized` bedeutet: jedes Objekt (und jede Klasse) hat ein **Lock** (auch "Monitor"). Bevor
ein Thread die Methode betritt, muss er das Lock holen. Hat es schon ein anderer Thread, muss er
warten. Bei einer `static`-Methode ist das Lock das von `RaceDemoSync.class`. Dadurch passieren
Lesen, +1 und Schreiben als **eine unteilbare Einheit**, nichts geht mehr verloren. Außerdem sieht
der nächste Thread garantiert den Wert, den der vorherige geschrieben hat.

Beispiel aus der echten Welt: Bankkonto. Zwei Abbuchungen gleichzeitig lesen denselben
Kontostand, beide schreiben ihren neuen Wert, eine Buchung ist weg.

---

## Finished early? – 3 Threads + Zeitmessung (`RaceDemoTimed.java`)

Was ich gemacht habe:

- Einen dritten Thread `t3` dazu, erwartet also 300.000.
- Beide Versionen (`increment()` ohne und `incrementSync()` mit `synchronized`) in einer Datei,
  damit man sie direkt vergleichen kann.
- `System.currentTimeMillis()` vor den `start()`-Aufrufen und nach den `join()`-Aufrufen,
  Differenz = Laufzeit in Millisekunden.
- Das Ganze 3 Mal, weil eine einzelne Messung schwanken kann.

```
unsynchronized  Actual: 110744  Time: 4 ms
synchronized    Actual: 300000  Time: 52 ms
```

**synchronized ist ca. 15–25× langsamer.** Warum: jeder der 300.000 Aufrufe muss das Lock holen
und wieder freigeben. Drei Threads streiten sich ständig um dasselbe Lock, sie müssen warten,
werden wieder aufgeweckt, und die CPU-Kerne müssen das Lock und den aktuellen `count`-Wert
untereinander hin- und herschieben. Praktisch arbeiten die Threads nacheinander statt parallel.
Die Version ohne `synchronized` ist zwar schnell, aber das Ergebnis ist falsch, also wertlos.

Bessere Alternativen (nur als Hintergrund): `AtomicInteger.incrementAndGet()` oder jeder Thread
zählt in einer eigenen lokalen Variable und am Ende wird addiert.

---

## Begriffe zum Merken

| Begriff | Bedeutung |
|---|---|
| Thread | eigener Ausführungsstrang innerhalb eines Programms |
| `start()` vs `run()` | `start()` startet neuen Thread, `run()` ist nur ein Methodenaufruf |
| Scheduler | entscheidet, welcher Thread wann läuft → Reihenfolge nicht vorhersagbar |
| Race Condition | Ergebnis hängt vom Timing der Threads ab |
| Lost Update | zwei Threads überschreiben gegenseitig ihre Änderung |
| `join()` | warten, bis ein Thread fertig ist |
| `synchronized` | nur ein Thread gleichzeitig in der Methode (Lock/Monitor) |
