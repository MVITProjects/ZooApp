# SPEC 01 — Continent CRUD API

> **Status:** Approved  
> **Depends on:** None
> **Date:** 2026-12-03
> **Objective:** Implement a hexagonal-architecture REST CRUD API for managing `Continent` resources under `/api/v1/continents` backed by the existing H2 JPA setup.

## Scope

**In:**

- Full CRUD HTTP endpoints under `/api/v1/continents`:
  - `POST /api/v1/continents` — create a continent (`201 Created` with `Location` header and created resource body).
  - `GET /api/v1/continents` — list all continents as a plain JSON array (`200 OK`).
  - `GET /api/v1/continents/{id}` — retrieve a single continent by UUID (`200 OK` or `404 Not Found`).
  - `PUT /api/v1/continents/{id}` — update a continent's name by UUID (`200 OK`, `400 Bad Request`, `404 Not Found`, or `409 Conflict`).
  - `DELETE /api/v1/continents/{id}` — delete a continent by UUID (`204 No Content` or `404 Not Found`).
- Hexagonal architecture package layout under `com.zoo.zooapp.continent` (`domain`, `application`, `infrastructure`) with strict inward dependencies, three-model separation (REST DTOs, Domain model, JPA entity), and Light CQRS inbound command/query records (`CreateContinentCommand`, `UpdateContinentCommand`, `GetContinentByIdQuery`, `ListContinentsQuery`).
- Domain invariants and DTO validation: `name` is trimmed, non-blank, maximum 20 characters, and unique case-insensitively (`409 Conflict` on duplicate).
- Adding `spring-boot-starter-validation` to `pom.xml` for `@Valid` DTO validation.
- Hand-written mappers for REST ↔ Command/Query/Domain and Domain ↔ JPA entity translation.
- Feature-scoped `@RestControllerAdvice` returning RFC 7807 `ProblemDetail` payloads for `400`, `404`, and `409` errors.
- Unit tests for `domain` and `application`, `@DataJpaTest` slice tests for the persistence adapter, and `@WebMvcTest` slice tests for the REST controller and exception handler.

**Out of scope (for future specs):**

- Wiring PostgreSQL or adding Flyway/Liquibase migrations (continues using the existing H2 in-memory setup).
- Modifying `DiagramSQL/zoo_database.sql`, `DiagramSQL/zoo_database.dbml`, or `DiagramSQL/diagram.md` (including adding a database-level `UNIQUE` constraint on `continent_name`).
- Pagination, sorting, or filtering on `GET /api/v1/continents`.
- Referential integrity checks against `country` on `DELETE` (the `country` module does not exist yet).
- Shared global exception handling (`com.zoo.zooapp.shared`), authentication/authorization, OpenAPI/Swagger docs, or MapStruct.
- Removing or modifying `HelloController`.

## Data model

The feature introduces the `continent` bounded context under `com.zoo.zooapp.continent` with three separate models:

```java
// 1. Domain model — com.zoo.zooapp.continent.domain.model.Continent
// Pure Java (no Spring, JPA, or Jackson imports).
// Trims name and enforces non-blank + max 20 chars in constructor/factory and rename().
public final class Continent {
    private final UUID id;
    private final String name;
}
```

```java
// 2. Application commands and queries (Light CQRS) — com.zoo.zooapp.continent.application.port.in.commands & .queries
public record CreateContinentCommand(String name) {}
public record UpdateContinentCommand(UUID id, String name) {}
public record GetContinentByIdQuery(UUID id) {}
public record ListContinentsQuery() {}
```

```java
// 3. Persistence entity — com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.entity.ContinentJpaEntity
// Maps to table "continent" with columns "id_continent" (UUID PK) and "continent_name" (VARCHAR(20) NOT NULL).
@Entity
@Table(name = "continent")
public class ContinentJpaEntity {
    @Id
    @Column(name = "id_continent", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "continent_name", nullable = false, length = 20)
    private String name;
}
```

```java
// 4. REST DTOs — com.zoo.zooapp.continent.infrastructure.adapter.in.rest.dto
public record CreateContinentRequest(
    @NotBlank @Size(max = 20) String name
) {}

public record UpdateContinentRequest(
    @NotBlank @Size(max = 20) String name
) {}

public record ContinentResponse(
    UUID id,
    String name
) {}
```

Conventions:

- `Continent.create(String name)` generates a new `UUID.randomUUID()` and validates/trims `name`.
- `Continent.reconstitute(UUID id, String name)` reconstructs an existing continent from persistence.
- `Continent.rename(String newName)` validates/trims `newName` and returns a new `Continent` instance with the same `id`.
- Updating a continent to its own existing name (case-insensitively) succeeds without triggering a `409 Conflict`.
- Domain exceptions (`domain/exception`):
  - `InvalidContinentNameException` (mapped to `400 Bad Request`).
  - `ContinentNotFoundException` (mapped to `404 Not Found`).
  - `ContinentAlreadyExistsException` (mapped to `409 Conflict`).

## Implementation plan

1. Add `org.springframework.boot:spring-boot-starter-validation` to `pom.xml` and run `./mvnw test-compile` to verify the dependency resolves cleanly.
2. Create domain exceptions (`InvalidContinentNameException`, `ContinentNotFoundException`, `ContinentAlreadyExistsException`) under `com.zoo.zooapp.continent.domain.exception`.
3. Create the pure `Continent` domain model under `com.zoo.zooapp.continent.domain.model` with `create`, `reconstitute`, and `rename` methods, plus unit tests in `ContinentTest`.
4. Create the five inbound port interfaces (`CreateContinentUseCase`, `GetContinentByIdUseCase`, `ListContinentsUseCase`, `UpdateContinentUseCase`, `DeleteContinentUseCase`), their command records (`CreateContinentCommand`, `UpdateContinentCommand` under `com.zoo.zooapp.continent.application.port.in.commands`), and the outbound port (`ContinentRepositoryPort`) under `com.zoo.zooapp.continent.application.port`.
5. Implement `ContinentService` under `com.zoo.zooapp.continent.application.service` (implementing all five inbound ports, enforcing case-insensitive uniqueness and existence checks) and add unit tests in `ContinentServiceTest` mocking `ContinentRepositoryPort`.
6. Create `ContinentJpaEntity`, `SpringDataContinentRepository` (with `existsByNameIgnoreCase` and `findByNameIgnoreCase`), and `ContinentPersistenceMapper` under `com.zoo.zooapp.continent.infrastructure.adapter.out.persistence`.
7. Implement `ContinentPersistenceAdapter` (implementing `ContinentRepositoryPort`) and add `@DataJpaTest` slice tests in `ContinentPersistenceAdapterTest`.
8. Create REST DTOs (`CreateContinentRequest`, `UpdateContinentRequest`, `ContinentResponse`) and `ContinentRestMapper` under `com.zoo.zooapp.continent.infrastructure.adapter.in.rest`.
9. Implement `ContinentController` (`/api/v1/continents`) and `ContinentExceptionHandler` (feature-scoped `@RestControllerAdvice(assignableTypes = ContinentController.class)` returning RFC 7807 `ProblemDetail` for `400`, `404`, and `409`).
10. Wire `ContinentService` and adapters via constructor injection in `com.zoo.zooapp.continent.infrastructure.config.ContinentConfig`, and add `@WebMvcTest(ContinentController.class)` slice tests in `ContinentControllerTest` covering all endpoints and error status codes.
11. Introduce Light CQRS query records (`GetContinentByIdQuery`, `ListContinentsQuery`) under `com.zoo.zooapp.continent.application.port.in.queries`, update `GetContinentByIdUseCase`, `ListContinentsUseCase`, `ContinentService`, `ContinentRestMapper`, and `ContinentController` to dispatch read operations via query objects, and update `ContinentServiceTest` and `ContinentControllerTest`.

## Acceptance criteria

- [ ] `POST /api/v1/continents` with `{"name": "South America"}` returns `201 Created`, a `Location` header pointing to `/api/v1/continents/{id}`, and a JSON body with `id` (UUID) and `name` (`"South America"`).
- [ ] `POST /api/v1/continents` trims leading/trailing whitespace before validation and persistence (e.g., `"  Europe  "` is stored and returned as `"Europe"`).
- [ ] `POST /api/v1/continents` with a blank name, missing name, or name longer than 20 characters returns `400 Bad Request` with an RFC 7807 `ProblemDetail` body.
- [ ] `POST /api/v1/continents` with a name that already exists (case-insensitive, e.g., `"europe"` when `"Europe"` exists) returns `409 Conflict` with an RFC 7807 `ProblemDetail` body.
- [ ] `GET /api/v1/continents` returns `200 OK` with a JSON array of all persisted continents (or `[]` when empty).
- [ ] `GET /api/v1/continents/{id}` returns `200 OK` with the matching continent, or `404 Not Found` (`ProblemDetail`) when the ID does not exist.
- [ ] `PUT /api/v1/continents/{id}` updates the continent's name and returns `200 OK` with the updated continent; updating a continent with its own name (same or different casing) succeeds without `409`.
- [ ] `PUT /api/v1/continents/{id}` returns `404 Not Found` if the ID does not exist, `400 Bad Request` if the new name is invalid, and `409 Conflict` if another continent already uses that name (case-insensitively).
- [ ] `DELETE /api/v1/continents/{id}` deletes the continent and returns `204 No Content`, or `404 Not Found` (`ProblemDetail`) if the ID does not exist.
- [ ] `com.zoo.zooapp.continent.domain` and `com.zoo.zooapp.continent.application` contain zero imports from `org.springframework`, `jakarta.persistence`, `jakarta.validation`, or `com.fasterxml.jackson`.
- [ ] `ContinentJpaEntity` maps to table `continent` with columns `id_continent` and `continent_name` (`length = 20`, `nullable = false`), matching `DiagramSQL/zoo_database.sql`.
- [ ] `./mvnw test` passes cleanly, including `ContinentTest`, `ContinentServiceTest`, `ContinentPersistenceAdapterTest`, `ContinentControllerTest`, and all existing tests.
- [ ] Read inbound ports follow the Light CQRS pattern using immutable query records (`GetContinentByIdUseCase.getById(GetContinentByIdQuery)` and `ListContinentsUseCase.listAll(ListContinentsQuery)`), mapped from HTTP requests via `ContinentRestMapper`.

## Decisions

- **Yes:** Base path `/api/v1/continents` with plain list on `GET` all. Matches standard versioned REST conventions and avoids pagination overhead for a small lookup table (~7 continents).
- **No:** Pagination (`Page`/`Slice`) on `GET /api/v1/continents`. Unnecessary complexity for continent data.
- **Yes:** Case-insensitive uniqueness on `continent_name` returning `409 Conflict`, enforced in the application layer without altering `DiagramSQL/`. Prevents duplicate lookup entries while keeping schema changes out of this spec.
- **No:** Modifying `DiagramSQL/` to add a `UNIQUE` constraint now. Deferred to a dedicated database/migration spec so schema artifacts stay synchronized with migrations.
- **Yes:** Add `spring-boot-starter-validation` for DTO `@Valid` annotations alongside domain validation. Gives standard Jakarta Validation feedback at the HTTP boundary while keeping domain invariants self-enforcing.
- **No:** MapStruct. Hand-written mappers are trivial for a 2-field entity and avoid extra annotation processor setup in `pom.xml`.
- **Yes:** Feature-scoped `@RestControllerAdvice` returning Spring Boot's RFC 7807 `ProblemDetail`. Avoids premature global abstraction while using Spring Boot 4's native error format.
- **No:** Global `com.zoo.zooapp.shared` exception handler in this spec. Can be extracted once a second feature needs shared error handling.
- **Yes:** `DELETE /{id}` returns `404 Not Found` when the ID does not exist (and `204 No Content` on success). Gives explicit feedback to API callers.
- **No:** Idempotent `204` on missing IDs during `DELETE`.
- **Yes:** Five granular inbound port interfaces implemented by a single `ContinentService`. Satisfies hexagonal port granularity without scattering tightly related CRUD orchestration across five tiny service classes.
- **Yes:** Light CQRS immutable query records (`GetContinentByIdQuery`, `ListContinentsQuery`) alongside command records on read/write inbound ports, handled by the single `ContinentService`. Gives uniform use-case contracts that can evolve (e.g., future filter/sort parameters) without breaking method signatures.
- **No:** Separate `ContinentCommandService` / `ContinentQueryService` or separate read/write persistence models. Unnecessary indirection for a simple lookup CRUD module.
- **Yes:** Keep H2 in-memory persistence as currently configured. Keeps this spec focused on establishing the first hexagonal feature cleanly.

## Risks

| Risk | Mitigation |
| --- | --- |
| Concurrent creates/updates with the same name could bypass the application-level uniqueness check because `continent.continent_name` lacks a DB `UNIQUE` constraint. | Accepted for this H2-only spec; add a case-insensitive unique index in PostgreSQL when migrations are introduced in a future spec. |
| Deleting a continent that is referenced by `country` rows will fail with a FK constraint violation once `country` is implemented. | Out of scope for now since `country` does not exist yet; the `country` spec must introduce a referential-integrity check or translate FK violations to `409 Conflict`. |

## What is **not** in this spec

- PostgreSQL datasource wiring and Flyway/Liquibase migrations.
- Changes to `DiagramSQL/` schema files.
- Pagination, sorting, or search/filtering on `GET /api/v1/continents`.
- `country` foreign-key referential integrity checks on continent deletion.
- Global shared exception handler package, MapStruct, security/auth, or OpenAPI documentation.

Each one of those, if it lands, goes in its own spec.
