<?php
$spielerId = $body['id'] ?? null;
$gruppenId = $body['gruppen_id'] ?? null;

if (!$spielerId) {
    meldung_mit_log(FehlerMeldung::UngueltigeAnfrage, 'spieler_loeschen: id fehlt');
}

pruefeFreischaltung($db, $gruppenId);

try {
    $stmt = $db->prepare("DELETE FROM spstat_spieler WHERE id = ? AND gruppen_id = ?");
    $stmt->execute([$spielerId, $gruppenId]);
    meldung_response(ErfolgsMeldung::SpielerGeloescht);
} catch (PDOException $e) {
    meldung_response(FehlerMeldung::SpielerHatEvents);
}
?>