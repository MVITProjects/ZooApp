-- =============================================================
-- ZooApp - Database creation script (structure only)
-- Generated from DiagramSQL/diagram.md
-- Target: PostgreSQL 13+ (tested on 18)
-- Safe to re-run: never drops or deletes data.
--
-- Create the database once (PostgreSQL has no CREATE DATABASE IF NOT EXISTS),
-- then connect to it before running this script:
--   CREATE DATABASE zoo ENCODING 'UTF8';
--   \c zoo
-- =============================================================

-- -------------------------------------------------------------
-- Lookup / parent tables
-- -------------------------------------------------------------

CREATE TABLE IF NOT EXISTS continent (
  id_continent   UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
  continent_name VARCHAR(20) NOT NULL,
  CONSTRAINT uq_continent_name UNIQUE (continent_name)
);

CREATE TABLE IF NOT EXISTS family (
  id_family   UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
  family_name VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS conservation_status (
  id_conservation_status UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
  status_code            VARCHAR(5)  NOT NULL,
  status_name            VARCHAR(20) NOT NULL,
  CONSTRAINT uq_conservation_status_code UNIQUE (status_code),
  CONSTRAINT uq_conservation_status_name UNIQUE (status_name)
);

CREATE TABLE IF NOT EXISTS sex (
  id_sex   UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
  sex_type VARCHAR(15) NOT NULL
);

-- -------------------------------------------------------------
-- Location hierarchy: continent -> country -> city -> zoo
-- -------------------------------------------------------------

CREATE TABLE IF NOT EXISTS country (
  id_country   UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
  country_name VARCHAR(20),
  fk_continent UUID        NOT NULL,
  CONSTRAINT fk_country_continent FOREIGN KEY (fk_continent) REFERENCES continent (id_continent)
);
CREATE INDEX IF NOT EXISTS idx_country_fk_continent ON country (fk_continent);

CREATE TABLE IF NOT EXISTS city (
  id_city    UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
  city_name  VARCHAR(30) NOT NULL,
  fk_country UUID        NOT NULL,
  CONSTRAINT fk_city_country FOREIGN KEY (fk_country) REFERENCES country (id_country)
);
CREATE INDEX IF NOT EXISTS idx_city_fk_country ON city (fk_country);

CREATE TABLE IF NOT EXISTS zoo (
  id_zoo   UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
  zoo_name VARCHAR(20) NOT NULL,
  budget   INTEGER     NOT NULL,
  size     INTEGER     NOT NULL,
  fk_city  UUID        NOT NULL,
  CONSTRAINT fk_zoo_city FOREIGN KEY (fk_city) REFERENCES city (id_city)
);
CREATE INDEX IF NOT EXISTS idx_zoo_fk_city ON zoo (fk_city);

-- -------------------------------------------------------------
-- Taxonomy: family + conservation_status -> species
-- -------------------------------------------------------------

CREATE TABLE IF NOT EXISTS species (
  id_species             UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
  common_name            VARCHAR(30),
  scientific_name        VARCHAR(30),
  fk_family              UUID        NOT NULL,
  fk_conservation_status UUID        NOT NULL,
  CONSTRAINT fk_species_family              FOREIGN KEY (fk_family)              REFERENCES family (id_family),
  CONSTRAINT fk_species_conservation_status FOREIGN KEY (fk_conservation_status) REFERENCES conservation_status (id_conservation_status)
);
CREATE INDEX IF NOT EXISTS idx_species_fk_family              ON species (fk_family);
CREATE INDEX IF NOT EXISTS idx_species_fk_conservation_status ON species (fk_conservation_status);

-- -------------------------------------------------------------
-- animal (depends on sex, species, zoo, country)
-- -------------------------------------------------------------

CREATE TABLE IF NOT EXISTS animal (
  id_animal   UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
  animal_name VARCHAR(20),
  fk_sex      UUID        NOT NULL,
  fk_species  UUID        NOT NULL,
  fk_zoo      UUID,
  fk_origin   UUID        NOT NULL,
  CONSTRAINT fk_animal_sex     FOREIGN KEY (fk_sex)     REFERENCES sex (id_sex),
  CONSTRAINT fk_animal_species FOREIGN KEY (fk_species) REFERENCES species (id_species),
  CONSTRAINT fk_animal_zoo     FOREIGN KEY (fk_zoo)     REFERENCES zoo (id_zoo),
  CONSTRAINT fk_animal_origin  FOREIGN KEY (fk_origin)  REFERENCES country (id_country)
);
CREATE INDEX IF NOT EXISTS idx_animal_fk_sex     ON animal (fk_sex);
CREATE INDEX IF NOT EXISTS idx_animal_fk_species ON animal (fk_species);
CREATE INDEX IF NOT EXISTS idx_animal_fk_zoo     ON animal (fk_zoo);
CREATE INDEX IF NOT EXISTS idx_animal_fk_origin  ON animal (fk_origin);