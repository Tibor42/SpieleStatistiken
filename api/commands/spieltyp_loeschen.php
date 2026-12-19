<?php
$spielTypId = $body['id'] ?? null;
$gruppenId = $body['gruppen_id'] ?? null;

pruefeFreischaltung($db, $gruppenId);

if (!$spielTypId) {
    meldung_mit_log(FehlerMeldung::UngueltigeAnfrage, 'spieltyp_loeschen: id fehlt');
}

try {
    $stmt = $db->prepare("DELETE FROM spstat_spiel_typ WHERE id = ? AND gruppen_id = ?");
    $stmt->execute([$spielTypId, $gruppenId]);
    meldung_response(ErfolgsMeldung::SpielTypGeloescht);
} catch (PDOException $e) {
    meldung_response(FehlerMeldung::SpielTypHatEvents);
}
?>