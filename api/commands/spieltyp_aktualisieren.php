<?php
$spielTypId = $body['id'] ?? null;
$name = trim($body['name'] ?? '');
$gewinnmodus = $body['gewinnmodus'] ?? 'wenigste';
$rundenRelevant = $body['runden_relevant'] ?? 1;
$gruppenId = $body['gruppen_id'] ?? null;

pruefeFreischaltung($db, $gruppenId);

if (!$spielTypId || empty($name)) {
    meldung_mit_log(FehlerMeldung::UngueltigeAnfrage, 'spieltyp_aktualisieren: id oder name fehlt');
}

if (!in_array($gewinnmodus, ['wenigste', 'meiste'])) {
    meldung_mit_log(FehlerMeldung::UngueltigeAnfrage, 'spieltyp_aktualisieren: ungueltiger gewinnmodus: ' . $gewinnmodus);
}

$stmt = $db->prepare("UPDATE spstat_spiel_typ SET name = ?, gewinnmodus = ?, runden_relevant = ? WHERE id = ? and gruppen_id = ?");
$stmt->execute([$name, $gewinnmodus, $rundenRelevant, $spielTypId, $gruppenId]);

meldung_response(ErfolgsMeldung::SpielTypAktualisiert);
?>