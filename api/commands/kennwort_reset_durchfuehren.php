<?php

define('NUMBER_OF_TRIES', 5);

$name = trim($body['name'] ?? '');
$kennwort = trim($body['kennwort'] ??'');
$code = trim($body['code'] ??'');

if (empty($name) || empty($kennwort) || empty($code)) {
    meldung_mit_log(FehlerMeldung::UngueltigeAnfrage, 'kennwort_reset_durchfuehren: Gruppenname, Kennwort oder Code fehlt');
}

$kennwortHash = kennwort_hash($kennwort);

$stmt = $db->prepare("SELECT id from spstat_gruppen WHERE name = ?");
$stmt->execute([$name]);
$gruppe = $stmt->fetch();

if (empty($gruppe)) {
    meldung_response(FehlerMeldung::ResetFehlgeschlagen);
}

$id = $gruppe['id'];

$stmt = $db->prepare("SELECT * FROM spstat_passwort_resets WHERE gruppe_id=?");
$stmt->execute([$id]);
$tries = $stmt->fetch();


if (!$tries || $tries['versuche'] >= NUMBER_OF_TRIES) {
    meldung_response(FehlerMeldung::ResetFehlgeschlagen);
} else {
    if (time() > strtotime($tries['ablauf'])) {        
        meldung_response(FehlerMeldung::ResetFehlgeschlagen);
    } else {
        if (  hash_equals($tries['code_hash'], hash('sha256', $code)) ) {
            // alles gut, wir können das Kennwort zurücksetzen
            $stmt = $db->prepare("UPDATE spstat_gruppen SET kennwort_hash=? WHERE id=?");
            $stmt->execute([$kennwortHash, $id]);

            // Löschen des Passwort-Reset-Eintrags
            $stmt = $db->prepare("DELETE FROM spstat_passwort_resets WHERE gruppe_id=?");
            $stmt->execute([$id]);
        } else {
            // versuche hochzählen
            $stmt = $db->prepare("UPDATE spstat_passwort_resets SET versuche= versuche + 1 WHERE gruppe_id=?");
            $stmt->execute([$id]);

            meldung_response(FehlerMeldung::ResetFehlgeschlagen);
        }
    }
}

meldung_response(ErfolgsMeldung::KennwortZurueckgesetzt);
?>
