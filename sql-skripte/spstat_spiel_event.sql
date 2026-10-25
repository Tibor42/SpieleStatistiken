-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: localhost
-- Erstellungszeit: 25. Okt 2026 um 17:41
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
-- Tabellenstruktur für Tabelle `spstat_spiel_event`
--

CREATE TABLE `spstat_spiel_event` (
  `id` int(11) NOT NULL,
  `gruppen_id` int(11) NOT NULL,
  `spiel_typ_id` int(11) DEFAULT NULL,
  `datum` varchar(20) NOT NULL,
  `startzeit` varchar(10) DEFAULT '',
  `endzeit` varchar(10) DEFAULT '',
  `anzahl_spiele` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Indizes der exportierten Tabellen
--

--
-- Indizes für die Tabelle `spstat_spiel_event`
--
ALTER TABLE `spstat_spiel_event`
  ADD PRIMARY KEY (`id`),
  ADD KEY `gruppen_id` (`gruppen_id`),
  ADD KEY `spiel_typ_id` (`spiel_typ_id`);

--
-- AUTO_INCREMENT für exportierte Tabellen
--

--
-- AUTO_INCREMENT für Tabelle `spstat_spiel_event`
--
ALTER TABLE `spstat_spiel_event`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- Constraints der exportierten Tabellen
--

--
-- Constraints der Tabelle `spstat_spiel_event`
--
ALTER TABLE `spstat_spiel_event`
  ADD CONSTRAINT `spstat_spiel_event_ibfk_1` FOREIGN KEY (`gruppen_id`) REFERENCES `spstat_gruppen` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `spstat_spiel_event_ibfk_2` FOREIGN KEY (`spiel_typ_id`) REFERENCES `spstat_spiel_typ` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
