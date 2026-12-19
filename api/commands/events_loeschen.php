<?php
$eventId = $body['id'] ?? null;
$gruppenId = $body['gruppen_id'] ?? null;

if (!$eventId) {
    meldung_mit_log(FehlerMeldung::UngueltigeAnfrage, 'events_loeschen: id fehlt');
}

pruefeFreischaltung($db, $gruppenId);

try {
    $stmt = $db->prepare("DELETE FROM spstat_spiel_event WHERE id = ? AND gruppen_id = ?");
    $stmt->execute([$eventId, $gruppenId]);
    meldung_response(ErfolgsMeldung::EventGeloescht);
} catch (PDOException $e) {
    meldung_mit_log(FehlerMeldung::Serverfehler, 'events_loeschen: ' . $e->getMessage());
}
?>