# Chess

Ein Schachprogramm in Java, das ich in zwei Versionen entwickelt habe: zuerst mit einem selbst programmierten Computergegner, danach als Neuaufbau mit Anbindung an die Schach-Engine Stockfish.

**Selbst entwickelt · Java (Swing) · August 2023 bis April 2024**

## Version 1 – eigene Schach-KI (`src/`)

- Alle Spielregeln selbst umgesetzt: Zugprüfung, Schach, Schachmatt, Rochade, Bauernumwandlung
- **Eigener Computergegner:** rechnet mit dem Minimax-Algorithmus mehrere Züge voraus und bewertet Stellungen anhand von Figurenwerten (`src/chess/ChessAlgorithm.java`)
- Bedenkzeit-Anzeige, Soundeffekte, Speichern von Einstellungen
- Automatische Updates: neue Versionen werden aus diesem Repository geladen

## Version 2 – Chess 2.0 mit Stockfish (`chess-2.0/`)

- Neu aufgebaute Programmstruktur (`system`, `gui`, `bot`)
- Wandelt die Stellung in die Standard-Notation **FEN** um
- Steuert die Schach-Engine **Stockfish** als externen Prozess über das **UCI-Protokoll** (`chess-2.0/src/bot/Engine.java`)
- Spielen gegen den Computer oder gegen einen anderen Menschen, einstellbare Spielstärke
- Eigene Startstellungen aufbauen, Anzeige des besten Zugs, Dialog für die Bauernumwandlung

## Starten (Version 1)

Voraussetzung: Java 16 oder neuer.

```
java -jar Chess_1.9.jar
```

Beim ersten Start lädt das Programm die Figurenbilder (`Chess.zip`) herunter.

## Rückblick

Die Minimax-Suche in Version 1 ist als acht fast gleiche Methoden (`Minimax` bis `Minimax8`) geschrieben, weil ich Rekursion damals noch nicht sicher angewendet habe. Heute würde ich sie als eine rekursive Funktion mit Alpha-Beta-Pruning umsetzen.

## Hinweis zu den Dateien im Hauptordner

Die JAR-Dateien, `Chess.zip` und `Versions.txt` werden von der Update-Funktion direkt aus diesem Repository geladen und bleiben deshalb an ihrem Platz.
