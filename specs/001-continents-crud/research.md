# Research: Continents CRUD

## Name length
- **Decision**: Max 20 characters.
- **Rationale**: `continents.continent_name varchar(20) not null` in `db-diagrams/zoo_database.dbml` is authoritative (constitution); spec updated from the earlier 100 default.
- **Alternatives**: Widen the column — rejected, schema change not requested.

## Delete semantics
- **Decision**: Hard delete. The `deletedAt` column exists in the schema but is unused in v1.
- **Rationale**: Spec assumes permanent deletion, and the FK `countries.fk_continent → continents` only protects against deletion if rows are really removed; soft delete would silently orphan countries.
- **Alternatives**: Soft delete via `deletedAt` — rejected for v1; revisit with an explicit spec change.

## "In use" detection
- **Decision**: Rely on the database FK; the persistence adapter catches `DataIntegrityViolationException` on delete and throws `ContinentInUseException` (Principle VII). No Country entity/repository in this feature.
- **Alternatives**: Count query via a `countries` shadow entity — forbidden by Principle VII.
- **Note**: `countries` is not yet mapped, so with `ddl-auto: update` on H2 no FK exists in tests; the in-use scenario is verified at the adapter/service level with a simulated violation and against the real FK once the countries feature exists.

## Case-insensitive uniqueness
- **Decision**: Domain/service pre-checks via `existsByNameIgnoreCase` (excluding self on update) for friendly errors, plus a unique index on `lower(continent_name)` semantics as a race guard; a unique-constraint violation maps to `DuplicateContinentNameException`.
- **Alternatives**: DB constraint only — poorer messages and mixes with FK violations.

## Concurrency (edge case)
- **Decision**: Update/delete of a missing record → `ContinentNotFoundException` (404); no optimistic locking in v1.

## Error format
- **Decision**: RFC 9457 `ProblemDetail`: 400 validation (with field errors), 404 not found, 409 duplicate or in use.

## Ordering
- **Decision**: List sorted by name, case-insensitive ascending, in the repository query.
