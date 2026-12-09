# Research: Continent CRUD

## R1 Name uniqueness with soft delete
- **Decision**: Check `existsActiveByNameIgnoreCase` through the outbound port in the service before create/update (excluding the entity's own id on update); translate DB unique violations into `DuplicateContinentNameException` in the adapter. Document in DBML a partial unique index on `lower(continent_name) where deleted_at is null`.
- **Rationale**: H2 (used by tests/dev) lacks partial indexes, so a plain DB unique constraint would wrongly block reuse of removed names (spec edge case).
- **Alternatives**: Plain unique column (breaks name reuse); drop soft delete (contradicts spec).

## R2 Soft delete handling
- **Decision**: Adapter sets `deleted_at` on delete; all queries filter `deleted_at IS NULL` via explicit derived queries (`findByIdAndDeletedAtIsNull`, `findAllByDeletedAtIsNullOrderByNameAsc`). Entity-level `@SQLRestriction` not used, keeping filtering visible.
- **Rationale**: Simple, portable across H2/PostgreSQL. Deleting an already-removed id yields not-found (FR-010).

## R3 Name normalization
- **Decision**: `Continent` trims the name and rejects blank / >20 chars with `InvalidContinentException` (Principle IV). The request DTO additionally validates shape (`@NotBlank`, `@Size(max=20)`) for field-level 400s.

## R4 "Delete blocked by active countries" (FR-009) — conflict
- **Finding**: Principle VII says to rely on the DB foreign key, but soft delete is an UPDATE, so the FK never fires. Also, no country feature/entity/port exists yet, and Principle VII forbids a shadow `CountryRefEntity`.
- **Decision**: Define `ContinentInUseException` and the 409 mapping now, but defer enforcement to the Country feature, which will expose a port (e.g. `ExistsActiveCountryByContinentPort`) that `ContinentService` will call. Until then deletion is not blocked; this is recorded in spec Assumptions and in tasks as a tracked follow-up.
- **Alternatives**: Native SQL against `countries` (shadow access, fails when table absent); hard delete (contradicts spec).

## R5 Key naming (Principle XI)
- **Finding**: DBML still uses `id_<table>` and `fk_<table>`.
- **Decision**: Rename in DBML for all tables (`id`, `<table_singular>_id`, refs and index names) as the first task; JPA maps `id` and `continent_name`.

## R6 Error contract
- **Decision**: RFC 9457 `ProblemDetail`: 400 validation (with field errors), 404 not found, 409 duplicate / in use. Validation handler is shared; continent exceptions handled by `ContinentExceptionHandler`.

## R7 Security in tests
- **Decision**: Existing API-key filter protects the API; `@WebMvcTest` slices import/mock it as needed and send the `X-API-KEY` header.
