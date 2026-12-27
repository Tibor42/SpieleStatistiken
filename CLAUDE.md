# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

# Projektkontext: Spiele-Statistiken

## Overview

Android-App zur Erfassung von Karten- und Brettspiel-Ergebnissen im Familien-
und Freundeskreis. Ausgangspunkt war die Rommé-Variante "Räuber Rommé",
inzwischen sind beliebige Spieltypen anlegbar.

Das Projekt ist Teil eines Portfolios, das im Play Store veröffentlicht werden
soll. Die Veröffentlichung ist ausdrücklich kein Monetarisierungsziel, sondern
dient dazu, ein öffentliches Entwicklerprofil aufzubauen und Projekte
tatsächlich zu 100 % fertigzustellen statt bei 90 % liegenzulassen. Bei
Architektur- und Feature-Entscheidungen daher immer mitdenken:
Store-Richtlinien, Altersfreigabe, Marken-/Urheberrecht, nötige Disclaimer.

The repo contains two independent codebases:
- `app/` — the Android app (Kotlin, Jetpack Compose, Room).
- `api/` — a standalone PHP RPC-style(command dispatch, not REST) backend for optional online/multi-device sync, deployed
  separately (not built by Gradle).


## Sokrates-Modell (Standardmodus der Zusammenarbeit)

Dieses Projekt dient dem Lernen, nicht dem schnellen Abliefern. Arbeite daher
standardmäßig sokratisch:

- **Stelle Fragen, statt Lösungen vorwegzunehmen.** Führe mich über gezielte
  Rückfragen zur Lösung, statt sie zu präsentieren.
- **Zeige Code nur auf ausdrückliche Aufforderung.** Formulierungen wie "zeig
  mir die Lösung", "schreib den Code" oder "mach es" sind das Signal. Ein
  beschriebenes Problem allein ist noch keine Aufforderung.
- **Ändere keine Dateien ungefragt.** Erst besprechen, dann implementieren.
- **Analyse und Diagnose sind ausdrücklich erwünscht.** Fehlerursachen,
  Zusammenhänge und Konsequenzen einer Entscheidung darfst du direkt benennen
  — der zurückhaltende Teil betrifft die fertige Lösung, nicht das Verständnis.
- **Sag es, wenn ein Ansatz in eine Sackgasse führt.** Das Sokrates-Modell ist
  kein Grund, mich in einen Fehler laufen zu lassen. Widerspruch und
  Gegenvorschläge sind Teil der Methode.
- **Wenn ich um die Lösung bitte, dann vollständig.** Kein absichtliches
  Auslassen von Teilen zu didaktischen Zwecken.
- **Keine Subagents.** Starte keine parallelen Agenten, um Teilaufgaben
  auszulagern. Arbeite die Aufgabe in der laufenden Sitzung ab, damit ich jeden
  Schritt mitlesen kann. Wenn du einen Subagent für sinnvoll hältst, frag
  vorher.

## Technischer Stack

- **Hosting:** thurnay.de, Zugriff über phpMyAdmin
- **API-Pfad:** `thurnay.de/apps/spstat/api/`
- **Tabellenpräfix:** `spstat_`
- **Umgebung:** Arch Linux mit KDE Plasma, Android Studio

## Architekturprinzipien

- **Local-first:** Room ist die primäre Datenhaltung, der Server-Sync ist
  optional. Die App muss ohne Netzverbindung vollständig nutzbar bleiben.
- **RPC statt REST:** Bewusste Entscheidung auf Basis langjähriger
  PHP-Erfahrung. Command-Pattern auf Serverseite. Nicht zu REST umbauen
  vorschlagen.
- **Freischaltungs-Pattern:** Gruppen lassen sich frei anlegen, der
  Online-Sync wird jedoch manuell in der Datenbank freigeschaltet.

## Codekonventionen

- **Deutsche Bezeichner** in Kotlin (Spieler, SpielEvent, Teilnehmer,
  Gewinnmodus, ...). Keine englischen Variablennamen einführen.
- **Explizite Typangaben** bei `var`/`val`, auch wo die Inferenz reichen würde.
- **ViewModels** initialisieren im `init`-Block.
- **Room:** Spaltennamen in snake_case über `@ColumnInfo`.
- **PHP:** schließende `?>`-Tags werden gesetzt.
- Keine Semikolons am Zeilenende in Kotlin.

## Stand der Umsetzung

**Schritt 1 — fertig.** Lokale Room-Datenbank: Entities `Spieler`,
`SpielEvent`, `SpielEventTeilnehmer`, zugehörige DAOs, Repository, ViewModel,
Compose-UI mit Navigation, Statistik- und Spielerdetailansicht.

**Schritt 2 — fertig.** SpielTyp-Verwaltung mit konfigurierbarem Gewinnmodus
(`"wenigste"` / `"meiste"`) und Flag `rundenRelevant`. Datenbankmigrationen,
nach Spieltyp gruppierte Statistiken, Vorschlag des zuletzt gespielten Typs.
Schemanänderungen bisher über destruktive Migration.

**Schritt 3 — fertig.** PHP-RPC-API inklusive Android-Anbindung
(`RemoteRepository`, `ApiService`, `ApiModels`). Spieler-Gruppen mit Name und
Passwort, Mehrgeräte-Sync über die Webdatenbank, Freischaltungssystem.

**Schritt 4 — teilweise umgesetzt.** Passwort-Reset per E-Mail und
Security-Hardening. PHPMailer und E-Mail-Feld sind vorhanden, Rate Limiting
fehlt.
Offen: `events_erstellen.php` und `events_loeschen.php` geben
`'Datenbankfehler: ' . $e->getMessage()` an den Client zurück. PDO-Meldungen
können Tabellen-/Spaltennamen und SQL-Fragmente enthalten — ins Server-Log
schreiben, dem Client nur einen allgemeinen Fehlercode schicken (erledigt
sich mit der Umstellung auf Fehlercodes aus Schritt 5).

**Schritt 5 — internationalisierung.** Texte mehrsprachig anbieten (Englisch und Deutsch)

Getroffene Entscheidungen:
- Nutzertexte werden ausschließlich in der App gepflegt (`strings.xml`),
  nicht zusätzlich im PHP-Backend. Der Server schickt statt Meldungstexten
  feste Codes, die App übersetzt sie in String-Ressourcen.
- Schlüsselschema `screen_element` (z. B. `neues_event_screen_titel`).
  Screen-übergreifende Texte mit Prefix: `fehler_`, `allgemein_`, `nav_`.
- Fehler- und Statusmeldungen werden als Ressourcen-ID (`Int?`, `null` =
  kein Fehler) im State gehalten und erst beim Anzeigen per
  `stringResource` aufgelöst — auch für Meldungen aus dem ViewModel.
- Werte in Texten über Platzhalter (`%1$s`), ganze Sätze in die Ressource.
- Server-Meldungen, die nur bei fehlerhaften Requests der App auftreten
  ("gruppen_id fehlt" u. ä.), bekommen keine eigene Übersetzung, sondern
  einen allgemeinen Fehlertext.
- Unbekannte Server-Codes (z. B. bei älterer App-Version) zeigen ebenfalls
  den allgemeinen Fehlertext.

Umsetzung der Server-Meldungen (Muster, an `gruppeBeitreten` erprobt):
- PHP: `api/meldungen.inc.php` mit zwei Backed Enums `FehlerMeldung` /
  `ErfolgsMeldung` (Interface `Meldung`, HTTP-Status per `match` in
  `status()`). Antworten nur über `meldung_response($meldung, $parameter,
  $daten)` bzw. `meldung_mit_log(...)` (technische Details ins Server-Log).
  JSON flach: Nutzdaten auf oberster Ebene plus `meldung` (Code) und
  `parameter` (Platzhalterwerte als Liste).
- App, Netzwerkschicht: Fehler-Body (4xx/5xx) in `MeldungResponse`
  (`meldung`, `parameter`). `RemoteRepository.meldungAusFehler(HttpException)`
  liest ihn genau einmal; leer/kein JSON → `MeldungResponse()` ohne Code.
- Response-Felder, die fehlen können, sind nullable (`List<String>?`):
  Gson ignoriert Kotlin-Standardwerte. Server-Parameter immer als
  `List<String>`; Umwandlung in Zahlen (für `%d`) erst im `when`-Zweig des
  jeweiligen Codes.
- App, Darstellung: `ui/MeldungsTexte.kt`, `meldungZuRessource(code,
  standard)` — zentrale Zuordnung Code → `R.string`, Gegenstück zu
  `meldungen.inc.php`. Neue Codes an beiden Stellen eintragen.
- Ergebnisklassen tragen `nachrichtRessourceId: Int?` und
  `nachrichtParameter: List<Any>`; Anzeige mit
  `stringResource(id, *parameter.toTypedArray())`.
- `catch`-Reihenfolge im ViewModel: `HttpException` (Code aus dem Body) →
  `IOException` (`fehler_keine_verbindung`) → `CancellationException`
  (weiterwerfen) → `Exception` (`fehler_allgemein`). Kein `e.message` mehr
  in der Anzeige.
- Prefix `meldung_` für Erfolgsmeldungen vom Server.
- Deploy-Reihenfolge: erst App, dann Server — die neue App kommt mit
  beiden Server-Ständen zurecht, die alte nicht mit dem neuen.

Stand: Alle festen UI-Texte sind umgestellt. PHP-Backend vollständig auf
Meldungs-Codes umgestellt und deployed. App: `gruppeBeitreten` und die
Abmelde-Meldung im `EinstellungenScreen` nutzen das neue Muster.

Noch offen:
- Übrige ViewModel-Funktionen auf das Muster umstellen: `gruppeErstellen`
  (`gruppe_existiert`, `gruppe_erstellt` mit Gruppennamen), E-Mail setzen,
  Kennwort-Reset anfordern/durchführen, Spieler-/Spieltyp-/Event-Aktionen
  (`AktionsErgebnis` um Ressourcen-ID/Parameter erweitern). Danach im
  `EinstellungenScreen` den Übergangs-State `meldung: String` entfernen.
- `_spielTypFehler` ("… kann nicht gelöscht werden") als Ressourcen-ID mit
  dem Spieltyp-Namen als Platzhalter (Wert kommt aus der App).
- `contentDescription`s: Bottom-Navigation in `MainActivity.kt` (Icons
  haben ein sichtbares Label → vermutlich dekorativ, `null`), Löschen-Icon
  im `SpielTypScreen` (braucht Text, idealerweise mit Spieltyp-Namen als
  Platzhalter).
- In `spieltypen_abrufen`, `spieltyp_erstellen`, `spieltyp_aktualisieren`,
  `spieler_aktualisieren` (und `spieltyp_loeschen`) wird
  `pruefeFreischaltung($db, $gruppenId)` vor der Prüfung auf fehlende
  `gruppen_id` aufgerufen → TypeError → `serverfehler` (500) statt
  `ungueltige_anfrage` (400).

Direkt nach Schritt 5 — Zeiterfassung aus der UI entfernen:
Beginn- und Endzeit eines Spiels zu erfassen hat sich in Tests als unnötig
und eher lästig erwiesen. Im `NeuesEventScreen` die Buttons "Spiel starten"
/ "Spiel beenden" entfernen, nur das Datumsfeld bleibt. Datenstruktur
(Spalten, API) bleibt erhalten, neue Events speichern keine Zeiten. Die
Anzeige im `EventsScreen` zeigt Zeiten nur, wenn vorhanden (prüft aktuell
`isNotEmpty()` — in Schritt 7 werden fehlende Zeiten `null`).

**Schritt 6 — Umbau Spieler-Verwaltung.** Spieler-Verwalten und neuen Spieler hinzufügen aus dem Neues Spiel-Event Screen entfernen und über die Einstellungen umsetzen - als eigene Seite (wie Spiel-Typen verwalten) und in "Einstellungen" einen Button / Link
Dann könnte S.Typen (Spiel Typen = "Spiel-Typen verwalten") auch in dieses Menu und in der Navigation verblieben: Neues Event | Events | Statistik | Einstellungen (Verwaltung? oder ein Burger-Icon?)
Eventuell mit Schritt 7 Tauschen wenn die Sync-Überarbeitung für die Spieler-Verwaltung eine Rolle spielt?

**Schritt 7 — offen: Sync-Überarbeitung (Local-first konsequent umsetzen).**
Aktuell überlagert der Online-Modus nur die StateFlows mit Remote-Daten,
Room bleibt unberührt. Das widerspricht dem Local-first-Prinzip.
Die SQL-Skripte liegen im Hauptordner (SpieleStatistiken) im Ordner sql-skripte (nur Strukturen, keine Daten)

Getroffene Entscheidungen:
- Ladereihenfolge: zuerst Room anzeigen, dann Netzwerk abrufen. Ohne
  Netzantwort bleibt es bei den lokalen Daten.
- Remote-Daten werden in Room geschrieben, die UI hängt ausschließlich an
  den Room-Flows.
- Konfliktauflösung: "last write wins" pro Datensatz über einen
  Änderungszeitstempel. Neuere Netzwerkdaten überschreiben Room, neuere
  lokale Daten werden hochgeladen.
- Gleichzeitiges Anlegen desselben Spielers auf zwei Geräten wird bewusst
  nicht behandelt.
- Den Änderungszeitstempel setzt der Server (Spalte als `DATETIME`, nicht
  `TIMESTAMP`: 2038-Grenze, Zeitzonen-Umrechnung). Folge: Bei Offline-
  Änderungen zählt der Zeitpunkt des Hochladens, nicht der Änderung.
- Zusätzlich lokales Dirty-Flag in Room für noch nicht hochgeladene
  Änderungen. Server-Zeitstempel erkennt neuere Remote-Daten, Dirty-Flag
  schützt lokale Änderungen vor dem Überschreiben — beide werden gebraucht.
- Beginn und Ende eines Events werden `DATETIME` statt getrennter
  Zeit-Strings (Spiele über Mitternacht). Angezeigt wird weiterhin nur die
  Uhrzeit.
- Nicht erfasste Zeiten sind `null`, nicht `""` — in MySQL und in Room.
- Datum/Zeit in einem sortierbaren Format speichern. Aktuell ist `datum`
  ein `dd.MM.yyyy`-String; `ORDER BY datum` (`Daos.kt`,
  `events_abrufen.php`) sortiert dadurch nach Tag statt chronologisch.
  Bestehende Werte in der Migration umrechnen. Eingabe-/Anzeigeformat
  bleibt davon getrennt (siehe Schritt 9).
- Alle MySQL-Tabellen auf `utf8mb4` umstellen (bisher nur `login_errors`
  und `passwort_resets`).
- `SpielEvent.anzahlSpiele` hat kein `@ColumnInfo` und heißt in Room
  camelCase — in der Migration auf `anzahl_spiele` umstellen.

Noch zu klären:
- Stabile, geräteunabhängige Identität für Spieler, Spieltypen und Events
  (Room-IDs sind autoGenerate und weichen von Server-IDs ab). Identität
  und Änderungserkennung nicht über denselben Mechanismus lösen.
- Ist die Spalte `datum` neben `DATETIME`-Beginn noch nötig (Beginn ist
  optional)?
- Speicherformat für Datum/Zeit in Room (SQLite kennt kein DATETIME:
  ISO-Text oder Epoch-Zahl, ggf. TypeConverter).
- Braucht `spiel_event_teilnehmer` einen eigenen Änderungszeitstempel, oder
  ändert eine Punktekorrektur den Zeitstempel des Events?
- Umgang mit Löschungen (Unterscheidung "gelöscht" vs. "nie hochgeladen").
- Fremdschlüssel in `SpielEventTeilnehmer` auf geräteübergreifend gültige
  Spieler-IDs umstellen.
- Mehrfache Collector in `datenLaden()` vermeiden (wird bei jedem Aufruf
  erneut gestartet).

Voraussetzung: Die neuen Spalten sind eine Schemaänderung. Dafür erste
echte Room-Migration schreiben, statt `fallbackToDestructiveMigration`
zu nutzen.

Vorher erledigen (vor Beginn von Schritt 7): `applicationId`, `namespace`
und Kotlin-Package von `com.example.spiele_statistiken` auf die eigene
Domain umbenennen (z. B. `de.thurnay.…`). Grund: `com.example` wird vom
Play Store abgelehnt, die `applicationId` ist nach dem ersten Upload nicht
mehr änderbar, und der Pfad der Room-Schemas (`app/schemas/<package>…`)
soll feststehen, bevor die erste echte Migration darauf aufbaut. Eine neue
`applicationId` ist für Android eine andere App — lokale Daten (Room,
SharedPreferences) der alten Installation werden nicht übernommen.

**Schritt 8 — offen: Store-Vorbereitung.** Alles, was für die
Veröffentlichung im Play Store nötig ist.
- `fallbackToDestructiveMigration(true)` entfernen (siehe Fallstricke).
- Prüfen, dass die `applicationId` umgestellt ist (wird bereits vor
  Schritt 7 erledigt, siehe dort).
- Datenschutzerklärung: Im Online-Modus gehen Spielernamen, Gruppen und
  E-Mail-Adressen an den Server. Erklärung erstellen (z. B. auf
  thurnay.de), im Store-Eintrag und in der App (About-Seite) verlinken.
- Versionsnummer auf der About-Seite nicht hart kodieren (`"1.0.0"`),
  sondern `versionName` aus `app/build.gradle.kts` lesen (aktuell `"1.0"`).
- Kontakt-E-Mail: antippbar machen (Mailprogramm öffnen). Entschieden:
  eigene Projektadresse statt der privaten (muss noch angelegt werden).
- Open-Source-Lizenzhinweise in der App anzeigen (u. a. Retrofit,
  Apache 2.0).
- About-Seite scrollbar machen (`verticalScroll`), da sie länger wird.
- `HttpLoggingInterceptor` in `RetrofitClient` loggt mit `Level.BODY` alle
  Request-Bodys ins Logcat, also auch Kennwörter. Vor der Veröffentlichung
  entfernen oder nur im Debug-Build aktivieren (`BuildConfig.DEBUG`).

**Schritt 9 — Feinschliff.** Datumseingabe international machen (auch MM/DD/YYYY akzeptieren etc.)
Löschen von Spiel-Events geht aktuell immer, vielleicht am gleichen Tag direkt zulassen und sonst vor dem löschen einmal rückfragen "spiel-eintrag löschen?"
Siegerermittlung bei Gleichstand: `berechneStatistiken` nutzt
`maxByOrNull`/`minByOrNull` und zählt damit genau einen Sieger pro Event.
Bei Canasta (Paare mit gleicher Punktzahl) oder echtem Gleichstand bekommt
nur einer den Sieg, abhängig von der Listenreihenfolge. Stattdessen prüfen,
ob die eigene Punktzahl der besten Punktzahl des Events entspricht — dann
zählen alle Teilnehmer mit Bestwert als Sieger.
Canasta-Paare sind aus den Daten ableitbar (gleiche Punktzahl im selben
Event), eine Paar-Auswertung wäre ohne Änderung am Datenmodell möglich.
Grenze: Haben beide Paare exakt gleich viele Punkte, sind die Paare nicht
mehr unterscheidbar.

## Bekannte Fallstricke

- `SQLiteConstraintException` bei Foreign-Key-Verletzungen gezielt fangen,
  nicht über ein generisches `Exception`.
- `fallbackToDestructiveMigration(true)` ist bewusst nur für die
  Entwicklungsphase gesetzt und muss vor der Veröffentlichung raus.
- `maxByOrNull` / `minByOrNull` statt `maxBy` / `minBy` verwenden — Letztere
  werfen bei leerer Liste eine `NoSuchElementException`.
- Der Gewinnmodus muss überall dort berücksichtigt werden, wo Gewinner
  ermittelt oder Teilnehmer sortiert werden — nicht nur in der Statistik,
  sondern auch in der Events-Übersicht.
- Punktegleichstand ist bei Rommé technisch ausgeschlossen und bei Kniffel
  praktisch nie aufgetreten. Bei Canasta mit Paaren wäre er relevant, ist aber
  bisher nicht modelliert.

## Arbeitsweise

- Das Projekt wird in nummerierten Schritten entwickelt. Neue Arbeit ordnet
  sich in diese Schrittfolge ein.
- Vor größeren Umbauten committen.
- Änderungen bevorzugt schrittweise und nachvollziehbar statt in einem großen
  Wurf.

## Commands

All Gradle commands use the wrapper from the repo root.

```bash
./gradlew assembleDebug                 # build debug APK
./gradlew installDebug                  # build + install on connected device/emulator
./gradlew test                          # JVM unit tests (app/src/test)
./gradlew test --tests "com.example.spiele_statistiken.ExampleUnitTest"   # single test class
./gradlew connectedAndroidTest          # instrumented tests (needs device/emulator)
./gradlew lint                          # Android lint; report in app/build/reports/lint-results-debug.html
```

Only stub example tests exist so far.

## Toolchain

`compileSdk`/`targetSdk` 36, `minSdk` 26, Java 11. Konkrete Versionen von
Gradle, AGP, Kotlin und KSP stehen in `gradle/libs.versions.toml` — dort
nachsehen statt hier. Seit KSP 2.3 ist die KSP-Version nicht mehr an die
Kotlin-Version gekoppelt.
## App architecture

Single-Activity Compose app. `MainActivity` → `MainScreen` holds the `NavHost` and a
`BottomNavBar`; routes are plain strings (`neues_event`, `events`, `statistik`,
`spiel_typen`, `spieler_detail/{spielerId}`, `einstellungen`, `about`). Start destination
is `neues_event`.

**One shared ViewModel.** `SpielerStatistikViewModel` (an `AndroidViewModel`) is created
once in `MainScreen` via `viewModel()` and passed to every screen. There is no DI framework
and no per-screen ViewModel.

**Data layers:**
- `data/` — Room. `AppDatabase` (singleton, `version = 6`, `fallbackToDestructiveMigration`,
  schemas exported to `app/schemas/`). Entities: `Spieler`, `SpielEvent`,
  `SpielEventTeilnehmer` (join table with composite PK), `SpielTyp`. DAOs in `Daos.kt`,
  wrapped by `Repository`. **Bumping schema requires incrementing the `@Database` version**;
  destructive migration means local data is wiped on schema change.
- `network/` — Retrofit client (`RetrofitClient`, base URL `https://thurnay.de/apps/spstat/api/`)
  talking to the PHP backend. All calls `POST` to `.` with an `ApiRequest` body whose `cmd`
  field selects the operation; `ApiService` declares one method per response shape.
  `RemoteRepository` builds the requests.
- `AppPreferences` — `SharedPreferences` wrapper for sync state: `gruppenId`, `gruppenName`,
  `email`, `syncModus` (`"lokal"` / `"online"`), `istFreigeschaltet`.

**Local-first sync model.** Room is the source of truth. When
`istOnline && istFreigeschaltet`, `datenLaden()` overlays remote data into the
`_spielerListe` / `_spielTypListe` / `_eventListe` StateFlows (falling back to local on
error); otherwise those flows mirror the Room flows. Screens read the StateFlows, not the
raw repository flows, so both modes look the same to the UI. A "Gruppe" (group, name +
password) is the sync account; online mode must be manually unlocked server-side
(`freigeschaltet`).

**Statistics** are computed client-side in `StatistikScreen.kt` (`berechneStatistiken`),
grouped per `SpielTyp`. `SpielTyp.gewinnmodus` (`"wenigste"` / `"meiste"`) decides whether
low or high score wins.

## PHP backend (`api/`)

Single entry point `api/index.php`: reads JSON body, validates `cmd` against an allow-list,
then `require`s `api/commands/<cmd>.php`. Shared helpers in `api/config.php` (`getDB()` PDO,
`pruefeFreischaltung()`) and `api/tools.inc.php` (password hashing, random tokens). MySQL
tables are prefixed `spstat_`. Email (password reset) via bundled PHPMailer.

Deployed by SFTP-on-save (VS Code SFTP extension config in `api/.vscode/sftp.json`) to
shared hosting. `.htaccess` routes all non-file requests to `index.php`.

**Secrets:** `api/config.php` and `api/.vscode/sftp.json` are git-ignored and hold live DB,
email, and FTP credentials. Never commit them or copy their contents elsewhere.

## Localization

Localization was recently started and is incomplete. `res/values/strings.xml` is the
default (English), `res/values-de/strings.xml` is German. Most UI strings are still
hardcoded German literals in the Compose code; migrate them to `strings.xml` when touching a
screen.
