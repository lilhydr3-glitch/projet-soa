-- ============================================================
--  Base de donnees : locationvoiture_db
--  Projet : Mes Locations - agence de location de voitures
--  Une seule agence, plusieurs voitures classees par categorie.
--  Compatible avec les entites JPA (Spring Boot)
--
--  ATTENTION : ce script recree les tables (DROP TABLE).
-- ============================================================

CREATE DATABASE IF NOT EXISTS locationvoiture_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE locationvoiture_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS voiture;
DROP TABLE IF EXISTS agence;
SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
--  Table : agence (une seule agence)
-- ------------------------------------------------------------
CREATE TABLE agence (
  id_agence BIGINT NOT NULL AUTO_INCREMENT,
  nom_agence VARCHAR(100) NOT NULL,
  ville VARCHAR(100),
  telephone VARCHAR(30),
  description VARCHAR(255),
  PRIMARY KEY (id_agence)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
--  Table : voiture
-- ------------------------------------------------------------
CREATE TABLE voiture (
  id_voiture BIGINT NOT NULL AUTO_INCREMENT,
  marque VARCHAR(100) NOT NULL,
  modele VARCHAR(100) NOT NULL,
  immatriculation VARCHAR(30),
  prix_jour DOUBLE,
  couleur VARCHAR(50),
  annee INT,
  disponible BOOLEAN,
  categorie VARCHAR(50),
  date_mise_en_service DATE,
  agence_id_agence BIGINT,
  PRIMARY KEY (id_voiture),
  CONSTRAINT fk_voiture_agence
    FOREIGN KEY (agence_id_agence) REFERENCES agence (id_agence)
    ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
--  Donnees : une seule agence
-- ------------------------------------------------------------
INSERT INTO agence (nom_agence, ville, telephone, description) VALUES
  ('Tunis Car Rental', 'Tunis', '+216 71 000 000',
   'Agence unique de location de voitures');

-- ------------------------------------------------------------
--  Donnees : voitures (prix journaliers en dinars tunisiens)
--  Categories : Citadine, Berline, SUV, Sport, Luxe
-- ------------------------------------------------------------
INSERT INTO voiture
  (marque, modele, immatriculation, prix_jour, couleur, annee, disponible,
   categorie, date_mise_en_service, agence_id_agence)
VALUES
  ('Renault', 'Clio', 'TUN 1234', 120, 'Blanc', 2023, TRUE, 'Citadine', '2023-06-12', 1),
  ('Hyundai', 'i20', 'TUN 2345', 135, 'Gris', 2024, TRUE, 'Citadine', '2024-02-18', 1),
  ('Peugeot', '208', 'TUN 3456', 150, 'Rouge', 2023, TRUE, 'Citadine', '2023-09-20', 1),
  ('Volkswagen', 'Polo', 'TUN 4567', 160, 'Noir', 2022, FALSE, 'Citadine', '2022-11-05', 1),
  ('Fiat', 'Tipo', 'TUN 5678', 180, 'Bleu', 2024, TRUE, 'Berline', '2024-01-15', 1),
  ('Kia', 'Picanto', 'TUN 6789', 110, 'Blanc', 2022, TRUE, 'Citadine', '2022-04-10', 1),
  ('Toyota', 'Yaris', 'TUN 7890', 175, 'Argent', 2024, TRUE, 'Citadine', '2024-03-01', 1),
  ('Dacia', 'Logan', 'TUN 8901', 125, 'Gris', 2021, TRUE, 'Berline', '2021-06-12', 1),
  ('Citroen', 'C3', 'TUN 9012', 140, 'Bleu nuit', 2023, TRUE, 'Citadine', '2023-05-22', 1),
  ('Seat', 'Ibiza', 'TUN 1122', 155, 'Blanc', 2024, TRUE, 'Citadine', '2024-04-03', 1),
  ('Mercedes', 'Classe A', 'TUN 2233', 320, 'Noir', 2024, FALSE, 'Luxe', '2024-06-01', 1),
  ('BMW', 'Serie 1', 'TUN 3344', 300, 'Blanc', 2023, TRUE, 'Sport', '2023-12-11', 1),
  ('Dacia', 'Duster', 'TUN 4455', 190, 'Gris', 2024, TRUE, 'SUV', '2024-05-14', 1),
  ('Hyundai', 'Tucson', 'TUN 5566', 260, 'Blanc', 2024, TRUE, 'SUV', '2024-07-09', 1),
  ('Toyota', 'RAV4', 'TUN 6677', 280, 'Bleu', 2023, TRUE, 'SUV', '2023-10-27', 1),
  ('Ford', 'Mustang', 'TUN 7788', 450, 'Rouge', 2022, TRUE, 'Sport', '2022-08-19', 1);

-- ------------------------------------------------------------
--  Verification
-- ------------------------------------------------------------
SELECT 'Agences :' AS info, COUNT(*) AS nb FROM agence;
SELECT 'Voitures :' AS info, COUNT(*) AS nb FROM voiture;
SELECT categorie, COUNT(*) AS nb FROM voiture GROUP BY categorie ORDER BY categorie;
