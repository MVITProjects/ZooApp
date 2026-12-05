# Research: Continent CRUD

## Case-insensitive unique names
- **Decision**: The domain trims the name; the application service checks `existsByNameIgnoreCase` (excluding the continent's own id on update). The schema adds a unique constraint on `continent_name` as an exact-match backstop; a violation caused by a race is mapped to the same duplicate error.
- **Rationale**: A functional index on `lower(name)` is not portable between H2 and PostgreSQL through JPA-generated schema, whereas the port check works on both.
- **Alternatives**: Store a lowercase shadow column (extra column, schema drift); DB-only functional index (not portable, hard to test on H2).

## Blocking delete when countries exist
- **Decision** (constitution v2.0.0, Principle VII): rely on the `country.fk_continent` foreign key. `ContinentRepositoryPort.deleteById` is implemented with `deleteAndFlush` in `ContinentPersistenceAdapter`, which catches `DataIntegrityViolationException` and throws `ContinentHasCountriesException`. The `hasCountries` port method, `CountryRefEntity` and `CountryRefJpaRepository` are removed. The service still checks existence first so a missing id gives 404.
- **Rationale**: A table has one owning entity; the foreign key is the authoritative guard and cannot race. Flushing inside the adapter makes the violation surface there rather than at commit.
- **Alternatives**: Shadow `CountryRefEntity` (now forbidden); depend on a country port (the country feature does not exist yet).
- **Testing**: H2 has no `country` table until the country feature exists. The `@DataJpaTest` creates a minimal `country` table with a foreign key through test-only SQL (`JdbcTemplate`, no entity) to prove the translation. Replace it with the real schema when the country feature lands.
- **Caveat**: a data-integrity violation on delete is mapped to the has-countries conflict, since the foreign key is the only integrity rule on `continent`.

## Error mapping
- **Decision**: A `@RestControllerAdvice` returns RFC 9457 `ProblemDetail`: 400 validation or malformed id, 404 not found, 409 duplicate name or has-countries.
- **Rationale**: Built into Spring; gives specific messages for FR-010.
- **Alternatives**: Custom error envelope (more code, no benefit).

## Delivery format
- **Decision**: REST resource `/api/continents`, JSON, `201` + `Location` on create, `204` on delete.
- **Rationale**: Matches the existing web stack and the constitution's REST adapter layout.

## Validation split
- **Decision** (constitution v2.1.0, Principle VIII): `ContinentRequest.name` is validated at the HTTP boundary with `@NotBlank` and a `@Pattern` that accepts a trimmed length of 1 to 20 characters (`^\s*\S(?:.{0,18}\S)?\s*$`), mirroring `continent_name VARCHAR(20) NOT NULL`. `@RequestBody` is `@Valid`. `Continent` keeps enforcing blank, trim and 20-character rules in plain Java, so the domain stays correct for non-REST callers. `jakarta.validation` is used only in `infrastructure/adapter/in/rest`.
- **Rationale**: Early rejection with field-level errors; the domain remains the source of business invariants (Principle IV). A plain `@Size(max = 20)` is not used because FR-006 ignores surrounding whitespace and `@Size` would reject a 20-character name padded with spaces.
- **Alternatives**: `@Size(max = 20)` (contradicts FR-006 for padded input); DTO checks only (violates Principle VIII); removing domain checks (violates Principle IV).
- **Field errors**: `MethodArgumentNotValidException` becomes `400` `ProblemDetail` with an `errors` property: a list of `{field, message}`. No `@Validated` or `ConstraintViolationException` handler yet because no constrained path or query parameter exists.
- **Dependency**: `spring-boot-starter-validation` is already declared in `pom.xml`.

## Single application service, auto-wired (constitution v2.0.0)
- **Decision**: `ContinentService` implements `CreateContinentUseCase`, `GetContinentUseCase`, `ListContinentsUseCase`, `UpdateContinentUseCase` and `DeleteContinentUseCase`; it depends only on `ContinentRepositoryPort`. `ContinentService` is annotated `@Service` (with `@Transactional` on state-changing methods) and constructor-injected; the controller receives it through each port type. No `ContinentConfig`; the persistence adapter is `@Repository` and mappers are `@Component`.
- **Rationale**: Required by Principle III as amended; avoids five near-identical classes sharing one outbound port.
- **Alternatives**: One service class per use case (the previous layout, now disallowed).
- **Impact on existing code**: `ContinentConfig`, `CountryRefEntity`, `CountryRefJpaRepository` and `hasCountries` must be removed; tracked as new tasks, not done here.
