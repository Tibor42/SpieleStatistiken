-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: localhost
-- Erstellungszeit: 25. Okt 2026 um 17:49
-- Server-Version: 10.4.34-MariaDB
-- PHP-Version: 8.3.36

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Datenbank: `db480526`
--

-- --------------------------------------------------------

--
-- Tabellenstruktur für Tabelle `spstat_spiel_event_teilnehmer`
--

CREATE TABLE `spstat_spiel_event_teilnehmer` (
  `event_id` int(11) NOT NULL,
  `spieler_id` int(11) NOT NULL,
  `punkte` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Indizes der exportierten Tabellen
--

--
-- Indizes für die Tabelle `spstat_spiel_event_teilnehmer`
--
ALTER TABLE `spstat_spiel_event_teilnehmer`
  ADD PRIMARY KEY (`event_id`,`spieler_id`),
  ADD KEY `spieler_id` (`spieler_id`);

--
-- Constraints der exportierten Tabellen
--

--
-- Constraints der Tabelle `spstat_spiel_event_teilnehmer`
--
ALTER TABLE `spstat_spiel_event_teilnehmer`
  ADD CONSTRAINT `spstat_spiel_event_teilnehmer_ibfk_1` FOREIGN KEY (`event_id`) REFERENCES `spstat_spiel_event` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `spstat_spiel_event_teilnehmer_ibfk_2` FOREIGN KEY (`spieler_id`) REFERENCES `spstat_spieler` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
