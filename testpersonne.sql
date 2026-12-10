-- Script SQL de création et peuplement pour le TP ActiveRecord
-- Compatible MySQL / MariaDB (XAMPP / WAMP)

CREATE DATABASE IF NOT EXISTS `testpersonne` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS `test` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `testpersonne`;

-- Suppression préalable des tables si existantes (dans l'ordre des contraintes)
DROP TABLE IF EXISTS `film`;
DROP TABLE IF EXISTS `personne`;

-- Table personne (tout en minuscules comme requis par l'énoncé)
CREATE TABLE `personne` (
  `id` INT AUTO_INCREMENT,
  `nom` VARCHAR(40) NOT NULL,
  `prenom` VARCHAR(40) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Table film
CREATE TABLE `film` (
  `id` INT AUTO_INCREMENT,
  `titre` VARCHAR(40) NOT NULL,
  `id_real` INT DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `id_real` (`id_real`),
  CONSTRAINT `fk_film_personne` FOREIGN KEY (`id_real`) REFERENCES `personne` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insertion des personnes de test
INSERT INTO `personne` (`id`, `nom`, `prenom`) VALUES
(1, 'Spielberg', 'Steven'),
(2, 'Scott', 'Ridley'),
(3, 'Kubrick', 'Stanley'),
(4, 'Fincher', 'David');

-- Insertion des films de test associés aux réalisateurs
INSERT INTO `film` (`id`, `titre`, `id_real`) VALUES
(1, 'Arche perdue', 1),
(2, 'Alien', 2),
(3, 'Blade Runner', 2),
(4, 'Jurassic Park', 1);
