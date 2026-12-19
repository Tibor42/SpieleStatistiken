<?php
$gruppenId = $body['gruppen_id'] ?? null;
$name = trim($body['name'] ?? '');
$gewinnmodus = $body['gewinnmodus'] ?? 'wenigste';
$rundenRelevant = $body['runden_relevant'] ?? 1;
$gruppenId = $body['gruppen_id'] ?? null;

pruefeFreischaltung($db, $gruppenId);

if (!$gruppenId || empty($name)) {
    meldung_mit_log(FehlerMeldung::UngueltigeAnfrage, 'spieltyp_erstellen: gruppen_id oder name fehlt');
}

if (!in_array($gewinnmodus, ['wenigste', 'meiste'])) {
    meldung_mit_log(FehlerMeldung::UngueltigeAnfrage, 'spieltyp_erstellen: ungueltiger gewinnmodus: ' . $gewinnmodus);
}

$stmt = $db->prepare("INSERT INTO spstat_spiel_typ (gruppen_id, name, gewinnmodus, runden_relevant) VALUES (?, ?, ?, ?)");
$stmt->execute([$gruppenId, $name, $gewinnmodus, $rundenRelevant]);
$id = $db->lastInsertId();

json_response(201, [
    'id' => $id,
    'gruppen_id' => $gruppenId,
    'name' => $name,
    'gewinnmodus' => $gewinnmodus,
    'runden_relevant' => $rundenRelevant
]);
?>