-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: localhost
-- Erstellungszeit: 25. Okt 2026 um 17:48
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
-- Tabellenstruktur für Tabelle `spstat_passwort_resets`
--

CREATE TABLE `spstat_passwort_resets` (
  `reset_id` int(10) UNSIGNED NOT NULL,
  `gruppe_id` int(11) NOT NULL,
  `code_hash` char(64) NOT NULL,
  `ablauf` datetime NOT NULL,
  `versuche` tinyint(3) UNSIGNED NOT NULL DEFAULT 0,
  `verwendet` tinyint(1) NOT NULL DEFAULT 0,
  `ip_adresse` varchar(45) DEFAULT NULL,
  `erstellt_am` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Indizes der exportierten Tabellen
--

--
-- Indizes für die Tabelle `spstat_passwort_resets`
--
ALTER TABLE `spstat_passwort_resets`
  ADD PRIMARY KEY (`reset_id`),
  ADD UNIQUE KEY `gruppe_id` (`gruppe_id`),
  ADD KEY `idx_ablauf` (`ablauf`);

--
-- AUTO_INCREMENT für exportierte Tabellen
--

--
-- AUTO_INCREMENT für Tabelle `spstat_passwort_resets`
--
ALTER TABLE `spstat_passwort_resets`
  MODIFY `reset_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- Constraints der exportierten Tabellen
--

--
-- Constraints der Tabelle `spstat_passwort_resets`
--
ALTER TABLE `spstat_passwort_resets`
  ADD CONSTRAINT `fk_reset_gruppe` FOREIGN KEY (`gruppe_id`) REFERENCES `spstat_gruppen` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
