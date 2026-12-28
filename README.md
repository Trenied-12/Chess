# Chess

Ein Schachprogramm in Java, das ich in zwei Versionen entwickelt habe: zuerst mit einem eigenen Computergegner, danach als Neuaufbau mit Anbindung an die Schach-Engine Stockfish.

| Version | Zeitraum | Entwicklung |
|---|---|---|
| Version 1: eigene Schach-KI | 2022 bis 2023 | selbst entwickelt, ohne KI-Hilfe |
| Version 2: Chess 2.0 mit Stockfish | 2023 bis 2024 | mit KI-Unterstützung |

**Java (Swing)**

## Version 1 – eigene Schach-KI (`src/`)

- Alle Spielregeln selbst umgesetzt: Zugprüfung, Schach, Schachmatt, Rochade, Bauernumwandlung
- **Eigener Computergegner:** rechnet mit dem Minimax-Algorithmus mehrere Züge voraus und bewertet Stellungen anhand von Figurenwerten (`src/chess/ChessAlgorithm.java`)
- Bedenkzeit-Anzeige, Soundeffekte, Speichern von Einstellungen
- Automatische Updates: neue Versionen werden aus diesem Repository geladen

Version 1.10 (2026) behebt zwei Fehler: Die Zugliste zeigte die Züge des Computers als interne Figuren-ID an (zum Beispiel „BF2“ statt „e5“), und auf einem PC ohne Soundausgabe wurde der Zug abgebrochen. Diese beiden Korrekturen sind mit KI-Hilfe entstanden.

## Version 2 – Chess 2.0 mit Stockfish (`chess-2.0/`)

- Neu aufgebaute Programmstruktur (`system`, `gui`, `bot`)
- Wandelt die Stellung in die Standard-Notation **FEN** um
- Steuert die Schach-Engine **Stockfish** als externen Prozess über das **UCI-Protokoll** (`chess-2.0/src/bot/Engine.java`)
- Spielen gegen den Computer oder gegen einen anderen Menschen, einstellbare Spielstärke
- Eigene Startstellungen aufbauen, Anzeige des besten Zugs, Dialog für die Bauernumwandlung

Beim ersten Start entpackt das Programm die Datei `Chess_2.0_Res.zip` aus dem Download-Ordner nach `C:\ProgramData\Chess_2.0_Res`. Sie enthält die Figurenbilder (dieselben wie in Version 1) und die Stockfish-Engine.

## Starten (Version 1)

Voraussetzung: Java 16 oder neuer.

```
java -jar Chess_1.10.jar
```

Beim ersten Start lädt das Programm die Figurenbilder (`Chess.zip`) herunter.

## Starten (Version 2)

Voraussetzung: Windows und Java 16 oder neuer. Die Befehle sind für PowerShell und werden im Hauptordner des Repositorys ausgeführt.

1. Stockfish für Windows von [stockfishchess.org](https://stockfishchess.org/download/) herunterladen. Stockfish ist nicht im Repository enthalten, weil es unter der GPL steht.
2. In `chess-2.0\res\Chess_2.0_Res` neben dem Ordner `images` (dort liegen schon die Figurenbilder) einen Ordner `engine` anlegen und die Stockfish-Datei (zum Beispiel `stockfish-windows-x86-64-avx2.exe`) darin als `chessEngine.exe` speichern.
3. Ressourcen packen, kompilieren und starten:

```powershell
Compress-Archive -Path chess-2.0\res\Chess_2.0_Res -DestinationPath $HOME\Downloads\Chess_2.0_Res.zip
javac -d chess-2.0\bin (Get-ChildItem -Recurse chess-2.0\src -Filter *.java).FullName
java -cp chess-2.0\bin system.Main
```

## Rückblick

Die Minimax-Suche in Version 1 ist als acht fast gleiche Methoden (`Minimax` bis `Minimax8`) geschrieben, weil ich Rekursion damals noch nicht sicher angewendet habe. Heute würde ich sie als eine rekursive Funktion mit Alpha-Beta-Pruning umsetzen.

## Hinweis zu den Dateien im Hauptordner

Die JAR-Dateien, `Chess.zip` und `Versions.txt` werden von der Update-Funktion direkt aus diesem Repository geladen und bleiben deshalb an ihrem Platz.
