<?php
$gruppenId = $body['gruppen_id'] ?? null;

pruefeFreischaltung($db, $gruppenId);

if (!$gruppenId) {
    meldung_mit_log(FehlerMeldung::UngueltigeAnfrage, 'spieltypen_abrufen: gruppen_id fehlt');
}

$stmt = $db->prepare("SELECT * FROM spstat_spiel_typ WHERE gruppen_id = ? ORDER BY name ASC");
$stmt->execute([$gruppenId]);

json_response(200, $stmt->fetchAll());
?>