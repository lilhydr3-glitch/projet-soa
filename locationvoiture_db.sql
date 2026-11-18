-- ============================================================
--  Base de donnees : locationvoiture_db
--  Projet : Mes Locations - agence de location de voitures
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
--  Table : agence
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
  date_mise_en_service DATE,
  agence_id_agence BIGINT,
  PRIMARY KEY (id_voiture),
  CONSTRAINT fk_voiture_agence
    FOREIGN KEY (agence_id_agence) REFERENCES agence (id_agence)
    ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
--  Donnees : agences
-- ------------------------------------------------------------
INSERT INTO agence (nom_agence, ville, telephone, description) VALUES
  ('Tunis Car Rental', 'Tunis', '+216 71 000 000', 'Agence de location au centre de la capitale'),
  ('Sahel Auto', 'Sousse', '+216 73 000 000', 'Location de voitures dans le Sahel tunisien'),
  ('Sfax Mobility', 'Sfax', '+216 74 000 000', 'Agence de location dans le sud-est'),
  ('Djerba Drive', 'Djerba', '+216 75 000 000', 'Location de voitures sur l''ile de Djerba'),
  ('Cap Bon Rent', 'Hammamet', '+216 72 000 000', 'Agence pour explorer Hammamet et le Cap Bon'),
  ('Monastir Cars', 'Monastir', '+216 73 111 111', 'Location de voitures pres de l''aeroport');

-- ------------------------------------------------------------
--  Donnees : voitures (prix journaliers en dinars tunisiens)
-- ------------------------------------------------------------
INSERT INTO voiture
  (marque, modele, immatriculation, prix_jour, couleur, annee, disponible, date_mise_en_service, agence_id_agence)
VALUES
  ('Renault', 'Clio', 'TUN 1234', 120, 'Blanc', 2023, TRUE, '2023-06-12', 1),
  ('Hyundai', 'i20', 'TUN 2345', 135, 'Gris', 2024, TRUE, '2024-02-18', 1),
  ('Peugeot', '208', 'TUN 3456', 150, 'Rouge', 2023, TRUE, '2023-09-20', 2),
  ('Volkswagen', 'Polo', 'TUN 4567', 160, 'Noir', 2022, FALSE, '2022-11-05', 2),
  ('Fiat', 'Tipo', 'TUN 5678', 180, 'Bleu', 2024, TRUE, '2024-01-15', 3),
  ('Kia', 'Picanto', 'TUN 6789', 110, 'Blanc', 2022, TRUE, '2022-04-10', 4),
  ('Toyota', 'Yaris', 'TUN 7890', 175, 'Argent', 2024, TRUE, '2024-03-01', 5),
  ('Dacia', 'Logan', 'TUN 8901', 125, 'Gris', 2021, TRUE, '2021-06-12', 6),
  ('Citroen', 'C3', 'TUN 9012', 140, 'Bleu nuit', 2023, TRUE, '2023-05-22', 1),
  ('Seat', 'Ibiza', 'TUN 1122', 155, 'Blanc', 2024, TRUE, '2024-04-03', 3),
  ('Mercedes', 'Classe A', 'TUN 2233', 320, 'Noir', 2024, FALSE, '2024-06-01', 1),
  ('BMW', 'Serie 1', 'TUN 3344', 300, 'Blanc', 2023, TRUE, '2023-12-11', 5);
