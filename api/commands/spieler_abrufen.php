<?php
$gruppenId = $body['gruppen_id'] ?? null;

if (!$gruppenId) {
    meldung_mit_log(FehlerMeldung::UngueltigeAnfrage, 'spieler_abrufen: gruppen_id fehlt');
}

pruefeFreischaltung($db, $gruppenId);

$stmt = $db->prepare("SELECT * FROM spstat_spieler WHERE gruppen_id = ? ORDER BY vorname ASC");
$stmt->execute([$gruppenId]);

json_response(200, $stmt->fetchAll());
?>