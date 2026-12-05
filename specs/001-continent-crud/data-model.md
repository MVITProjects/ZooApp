# Data Model: Continent CRUD

## Domain: `Continent`
| Field | Type | Rules |
|-------|------|-------|
| id | UUID | Assigned on creation; immutable |
| name | String | Trimmed; not blank; at most 20 characters |

## REST Request DTO: `ContinentRequest`
| Field | Constraint (boundary only) |
|-------|----------------------------|
| name | `@NotBlank`; trimmed length at most 20 via `@Pattern` (matches `continent.continent_name` `VARCHAR(20) NOT NULL`) |

The domain `Continent.name` rules above remain authoritative and are enforced again in plain Java.

Behavior: `Continent.create(name)`, `rename(name)`. Both apply the name rules and throw `InvalidContinentException`.

## Persistence: `continent` table
| Column | Type | Constraint |
|--------|------|------------|
| id_continent | UUID | PK, default `gen_random_uuid()` |
| continent_name | VARCHAR(20) | NOT NULL, **UNIQUE** (`uq_continent_name`, new) |

`@Column(length = 20)` matches the SQL length.

## Persistence: `country` table (not mapped here)
None. The `country` table is owned by the future country feature, so this feature has no entity, repository or reference class for it. Deleting a continent that still has countries is rejected by the `country.fk_continent` foreign key, translated to `ContinentHasCountriesException`.

## Relationships and transitions
- Continent 1 — 0..* Country (a country requires exactly one continent).
- No lifecycle states. Delete is allowed only with zero countries.

## Schema changes (keep all three files in sync)
- `DiagramSQL/zoo_database.sql`: add `CONSTRAINT uq_continent_name UNIQUE (continent_name)`.
- `DiagramSQL/zoo_database.dbml`: mark `continent_name` unique.
- `DiagramSQL/diagram.md`: show the unique key on `continent`.
