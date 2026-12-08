# Data Model: Continents CRUD

Source of truth: `db-diagrams/zoo_database.dbml`, table `continents`.

## Continent (domain)
| Field | Type | Rules |
|-------|------|-------|
| id | UUID | generated on creation |
| name | String | trimmed; non-blank; ≤ 20 chars; unique ignoring case |

Invariants live in `Continent` (factory/rename); violations raise `InvalidContinentException`.

## ContinentEntity (persistence, table `continents`)
| Column | Type | Notes |
|--------|------|-------|
| id_continent | uuid PK | |
| continent_name | varchar(20) not null | unique |
| createdAt | timestamptz not null | set in `@PrePersist`, not updatable |
| updatedAt | timestamptz not null | set in `@PrePersist`/`@PreUpdate` |
| deletedAt | timestamptz null | unused in v1 |

## Relationships
`countries.fk_continent → continents.id_continent` (owned by a future countries feature). Deleting a referenced continent is rejected by the FK and surfaced as a conflict.

## State transitions
None (create → update* → delete).
