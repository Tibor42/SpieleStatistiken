<?php
$name = trim($body['name'] ?? '');
$kennwort = trim($body['kennwort'] ?? '');
$email = trim($body['email'] ?? '');

if (empty($name) || empty($kennwort) || empty($email)) {
    meldung_mit_log(FehlerMeldung::UngueltigeAnfrage, 'gruppen_email_setzen: Name, Email oder Kennwort fehlt');
}

$stmt = $db->prepare("SELECT * FROM spstat_gruppen WHERE name = ?");
$stmt->execute([$name]);
$gruppe = $stmt->fetch();

if (!$gruppe || !kennwort_verify($kennwort, $gruppe['kennwort_hash'])) {
    meldung_response(FehlerMeldung::LoginFehlgeschlagen);
}

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    meldung_response(FehlerMeldung::EmailUngueltig);
}

$stmt = $db->prepare("UPDATE spstat_gruppen SET email = ? where id =?");
$stmt->execute([$email,$gruppe['id']] );

meldung_response(ErfolgsMeldung::EmailGesetzt, [$email], [
    'id' => $gruppe['id'],
    'name' => $gruppe['name'],
]);
?>
