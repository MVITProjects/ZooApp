# Data Model: Continent CRUD

## Domain: `Continent`
| Field | Type | Rules |
|---|---|---|
| id | UUID | assigned on creation, immutable |
| name | String | trimmed; non-blank; ≤20 chars |
| createdAt / updatedAt | Instant | read-only in domain; set by persistence lifecycle |
| deletedAt | Instant (nullable) | non-null = removed |

Behaviors: `create(name)`, `rename(name)`, `markDeleted()`, `isDeleted()`. Violations throw `InvalidContinentException`.

State: Active → Removed (one-way; restore out of scope).

## Persistence: table `continents` (single entity `ContinentEntity`)
| Column | Type | Notes |
|---|---|---|
| id | uuid PK | generated |
| continent_name | varchar(20) not null | |
| created_at | timestamptz not null | `@PrePersist`, `updatable=false` |
| updated_at | timestamptz not null | `@PrePersist` / `@PreUpdate` |
| deleted_at | timestamptz null | soft delete marker |

Uniqueness: active names unique case-insensitively (partial unique index on Postgres; service check on all DBs).

Relationship: `countries.continent_id → continents.id` (owned by the future Country feature).

## DBML changes
Rename `id_continent`→`id`, `fk_continent`→`continent_id` (and all other tables per Principle XI); add the partial unique index note on continents.
