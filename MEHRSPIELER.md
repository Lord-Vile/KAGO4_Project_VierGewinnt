# Vier gewinnt mit KAGO

## Eine Partie starten

1. Auf beiden Rechnern `MainProgram` in IntelliJ starten oder die JAR mit `java -jar KAGO-VierGewinnt.jar` öffnen. Die JAR benötigt Java 11 oder neuer.
2. Auf dem ersten Rechner **Spiel hosten** wählen. Das Fenster startet den Server auf TCP-Port 5555 und verbindet den ersten Spieler automatisch. Die Server-IP steht unter dem Brett.
3. Auf dem zweiten Rechner im selben LAN die Server-IP eingeben und **Spiel beitreten** wählen. Sind mehrere Adressen sichtbar, die des gemeinsamen WLANs oder LANs verwenden. Für eine Vorführung am selben Rechner die JAR zweimal öffnen und im zweiten Fenster `localhost` verwenden. Die Fenster können sich überdecken.
4. Blau beginnt. Mit der linken Maustaste eine Spalte von 1 bis 7 wählen. Nach Spielende stimmen beide mit „Revanche“ einer weiteren Runde zu. Die Startfarbe wechselt.
5. Für zwei Personen ohne Netzwerk **Lokal zu zweit spielen** wählen. In diesem Modus genügt zur Revanche ein Klick.

Verlässt der Gast das Spiel, wartet der Gastgeber auf Ersatz. Bei einem neuen Gegner beginnt eine leere Partie. Das Schließen des Gastgeberfensters beendet auch den eingebauten Server. Mit **Neu verbinden** kann der Gast nach einem Abbruch oder einer falschen Adresse einem Spiel beitreten. Nach 15 Sekunden ohne Nachricht prüft eine PING-Anfrage die Verbindung. Bleibt die Antwort weitere 15 Sekunden aus, wird die Verbindung getrennt.

## Getrennten Server verwenden

Für einen dauerhaften Server `my_project.model.ServerVierGewinnt` starten und in beiden Fenstern **Spiel beitreten** wählen. Optional nimmt der Server die Portnummer als erstes Programmargument entgegen. Der Client akzeptiert auch die Schreibweise `192.168.1.5:5555`. Die Startargumente von `MainProgram` und `ClientVierGewinnt` sind `--lokal`, `--host` oder eine Adresse mit optionaler Portnummer. Ohne Argumente öffnet sich die Spielauswahl.

## Vorführung und Technik

Im Netzwerkmodus übernimmt `ClientVierGewinnt` die Verbindung, den Empfang der Servernachrichten, die Zugfreigabe und die Revanche. `ProgramController` leitet Klicks und KAGO-Updates an den Client weiter. Im lokalen Spiel steuert er die Partie direkt.

Spielt die Spalten 7, 1, 7, 1, 7, 1, 7. Blau gewinnt senkrecht ganz rechts. Zeigt beide Fenster, stimmt einer Revanche zu und lasst Rot beginnen. Zeigt danach den Test `my_project.model.Netztest` unter `src/test/java` über dessen main-Methode. Er startet einen eigenen Server auf einem freien Port und prüft unter anderem die vier Gewinnrichtungen, Unentschieden, eine volle Spalte, Platzvergabe, veraltete Züge und den Austausch eines Spielers.

`Spieler1` übersetzt Klicks in Spaltennummern. Im Netzwerk übermittelt `ClientVierGewinnt` nur die Nummer der angezeigten Stellung und die gewählte Spalte. Der Server kennt die Farbe anhand der Verbindung. Er prüft den Zug und schickt die aktualisierte Stellung an beide Clients. So kann ein Doppelklick keinen zweiten Zug in einer späteren Stellung ausführen.

Die TCP-Verbindungen verwenden UTF-8 und eine Nachricht pro Zeile. Auf `ZUG 1 4` folgt bei gültigem ersten Zug `STAND 2 R - ......................................B...`. Die 42 Zeichen beschreiben die Zeilen von oben links nach unten rechts. R ist am Zug, der Bindestrich bedeutet, dass das Spiel noch läuft. B oder R im Ergebnisfeld kennzeichnet einen Sieg, U ein Unentschieden.

`Partie` enthält sieben Spalten als verschachtelte Abitur-Listen. Ein Stein kommt unten zuerst in die Liste. Nach jedem Zug zählt das Spiel in vier Richtungen jeweils beidseitig vom zuletzt gesetzten Stein. In der Anzeige verwaltet eine Abitur-Liste die fallenden Steine. Eine Abitur-Queue gibt empfangene Zeilen an den KAGO-Thread weiter. Die Originalklassen stammen aus `KAGO_framework.model.abitur.datenstrukturen`.
