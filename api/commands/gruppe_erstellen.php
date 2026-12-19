<?php
$name = trim($body['name'] ?? '');
$kennwort = trim($body['kennwort'] ?? '');
$email = trim($body['email'] ?? '');

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    $email = null; 
}

if (empty($name) || empty($kennwort)) {
    meldung_mit_log(FehlerMeldung::UngueltigeAnfrage, 'gruppe_erstellen: Name oder Kennwort fehlt');
}

$kennwortHash = kennwort_hash($kennwort);

try {
    $stmt = $db->prepare("INSERT INTO spstat_gruppen (name, kennwort_hash, email) VALUES (?, ?, ?)");
    $stmt->execute([$name, $kennwortHash, $email]);
    $id = $db->lastInsertId();
} catch (PDOException $e) {
    // 1062 = Duplicate entry: Gruppenname ist UNIQUE
    if (($e->errorInfo[1] ?? null) == 1062) {
        meldung_response(FehlerMeldung::GruppeExistiert);
    }
    throw $e;
}

meldung_response(ErfolgsMeldung::GruppeErstellt, [$name], [
    'id' => $id,
    'name' => $name,
    'freigeschaltet' => false,
    'email' => $email,
]);
?>