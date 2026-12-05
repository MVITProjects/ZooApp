# ZooApp – Database Diagram

Database ER diagram for the `zoo` database (PostgreSQL). The schema is created by [`zoo_database.sql`](zoo_database.sql). It was originally derived from the legacy Spanish-named MySQL schema (`src/SQL/MySQL*DAO.java` and `BaseDatosZoo.sql`) and translated to English (see the mapping at the end).

```mermaid
erDiagram
    continent ||--o{ country : "contains"
    country ||--o{ city : "has"
    city ||--o{ zoo : "hosts"
    zoo |o--o{ animal : "houses"
    country ||--o{ animal : "origin of"
    sex ||--o{ animal : "sex of"
    species ||--o{ animal : "species of"
    family ||--o{ species : "groups"
    conservation_status ||--o{ species : "status of"

    continent {
        uuid id_continent PK "DEFAULT gen_random_uuid()"
        varchar(20) continent_name UK "NOT NULL"
    }
    country {
        uuid id_country PK "DEFAULT gen_random_uuid()"
        varchar(20) country_name "NULL"
        uuid fk_continent FK "NOT NULL"
    }
    city {
        uuid id_city PK "DEFAULT gen_random_uuid()"
        varchar(30) city_name "NOT NULL"
        uuid fk_country FK "NOT NULL"
    }
    zoo {
        uuid id_zoo PK "DEFAULT gen_random_uuid()"
        varchar(20) zoo_name "NOT NULL"
        integer budget "NOT NULL"
        integer size "NOT NULL"
        uuid fk_city FK "NOT NULL"
    }
    animal {
        uuid id_animal PK "DEFAULT gen_random_uuid()"
        varchar(20) animal_name "NULL"
        uuid fk_sex FK "NOT NULL"
        uuid fk_species FK "NOT NULL"
        uuid fk_zoo FK "NULL"
        uuid fk_origin FK "NOT NULL, ref country"
    }
    sex {
        uuid id_sex PK "DEFAULT gen_random_uuid()"
        varchar(15) sex_type "NOT NULL"
    }
    species {
        uuid id_species PK "DEFAULT gen_random_uuid()"
        varchar(30) common_name "NULL"
        varchar(30) scientific_name "NULL"
        uuid fk_family FK "NOT NULL"
        uuid fk_conservation_status FK "NOT NULL"
    }
    family {
        uuid id_family PK "DEFAULT gen_random_uuid()"
        varchar(20) family_name "NULL"
    }
    conservation_status {
        uuid id_conservation_status PK "DEFAULT gen_random_uuid()"
        varchar(5) status_code UK "NOT NULL"
        varchar(20) status_name UK "NOT NULL"
    }
```

## Relationships

| FK constraint | From | To | Nullable |
|---|---|---|---|
| fk_animal_sex | animal.fk_sex | sex.id_sex | no |
| fk_animal_species | animal.fk_species | species.id_species | no |
| fk_animal_zoo | animal.fk_zoo | zoo.id_zoo | **yes** (zero or one) |
| fk_animal_origin | animal.fk_origin | country.id_country | no |
| fk_city_country | city.fk_country | country.id_country | no |
| fk_species_family | species.fk_family | family.id_family | no |
| fk_species_conservation_status | species.fk_conservation_status | conservation_status.id_conservation_status | no |
| fk_country_continent | country.fk_continent | continent.id_continent | no |
| fk_zoo_city | zoo.fk_city | city.id_city | no |

> [!NOTE]
> `country` is referenced twice: by `city.fk_country` for location, and by `animal.fk_origin` for the animal's country of origin.

## Spanish → English mapping

| Legacy (Spanish) | English |
|---|---|
| `continente` (`ID_CONTINENTE`, `NOMBRE_CONTINENTE`) | `continent` (`id_continent`, `continent_name`) |
| `pais` (`ID_PAIS`, `NOMBRE_PAIS`, `FK_CONTINENTE`) | `country` (`id_country`, `country_name`, `fk_continent`) |
| `ciudad` (`ID_CIUDAD`, `NOMBRE_CIUDAD`, `FK_PAIS`) | `city` (`id_city`, `city_name`, `fk_country`) |
| `zoologico` (`ID_ZOOLOGICO`, `NOMBRE_ZOOLOGICO`, `PRESUPUESTO`, `TAMANIO`, `FK_CIUDAD`) | `zoo` (`id_zoo`, `zoo_name`, `budget`, `size`, `fk_city`) |
| `animal` (`ID_ANIMAL`, `NOMBRE_ANIMAL`, `FK_SEXO`, `FK_ESPECIE`, `FK_ZOOLOGICO`, `FK_ORIGEN`) | `animal` (`id_animal`, `animal_name`, `fk_sex`, `fk_species`, `fk_zoo`, `fk_origin`) |
| `sexo` (`ID_SEXO`, `TIPO_SEXO`) | `sex` (`id_sex`, `sex_type`) |
| `especie` (`ID_ESPECIE`, `NOMBRE_VULGAR`, `NOMBRE_CIENTIFICO`, `FK_FAMILIA`, `FK_PELIGRO`) | `species` (`id_species`, `common_name`, `scientific_name`, `fk_family`, `fk_conservation_status`) |
| `familia` (`ID_FAMILIA`, `NOMBRE_FAMILIA`) | `family` (`id_family`, `family_name`) |
| `peligro` (`ID_PELIGRO`, `CODIGO_PELIGRO`, `NOMBRE_PELIGRO`) | `conservation_status` (`id_conservation_status`, `status_code`, `status_name`) |