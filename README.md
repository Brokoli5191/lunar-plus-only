# Lunar Plus Only für Fabric 26.3 und 26.4

[Mod herunterladen](https://github.com/Brokoli5191/lunar-plus-only/releases/latest) · [Quellcode der Variante](https://github.com/Brokoli5191/lunar-plus-only/tree/plus-only) · [Prometheus Lunar](https://github.com/prometheusreengineering/lunar)

Inoffizielle Variante für Lunar Client **26.112**. Die Mod verwendet die echte Garderobe. Sie bringt eine lokale Farbauswahl, Cloth Cloak für eigene Capes und einige Anzeige- und Rezeptbuchfunktionen mit. Es gibt keinen Auto-Updater im Spiel. Ein Plus-Abonnement und serverseitige Vorteile wie Rabatte entstehen dadurch nicht.

**Bitte 1.1.1 durch 1.1.2 oder neuer ersetzen.** In 1.1.1 konnte ein verzaubertes Lunar-Schild beim ersten Zeichnen den Client mit „Uploading texture“ zum Absturz bringen. Seit 1.1.2 lädt die Mod die Glanztexturen vor dem Zeichnen. Solange die Textur fehlt, wird das Schild ohne zusätzliche Glanzschicht dargestellt.

## Installation

1. Im Lunar-Launcher das Fabric-Profil für Minecraft 26.3 oder 26.4 auswählen.
2. Frühere Versionen von Lunar Plus Only, Prometheus und den Prometheus-Loader deaktivieren. Bei BactroMod die überlappenden Riptide- und Nebeloptionen ausschalten oder BactroMod deaktivieren.
3. Ab 1.2.0 die eigenständigen Mods ClientSort, Freecam und Fast IP Ping aus dem Profil nehmen, damit Tasten und Sortieraktionen eindeutig bleiben. Nur die JAR aus den Releases dieses Forks hinzufügen und den Client vollständig neu starten.
4. Im Locker ein eigenes Outfit wählen. Alte lokal erzeugte Prometheus-Outfits bleiben unberührt.

## Einstellungen

| Funktion | Verhalten |
| --- | --- |
| Mods → Inventory Sort | Im normalen Spielerinventar die mittlere Maustaste über einem Inventarplatz drücken. Sortiert Stapel nach dem angezeigten Namen in der Spielsprache. Leere Plätze kommen ans Ende. **Include Hotbar** bezieht die Schnellzugriffsleiste ein. |
| Mods → Freecam | **Toggle Freecam** ist mit F4 vorbelegt. Das Modul muss aktiviert sein. Die Kamera kann durch Blöcke fliegen und zeigt die eigene Figur. Mit WASD bewegen, mit Springen und Schleichen steigen und sinken, zum Beschleunigen die Sprinttaste nutzen. |
| Freecam → Flight Mode | **Default** hält beim Loslassen an. **Creative** beschleunigt und gleitet nach dem Vorbild des Kreativflugs. **Flight Speed** regelt die Geschwindigkeit. |
| Freecam → Disable on Damage | Standardmäßig aktiv. Schaden beendet die Kamera. Beim Ausschalten geht es immer zurück in die Ego-Perspektive. Bei Tod, Welt- oder Spielerwechsel endet die Kamera ebenfalls. Die Wasser- und Lavaeinstellungen gelten am Kamerastandort. |
| Serverliste | Bei mindestens vier logischen Prozessoren können bis zu acht der üblichen Statusabfragen parallel laufen. Kleine Listen und bereits angepasste Threadpools bleiben unverändert. Das verringert Wartezeiten in der Warteschlange, die Netzwerklatenz einzelner Server bleibt gleich. |
| Fog → Fog Density → Lava Fog Density | Direkt unter Water Fog Density. Das Fog-Modul muss aktiv sein. Bei 0,00 entfällt der zusätzliche Lavanebel bis zur normalen Sichtgrenze. 0,50 verdoppelt die Sichtweite in Lava und 1,00 entspricht dem normalen Nebel. 1,80 ist die höchste Dichte. Das Profil behält seinen bisherigen Wert. Wasser und Feuer-Overlay bleiben unverändert. |
| Glint Colorizer | Die moderne Glanzfarbe gilt auch für getragene Rüstung, Rüstungsbesätze sowie normale und gemusterte Schilde. Die Texturen kommen aus dem aktiven Ressourcenpaket. |
| Lunar-Schildmodelle | Verzauberte Custom-Schilde nutzen den animierten Rüstungsglanz und dieselbe Farbe aus Glint Colorizer. Ab 1.1.3 verwirft der Shader transparente Pixel und der Renderer blendet abgewandte Flächen aus. So konkurrieren Vorder- und Rückseiten flacher Modellteile beim Bewegen nicht mehr um denselben Bildpunkt. Schildsymbol, Blocken und Verzauberung bleiben erhalten. |
| Riptide | Bei der Drehung mit dem Dreizack behält die Schildhand ihre normale Haltung. |
| Rezeptbuch | In der eigenen Einzelspielerwelt sind alle regulären Crafting-Rezepte der Welt für die Sitzung verfügbar. Der gespeicherte Freischaltstand und LAN-Gäste bleiben unverändert. |
| Multiplayer | Fehlende Vanilla-Rezepte erscheinen als anklickbare Bauvorlage im normalen Buch. Der Server bestimmt das automatische Einfüllen. Eigene Serverrezepte erscheinen, sobald der Server sie sendet. |

Für die vollständige Rezeptliste den Filter „Nur herstellbar“ ausschalten. Im 2×2-Feld zeigt Minecraft nur passende Rezepte, an der Werkbank auch 3×3-Rezepte. Die lokalen Vorlagen können bei geänderten Serverrezepten abweichen.

Die Sortierung verwendet reguläre Hotbar-Tauschaktionen und benötigt einen leeren Mauszeiger. Bei ausgeschaltetem **Include Hotbar** dient ein Hotbar-Platz vorübergehend als Tauschplatz und hat nach erfolgreichem Abschluss wieder seinen ursprünglichen Inhalt. Ausrüstung, Nebenhand, Crafting-Feld und Kisten bleiben unangetastet. Auf Servern kann eine abgelehnte Aktion die Sortierung unterbrechen.

Die Freecam verändert nur die Ansicht. Die Figur bleibt in der Welt und kann Schaden nehmen. Abbau, Angriffe und Benutzen von Gegenständen sind während des Kameraflugs gesperrt. Nur in bereits geladenen Bereichen und dort nutzen, wo die Serverregeln es erlauben.

## Garderobe und Sichtbarkeit

Lunar verwaltet weiterhin Cosmetics, Outfits, Favoriten und Privatsphäre. Andere Lunar-Spieler können angelegte eigene Cosmetics im üblichen Rahmen sehen. Die Mod erzwingt keine Anzeige. Plus- und Logo-Farben, das Ausblenden des Plus-Symbols und die zusätzliche Cape-Physik ohne Abo sind lokal. Die Einstellungen dafür liegen unter `settings/lunar-plus-only.properties` im Lunar-Datenordner. Die Mod enthält keine zusätzlichen Cosmetics, Staff-Mods oder eigenen Netzwerkdienste.

Beachte die [Lunar-Nutzungsbedingungen](https://www.lunarclient.com/legal/terms) und die Regeln des jeweiligen Servers.

## Updates

Der Standardbranch `plus-only` enthält den eigenständigen Build. `main` dient als Vergleich mit dem vollständigen Prometheus-Projekt und enthält dessen ursprüngliche Funktionen. Für diese Variante immer die Releases aus `plus-only` verwenden.

[GitHub Actions](https://github.com/Brokoli5191/lunar-plus-only/actions/workflows/upstream.yml) prüft täglich und auf manuellen Aufruf neue Commits im Originalprojekt. Der Abgleich übernimmt ausschließlich die als RGB-Zahlen geprüfte Plus-Palette und protokolliert den geprüften Commit in [UPSTREAM](UPSTREAM). Er kann `main` vorspulen, solange sich die fremden Workflows nicht geändert haben. Er führt keinen fremden Quellcode aus. Weitere Fehlerkorrekturen und Änderungen an Lunar-Klassennamen erfordern eine manuelle Portierung und neue Tests. Der Abgleich veröffentlicht und installiert keine JAR.

## Lokaler Build

Voraussetzungen sind JDK 25, Maven 3.9, Python 3.10+ und eine eigene lokale Installation von Lunar 26.112. Zum Kompilieren und Testen wird standardmäßig `~/.lunarclient/offline/multiver/lunar.jar` verwendet. Bei Bedarf den absoluten Pfad über `-Dlunar.jar=...` angeben. Die Minecraft-Abhängigkeiten werden anhand der offiziellen Versionsmetadaten geprüft und nur lokal unter `lib/` abgelegt.

```sh
python tools/prepare.py 26.3 26.4
python tools/test_upstream.py
mvn -B package
```

Die fertige JAR liegt in `target/`. Die Datei mit dem Präfix `original-` ist ein Zwischenergebnis. Der Build bündelt weder Minecraft noch Lunar.

Für die isolierten Windows-Tests `smoke/Run.ps1 -FixtureRoot <Verzeichnis>` mit gesetztem `JAVA_HOME` ausführen. Dort werden `fabric-loader-0.20.1.jar` und die zugehörigen ASM- und Mixin-Bibliotheken in `fabric-libs/` erwartet. Die beiden `lunar-platform-mappings-v26_3.jar` und `lunar-platform-mappings-v26_4.jar` kommen aus der eigenen Lunar-Installation oder dem Testverzeichnis.

Die Tests prüfen Sortierfolgen, beide Flugmodi mit verschiedenen Bildraten, die Modulnamen und Optionen mit einer simulierten Spielinstanz, die Platzermittlung und die Serverliste ohne Netzwerkzugriff. Für einen Spieltest in einer lokalen Welt beide Modulkarten öffnen, F4 umbelegen, aus F5 starten, die Rückkehr zur Ego-Ansicht und die Schadensreaktion prüfen und ein Testinventar mit und ohne Hotbar sortieren.

Getestet werden unter anderem Outfit-Wechsel an einer simulierten Gegenstelle, geladene Mixins, Farbberechnung und Vanilla-Rezepte mit geladenen Item-Tags. Die Schildtests prüfen Rückseiten, Tiefenversatz, getrennte Glanzzustände und das Minecraft-Material mit Schildtextur, Rüstungsglanz und Alphatest. Ein simulierter Grafikprozessor prüft den ersten Bildaufbau, Farbwechsel und das Neuladen von Ressourcenpaketen. Er meldet einen Fehler, wenn während des Zeichnens eine Textur hochgeladen wird. Der Nebeltest prüft mehrere Dichtewerte, Feuerresistenz und die Zuschauerperspektive. Die tatsächliche Darstellung einzelner Schilde, insbesondere halbtransparenter Teile, muss im Spiel geprüft werden.

## Herkunft

Die Farbpalette und der Ansatz für die beiden Protobuf-Varianten stammen aus [Prometheus Lunar v2.3.1](https://github.com/prometheusreengineering/lunar/tree/dc04ca7fa6e37ae1af42ca8b09ecc382def32d4f). Der Riptide-Fix orientiert sich am [Verhalten von BactroMod](https://github.com/Bactrosaurus/bactromod). Diese Variante verwendet einen eigenen Fabric-Mixin und benötigt BactroMod nicht. Die Änderungen an Garderobe, Darstellung, Rezeptbuch und Build wurden am 31.12.2026 für diesen Fork erstellt. Lizenz AGPL-3.0-or-later, siehe [LICENSE](LICENSE).
