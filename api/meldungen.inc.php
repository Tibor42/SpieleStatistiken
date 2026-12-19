<?php

// =====================================================================
// Meldungs-Codes für die App.
//
// Die App pflegt alle Texte selbst (strings.xml) und übersetzt den Code
// in eine String-Ressource. Gegenstück in der App: das `when` im
// SpielerStatistikViewModel. Neue Codes immer an beiden Stellen
// eintragen — ein in der App unbekannter Code zeigt dort den
// allgemeinen Fehlertext.
//
// Die Werte (z. B. 'login_fehlgeschlagen') sind Teil der API und dürfen
// sich nicht mehr ändern, sobald eine App-Version sie kennt.
//
// Neuer case => auch in status() eintragen, sonst wirft match() beim
// Senden dieser Meldung einen UnhandledMatchError (=> 500).
// =====================================================================

interface Meldung
{
    public function status(): int;
}

enum FehlerMeldung: string implements Meldung
{
    // allgemein
    case UngueltigeAnfrage   = 'ungueltige_anfrage';   // fehlerhafte Anfrage der App, Details nur ins Log
    case Serverfehler        = 'serverfehler';         // Datenbank-/Ausnahmefehler, Details nur ins Log
    case NichtFreigeschaltet = 'nicht_freigeschaltet'; // Online-Modus für die Gruppe nicht freigeschaltet
    case GruppeNichtGefunden = 'gruppe_nicht_gefunden';

    // Gruppe / Login
    case GruppeExistiert     = 'gruppe_existiert';
    case LoginFehlgeschlagen = 'login_fehlgeschlagen'; // bewusst ohne Unterscheidung Name/Kennwort
    case ZuVieleVersuche     = 'zu_viele_versuche';
    case EmailUngueltig      = 'email_ungueltig';

    // Kennwort-Reset (bewusst eine Meldung für alle Fälle: verrät nicht,
    // ob Gruppe, Code oder Ablaufzeit das Problem war)
    case ResetFehlgeschlagen = 'reset_fehlgeschlagen';

    // Löschen mit abhängigen Events
    case SpielerHatEvents    = 'spieler_hat_events';
    case SpielTypHatEvents   = 'spieltyp_hat_events';

    public function status(): int
    {
        return match ($this) {
            FehlerMeldung::UngueltigeAnfrage,
            FehlerMeldung::EmailUngueltig,
            FehlerMeldung::ResetFehlgeschlagen => 400,
            FehlerMeldung::LoginFehlgeschlagen => 401,
            FehlerMeldung::NichtFreigeschaltet => 403,
            FehlerMeldung::GruppeNichtGefunden => 404,
            FehlerMeldung::GruppeExistiert,
            FehlerMeldung::SpielerHatEvents,
            FehlerMeldung::SpielTypHatEvents   => 409,
            FehlerMeldung::ZuVieleVersuche     => 429,
            FehlerMeldung::Serverfehler        => 500,
        };
    }
}

enum ErfolgsMeldung: string implements Meldung
{
    // Gruppe / Login
    case GruppeErstellt         = 'gruppe_erstellt';         // Parameter: Gruppenname
    case GruppeBeigetreten      = 'gruppe_beigetreten';      // Parameter: Gruppenname
    case EmailGesetzt           = 'email_gesetzt';           // Parameter: E-Mail

    // Kennwort-Reset (bewusst neutral: verrät nicht, ob die Gruppe existiert)
    case ResetAngefordert       = 'reset_angefordert';
    case KennwortZurueckgesetzt = 'kennwort_zurueckgesetzt';

    // Spieler
    case SpielerAktualisiert    = 'spieler_aktualisiert';
    case SpielerGeloescht       = 'spieler_geloescht';

    // Spieltypen
    case SpielTypAktualisiert   = 'spieltyp_aktualisiert';
    case SpielTypGeloescht      = 'spieltyp_geloescht';

    // Events
    case EventErstellt          = 'event_erstellt';
    case EventGeloescht         = 'event_geloescht';

    public function status(): int
    {
        return match ($this) {
            ErfolgsMeldung::GruppeErstellt,
            ErfolgsMeldung::EventErstellt          => 201,
            ErfolgsMeldung::GruppeBeigetreten,
            ErfolgsMeldung::EmailGesetzt,
            ErfolgsMeldung::ResetAngefordert,
            ErfolgsMeldung::KennwortZurueckgesetzt,
            ErfolgsMeldung::SpielerAktualisiert,
            ErfolgsMeldung::SpielerGeloescht,
            ErfolgsMeldung::SpielTypAktualisiert,
            ErfolgsMeldung::SpielTypGeloescht,
            ErfolgsMeldung::EventGeloescht         => 200,
        };
    }
}

// Einheitliche Antwort an die App:
//   - $daten liegen flach auf der obersten Ebene (z. B. id, name)
//   - 'meldung'   = Code als String
//   - 'parameter' = Werte für die Platzhalter im Text der App (%1$s, ...)
// Beendet das Skript (über json_response).
function meldung_response(Meldung $meldung, array $parameter = [], array $daten = []): void
{
    json_response($meldung->status(), array_merge($daten, [
        'meldung'   => $meldung,
        'parameter' => array_values($parameter),
    ]));
}

// Wie meldung_response, schreibt aber vorher Details ins Server-Log.
// Für Fehler, deren Ursache die App nicht sehen soll (fehlende Parameter,
// Datenbankfehler).
function meldung_mit_log(Meldung $meldung, string $logText): void
{
    error_log($logText, 0);
    meldung_response($meldung);
}

?>
