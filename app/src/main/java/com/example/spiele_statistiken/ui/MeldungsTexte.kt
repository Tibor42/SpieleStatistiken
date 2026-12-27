package com.example.spiele_statistiken.ui

import androidx.annotation.StringRes
import com.example.spiele_statistiken.R

// =====================================================================
// Zentrale Zuordnung: Meldungs-Code vom Server -> String-Ressource.
//
// Gegenstück im Backend: api/meldungen.inc.php (FehlerMeldung /
// ErfolgsMeldung). Neue Codes an beiden Stellen eintragen.
//
// Unbekannter oder fehlender Code -> `standard` (allgemeiner Fehlertext).
// Ressourcen mit Platzhaltern brauchen passende Parameter, sonst wirft
// das Formatieren beim Anzeigen eine MissingFormatArgumentException.
// =====================================================================

@StringRes
fun meldungZuRessource(
    code: String?,
    @StringRes standard: Int = R.string.fehler_allgemein
): Int {
    return when (code) {
        // ---- Fehler ----
        // Entwickler- und Serverfehler: bewusst nur der allgemeine Text
        "ungueltige_anfrage"   -> R.string.fehler_allgemein
        "serverfehler"         -> R.string.fehler_allgemein
        "login_fehlgeschlagen" -> R.string.fehler_login_fehlgeschlagen
        "zu_viele_versuche"    -> R.string.fehler_zu_viele_versuche
        "gruppe_existiert"     -> R.string.fehler_gruppe_existiert


        // ---- Erfolg ----
        "gruppe_beigetreten"   -> R.string.meldung_gruppe_beigetreten   // %1$s = Gruppenname

        "gruppe_erstellt"      -> R.string.meldung_gruppe_erstellt      // %1$s = Gruppenname"
        else                   -> standard
    }
}
