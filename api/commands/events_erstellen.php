<?php
$gruppenId = $body['gruppen_id'] ?? null;
$datum = trim($body['datum'] ?? '');
$anzahlSpiele = $body['anzahl_spiele'] ?? null;
$spielTypId = $body['spiel_typ_id'] ?? null;
$startzeit = trim($body['startzeit'] ?? '');
$endzeit = trim($body['endzeit'] ?? '');
$teilnehmer = $body['teilnehmer'] ?? [];

if (!$gruppenId || empty($datum) || !$anzahlSpiele) {
    meldung_mit_log(FehlerMeldung::UngueltigeAnfrage, 'events_erstellen: gruppen_id, datum oder anzahl_spiele fehlt');
}

pruefeFreischaltung($db, $gruppenId);

if (count($teilnehmer) < 2) {
    meldung_mit_log(FehlerMeldung::UngueltigeAnfrage, 'events_erstellen: weniger als 2 Teilnehmer');
}

try {
    $db->beginTransaction();

    $stmt = $db->prepare("
        INSERT INTO spstat_spiel_event
        (gruppen_id, spiel_typ_id, datum, startzeit, endzeit, anzahl_spiele)
        VALUES (?, ?, ?, ?, ?, ?)
    ");
    $stmt->execute([$gruppenId, $spielTypId, $datum, $startzeit, $endzeit, $anzahlSpiele]);
    $eventId = $db->lastInsertId();

    $stmtT = $db->prepare("
        INSERT INTO spstat_spiel_event_teilnehmer (event_id, spieler_id, punkte)
        VALUES (?, ?, ?)
    ");
    foreach ($teilnehmer as $t) {
        $stmtT->execute([$eventId, $t['spieler_id'], $t['punkte']]);
    }

    $db->commit();
    meldung_response(ErfolgsMeldung::EventErstellt, [], ['id' => $eventId]);

} catch (PDOException $e) {
    $db->rollBack();
    meldung_mit_log(FehlerMeldung::Serverfehler, 'events_erstellen: ' . $e->getMessage());
}
?>