<?php
$spielerId = $body['id'] ?? null;
$vorname = trim($body['vorname'] ?? '');
$nachname = trim($body['nachname'] ?? '');

$gruppenId = $body['gruppen_id'] ?? null;

pruefeFreischaltung($db, $gruppenId);

if (!$spielerId || empty($vorname)) {
    meldung_mit_log(FehlerMeldung::UngueltigeAnfrage, 'spieler_aktualisieren: id oder vorname fehlt');
}

$stmt = $db->prepare("UPDATE spstat_spieler SET vorname = ?, nachname = ? WHERE id = ? and gruppen_id=?");
$stmt->execute([$vorname, $nachname, $spielerId, $gruppenId]);

meldung_response(ErfolgsMeldung::SpielerAktualisiert);
?>