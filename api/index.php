<?php
require_once 'config.php';
require_once 'tools.inc.php';
require_once 'meldungen.inc.php';

header('Content-Type: application/json');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: POST, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type');

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

$body = json_decode(file_get_contents('php://input'), true) ?? [];
$cmd = $body['cmd'] ?? '';

if (empty($cmd)) {
    meldung_mit_log(FehlerMeldung::UngueltigeAnfrage, 'index: kein Commando angegeben');
    exit();
}

// Erlaubte Commands
$commands = [
    'gruppe_erstellen',
    'gruppe_beitreten',
    'spieler_abrufen',
    'spieler_erstellen',
    'spieler_aktualisieren',
    'spieler_loeschen',
    'spieltypen_abrufen',
    'spieltyp_erstellen',
    'spieltyp_aktualisieren',
    'spieltyp_loeschen',
    'events_abrufen',
    'events_erstellen',
    'events_loeschen',
    'gruppen_email_setzen',
    'kennwort_reset_anfordern',
    'kennwort_reset_durchfuehren',
];

if (!in_array($cmd, $commands)) {
    meldung_mit_log(FehlerMeldung::UngueltigeAnfrage, 'index: unbekanntes Commando: ' . $cmd);
    exit();
}

$db = getDB();

if (random_int(1, 100) <= 5) {
    $stmt = $db->prepare("DELETE FROM spstat_login_errors WHERE erstellt_am < NOW() - INTERVAL 1 HOUR");
    $stmt->execute();
    $stmt = $db->prepare("DELETE FROM spstat_passwort_resets WHERE ablauf < NOW() - INTERVAL 1 HOUR");
    $stmt->execute();
}

$cmdFile = 'commands/' . $cmd . '.php';

if (!file_exists($cmdFile)) {
    meldung_mit_log(FehlerMeldung::Serverfehler, 'index: Commando nicht implementiert: ' . $cmd);
    exit();
}

try {
    require $cmdFile;
} catch (Throwable $e) {
    meldung_mit_log(FehlerMeldung::Serverfehler, 'Exception: ' . $e->getMessage());
}

function json_response(int $code, array $data): void {
    http_response_code($code);
    echo json_encode($data);
    exit();
}

?>
