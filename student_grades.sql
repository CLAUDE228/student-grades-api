-- phpMyAdmin SQL Dump
-- version 5.2.0
-- https://www.phpmyadmin.net/
--
-- Hôte : 127.0.0.1
-- Généré le : sam. 21 fév. 2026 à 17:34
-- Version du serveur : 10.4.25-MariaDB
-- Version de PHP : 8.0.23

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de données : `student_grades`
--

-- --------------------------------------------------------

--
-- Structure de la table `courses`
--

CREATE TABLE `courses` (
  `id` bigint(20) NOT NULL,
  `code` varchar(255) NOT NULL,
  `name` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Déchargement des données de la table `courses`
--

INSERT INTO `courses` (`id`, `code`, `name`) VALUES
(1, 'MATH101', 'Math'),
(2, 'PHY101', 'Physics'),
(3, 'CHEM101', 'Chemistry'),
(4, 'BIO101', 'Biology'),
(5, 'HIS101', 'History'),
(6, 'GEO101', 'Geography'),
(7, 'LIT101', 'Literature'),
(8, 'ECO101', 'Economics'),
(9, 'PHI101', 'Philosophy'),
(10, 'CS101', 'Computer Science');

-- --------------------------------------------------------

--
-- Structure de la table `enrollments`
--

CREATE TABLE `enrollments` (
  `id` bigint(20) NOT NULL,
  `enrolled_at` datetime(6) NOT NULL,
  `course_id` bigint(20) NOT NULL,
  `student_id` bigint(20) NOT NULL,
  `semester` varchar(10) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Déchargement des données de la table `enrollments`
--

INSERT INTO `enrollments` (`id`, `enrolled_at`, `course_id`, `student_id`, `semester`) VALUES
(1, '2026-02-21 16:23:20.000000', 1, 1, '2026-S1'),
(2, '2026-02-21 16:23:20.000000', 2, 1, '2026-S1'),
(3, '2026-02-21 16:23:20.000000', 3, 1, '2026-S1'),
(4, '2026-02-21 16:23:20.000000', 1, 2, '2026-S1'),
(5, '2026-02-21 16:23:20.000000', 4, 2, '2026-S1'),
(6, '2026-02-21 16:23:20.000000', 5, 2, '2026-S1'),
(7, '2026-02-21 16:23:20.000000', 2, 3, '2026-S1'),
(8, '2026-02-21 16:23:20.000000', 3, 3, '2026-S1'),
(9, '2026-02-21 16:23:20.000000', 6, 3, '2026-S1'),
(10, '2026-02-21 16:23:20.000000', 3, 4, '2026-S1'),
(11, '2026-02-21 16:23:20.000000', 4, 4, '2026-S1'),
(12, '2026-02-21 16:23:20.000000', 7, 4, '2026-S1'),
(13, '2026-02-21 16:23:20.000000', 4, 5, '2026-S1'),
(14, '2026-02-21 16:23:20.000000', 5, 5, '2026-S1'),
(15, '2026-02-21 16:23:20.000000', 8, 5, '2026-S1'),
(16, '2026-02-21 16:23:20.000000', 5, 6, '2026-S1'),
(17, '2026-02-21 16:23:20.000000', 6, 6, '2026-S1'),
(18, '2026-02-21 16:23:20.000000', 9, 6, '2026-S1'),
(19, '2026-02-21 16:23:20.000000', 6, 7, '2026-S2'),
(20, '2026-02-21 16:23:20.000000', 7, 7, '2026-S2'),
(21, '2026-02-21 16:23:20.000000', 10, 7, '2026-S2'),
(22, '2026-02-21 16:23:20.000000', 7, 8, '2026-S2'),
(23, '2026-02-21 16:23:20.000000', 8, 8, '2026-S2'),
(24, '2026-02-21 16:23:20.000000', 9, 8, '2026-S2');

-- --------------------------------------------------------

--
-- Structure de la table `grades`
--

CREATE TABLE `grades` (
  `id` bigint(20) NOT NULL,
  `grade_value` double NOT NULL,
  `course_id` bigint(20) NOT NULL,
  `student_id` bigint(20) NOT NULL,
  `semester` varchar(10) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Déchargement des données de la table `grades`
--

INSERT INTO `grades` (`id`, `grade_value`, `course_id`, `student_id`, `semester`) VALUES
(1, 17.5, 1, 1, '2026-S1'),
(2, 12, 2, 1, '2026-S1'),
(3, 15.5, 3, 1, '2026-S1'),
(4, 18, 1, 2, '2026-S1'),
(5, 14, 4, 2, '2026-S1'),
(6, 13.5, 5, 2, '2026-S1'),
(7, 15, 2, 3, '2026-S1'),
(8, 16, 3, 3, '2026-S1'),
(9, 12.5, 6, 3, '2026-S1'),
(10, 16.5, 3, 4, '2026-S1'),
(11, 11.5, 4, 4, '2026-S1'),
(12, 14, 7, 4, '2026-S1'),
(13, 10, 4, 5, '2026-S1'),
(14, 14, 5, 5, '2026-S1'),
(15, 13, 8, 5, '2026-S1'),
(16, 19, 5, 6, '2026-S1'),
(17, 15, 6, 6, '2026-S1'),
(18, 16, 9, 6, '2026-S1'),
(19, 13.5, 6, 7, '2026-S2'),
(20, 16.5, 7, 7, '2026-S2'),
(21, 17, 10, 7, '2026-S2'),
(22, 12.5, 7, 8, '2026-S2'),
(23, 18.5, 8, 8, '2026-S2'),
(24, 15.5, 9, 8, '2026-S2');

-- --------------------------------------------------------

--
-- Structure de la table `semesters`
--

CREATE TABLE `semesters` (
  `code` varchar(10) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Déchargement des données de la table `semesters`
--

INSERT INTO `semesters` (`code`) VALUES
('2025-S1'),
('2025-S2'),
('2026-S1'),
('2026-S2'),
('2027-S1'),
('2027-S2');

-- --------------------------------------------------------

--
-- Structure de la table `students`
--

CREATE TABLE `students` (
  `id` bigint(20) NOT NULL,
  `email` varchar(255) NOT NULL,
  `first_name` varchar(255) NOT NULL,
  `last_name` varchar(255) NOT NULL,
  `gender` enum('MALE','FEMALE','OTHER') NOT NULL,
  `nationality` varchar(255) NOT NULL,
  `payment_rate` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Déchargement des données de la table `students`
--

INSERT INTO `students` (`id`, `email`, `first_name`, `last_name`, `gender`, `nationality`, `payment_rate`) VALUES
(1, 'aya@school.com', 'Aya', 'Benali', 'FEMALE', 'Maroc', 55),
(2, 'nora@school.com', 'Nora', 'Khalil', 'FEMALE', 'Tunisie', 30),
(3, 'omar@school.com', 'Omar', 'Hassan', 'MALE', 'Algerie', 20),
(4, 'sara@school.com', 'Sara', 'Amrani', 'FEMALE', 'Maroc', 55),
(5, 'yassine@school.com', 'Yassine', 'Boukari', 'MALE', 'Maroc', 30),
(6, 'lina@school.com', 'Lina', 'Fares', 'FEMALE', 'Tunisie', 20),
(7, 'hicham@school.com', 'Hicham', 'Saadi', 'MALE', 'Algerie', 55),
(8, 'maya@school.com', 'Maya', 'Gharbi', 'FEMALE', 'Maroc', 30);

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `courses`
--
ALTER TABLE `courses`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK_61og8rbqdd2y28rx2et5fdnxd` (`code`);

--
-- Index pour la table `enrollments`
--
ALTER TABLE `enrollments`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKi0g6mfijtuh199nj653nva6j5` (`student_id`,`course_id`),
  ADD UNIQUE KEY `UK69pqxcfxw1uhaty2dg9hp16dq` (`student_id`,`course_id`,`semester`),
  ADD KEY `FKho8mcicp4196ebpltdn9wl6co` (`course_id`);

--
-- Index pour la table `grades`
--
ALTER TABLE `grades`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKox7bxu57m6gpmeeyj38rfrdw9` (`course_id`),
  ADD KEY `FK13a16545m7vvrcspc999r15s9` (`student_id`);

--
-- Index pour la table `semesters`
--
ALTER TABLE `semesters`
  ADD PRIMARY KEY (`code`);

--
-- Index pour la table `students`
--
ALTER TABLE `students`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK_e2rndfrsx22acpq2ty1caeuyw` (`email`);

--
-- AUTO_INCREMENT pour les tables déchargées
--

--
-- AUTO_INCREMENT pour la table `courses`
--
ALTER TABLE `courses`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT pour la table `enrollments`
--
ALTER TABLE `enrollments`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=28;

--
-- AUTO_INCREMENT pour la table `grades`
--
ALTER TABLE `grades`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=25;

--
-- AUTO_INCREMENT pour la table `students`
--
ALTER TABLE `students`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `enrollments`
--
ALTER TABLE `enrollments`
  ADD CONSTRAINT `FK8kf1u1857xgo56xbfmnif2c51` FOREIGN KEY (`student_id`) REFERENCES `students` (`id`),
  ADD CONSTRAINT `FKho8mcicp4196ebpltdn9wl6co` FOREIGN KEY (`course_id`) REFERENCES `courses` (`id`);

--
-- Contraintes pour la table `grades`
--
ALTER TABLE `grades`
  ADD CONSTRAINT `FK13a16545m7vvrcspc999r15s9` FOREIGN KEY (`student_id`) REFERENCES `students` (`id`),
  ADD CONSTRAINT `FKox7bxu57m6gpmeeyj38rfrdw9` FOREIGN KEY (`course_id`) REFERENCES `courses` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
