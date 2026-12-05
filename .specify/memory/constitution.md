<!--
Sync Impact Report (temporary; remove before commit)
- Version change: 2.0.0 → 2.1.0
- Modified principles: none renamed; Architecture Blueprint & Constraints and Development
  Workflow & Quality Gates gain validation entries
- Added sections: Principle VIII. Boundary Input Validation (REST)
- Removed sections: none
- Bump rationale: MINOR. New principle; existing rules (including framework-free domain and
  application) are unchanged and reinforced.
- Follow-up TODOs: none in this file. Deferred: existing `ContinentRequest`/`ContinentController`
  have no Bean Validation annotations or `@Valid`, and `ContinentExceptionHandler` does not
  handle `MethodArgumentNotValidException`; the project may also need the Boot 4 validation
  starter. The earlier 2.0.0 deferred item (continent code still using `ContinentConfig`,
  `CountryRefEntity`) has since been implemented.
-->
# NewZooApp Constitution

## Core Principles

### I. Inward Dependency Rule (NON-NEGOTIABLE)
Dependencies MUST point inward only: `infrastructure → application → domain`.
- `infrastructure` MAY depend on `application` and `domain`.
- `application` MAY depend on `domain` ONLY, plus the Spring `@Service` and `@Transactional`
  annotations, and only inside `application/service`.
- `domain` MUST NOT depend on `application`, `infrastructure`, or any external
  framework/library (no Spring, JPA, Jackson, or HTTP types).

Rationale: business logic stays testable and portable regardless of delivery or storage choices.

### II. Three-Model Separation (Zero Leakage)
The API layer (Request/Response DTOs), domain layer (pure entities and value objects) and
persistence layer (JPA entities) MUST each have their own model.
- Controllers MUST NOT expose JPA entities or domain models.
- Explicit mappers in `infrastructure` MUST translate between layers.
- Persistence adapters MUST map entities to domain models inside the transaction
  (`spring.jpa.open-in-view=false`).

Rationale: prevents coupling of the public API and the database schema to the domain.

### III. Explicit Ports & Granular Use Cases
- Inbound ports (`application/port/in`) MUST be single-responsibility interfaces named after
  business actions (e.g. `CreateAnimalUseCase`), not monolithic CRUD services.
- Outbound ports (`application/port/out`, e.g. `AnimalRepositoryPort`) MUST use domain types
  in their signatures, never ORM entities.
- Inbound ports MUST accept `application/command` or `application/query` records as inputs,
  never REST DTOs or persistence entities (see Principle VI).
- Each feature MUST have exactly ONE application service class in `application/service`
  (e.g. `ContinentService`) that implements ALL of that feature's inbound use-case interfaces
  (e.g. `CreateContinentUseCase`, `GetContinentUseCase`, `ListContinentsUseCase`,
  `UpdateContinentUseCase`, `DeleteContinentUseCase`). A separate service class per use case
  MUST NOT be created.
- The application service MUST be annotated with `@Service` (and `@Transactional` where
  needed), use constructor injection, and depend only on domain objects, commands, queries and
  inbound/outbound ports. It MUST NOT import JPA or Jackson types or any other Spring API.
- `domain/` (models, exceptions, domain services), `application/command`, `application/query`
  and `application/port` MUST be 100% framework-free (no Spring, JPA or Jackson annotations or
  imports). Only `application/service` MAY use `@Service` / `@Transactional`.

Rationale: granular ports keep contracts and callers narrow, while a single service per
feature avoids a proliferation of near-identical classes sharing the same outbound ports.

### IV. Rich Domain Model
Business invariants, state transitions and validation rules MUST live in `domain/model`
entities and value objects, not in controllers, mappers or repositories. Business rule
violations MUST be expressed as exceptions in `domain/exception`. Domain services are allowed
only when logic spans multiple entities.

Rationale: avoids anemic models and scattered rules.

### V. Package-by-Feature & Inside-Out Delivery
Every feature MUST live under `com.zoo.zooapp.<feature>/` using this layout:

```text
domain/{model,exception,service}
application/{command,query,port/in,port/out,service}
infrastructure/{adapter/in/rest/{dto,mapper,controller},
                adapter/out/persistence/{entity,mapper,adapter}}
```

Features MUST be built in this order: (1) `domain/model` and `domain/exception`;
(2) `application/command`, `application/query`, `application/port/in` and `port/out`;
(3) the feature's single `application/service` class;
(4) `infrastructure/adapter/out` then `adapter/in`, with adapters and mappers annotated
`@Repository` / `@Component` so Spring auto-wires them; (5) boundary verification of every
import in `domain` and `application`.

Per-feature `infrastructure/config/<Feature>Config.java` classes (`@Configuration` / `@Bean`)
MUST NOT be created just to wire application services, adapters or mappers. A `config` package
MAY exist only for genuinely cross-cutting configuration unrelated to feature wiring.

Rationale: building inward-first keeps the core free of outer-layer assumptions.

### VI. Light CQRS (Commands vs Queries)
Writes and reads MUST be separated inside `application`:
- Commands (state-changing intents, e.g. `CreateContinentCommand`, `UpdateContinentCommand`,
  `DeleteContinentCommand`) MUST live in `application/command`; queries (side-effect-free read
  requests, e.g. `GetContinentQuery`, `ListContinentsQuery`) MUST live in `application/query`.
  They MUST NOT be nested in `application/port/in`.
- Commands and queries MUST be immutable Java `record`s and MUST be 100% framework-free
  (no Spring, JPA or Jackson annotations or imports).
- Queries MUST be strictly read-only and MUST NOT cause side effects; only commands mutate state.
- Inbound use-case interfaces in `application/port/in` MUST take these records as inputs.
- REST mappers in `infrastructure/adapter/in/rest/mapper` MUST translate REST DTOs to commands
  and queries, and domain models to response DTOs.
- This is "light" CQRS: one application service and one persistence model per feature; no
  separate read stores or buses are introduced.

Rationale: explicit write/read intents make contracts clear and side effects auditable, without
the cost of full CQRS infrastructure.

### VII. Single Entity per Table (No Shadow Entities)
Each database table MUST have at most ONE JPA `@Entity`, owned by the feature module that owns
that table.
- A feature MUST NOT create `*RefEntity`, `*RefJpaRepository` or any other duplicate JPA
  mapping for a table owned by another feature or aggregate (e.g. no `CountryRefEntity` or
  `CountryRefJpaRepository` inside `continent`).
- Delete and referential-integrity checks against child tables owned by another feature MUST
  rely on the database foreign key: the persistence adapter MUST catch
  `DataIntegrityViolationException` and translate it into the feature's domain conflict
  exception.
- If the other feature already exists and a business query is genuinely needed, the feature MUST
  depend on that feature's explicit port, never on its JPA entity or repository.

Rationale: shadow mappings drift from the owning entity and blur aggregate boundaries; the
foreign key is the authoritative integrity guard.

### VIII. Boundary Input Validation (REST)
HTTP input shape MUST be validated at the REST boundary with Jakarta Bean Validation.
- Every REST Request DTO record in `infrastructure/adapter/in/rest/dto` MUST carry
  `jakarta.validation.constraints.*` annotations (e.g. `@NotBlank`, `@NotNull`, `@Size`, `@Min`,
  `@Max`, `@Pattern`) that match the nullability and length constraints of the corresponding
  columns in `DiagramSQL/zoo_database.sql`.
- Every `@RequestBody` parameter in `infrastructure/adapter/in/rest/controller` MUST be annotated
  with `@Valid`. Controllers that validate path or query parameters MUST be annotated with
  `@Validated`.
- The REST exception handler MUST handle `MethodArgumentNotValidException` (and
  `ConstraintViolationException` where path/query validation is used) and return a
  `400 Bad Request` `ProblemDetail` containing field-level error details (field name and
  message per violation).
- `jakarta.validation` annotations MUST NOT appear in `domain/`, `application/command`,
  `application/query`, `application/port` or `application/service`. DTO annotations check
  request shape only; the domain model MUST still enforce business invariants in pure Java
  (Principle IV), so domain rules are never relied on to be caught by DTO validation alone.

Rationale: invalid input is rejected early with precise errors, while the core stays free of
framework annotations and remains the single source of business rules.

## Architecture Blueprint & Constraints

- Stack: Spring Boot 4.2.0, Java 21, Hibernate 7. Boot 4 modular coordinates MUST be used
  (e.g. `spring-boot-starter-webmvc`), not Boot 3 ones.
- Prefer `record`s for DTOs, commands and queries.
- Request DTO validation constraints MUST stay consistent with `DiagramSQL/zoo_database.sql`;
  when a column's nullability or length changes, the matching DTO annotations MUST change too.
- The database schema in `DiagramSQL/` (`zoo_database.sql`, `zoo_database.dbml`,
  `diagram.md`) is authoritative; all three files MUST be kept in sync on any change.
- Beans MUST be auto-wired through `@Service` (`application/service`) and `@Component` /
  `@Repository` (infrastructure) with constructor injection; no per-feature `*Config` classes.
- Detailed rules live in `AGENTS.md` and `.agents/rules/hexagonal-architecture.md`;
  `CLAUDE.md` summarizes them.

## Development Workflow & Quality Gates

- `./mvnw test` MUST pass after every change.
- Tests MUST mirror the main package layout: plain JUnit for domain/application,
  `@WebMvcTest` for REST adapters, `@DataJpaTest` for persistence adapters.
- Tests MUST be self-contained (H2/profiles) unless stated otherwise.
- Every change MUST include a review that `domain`, `application/command`, `application/query`
  and `application/port` contain no Spring/JPA/Jackson imports, and that `application/service`
  uses only `@Service` / `@Transactional` from Spring and no JPA or Jackson types.
- Every change MUST include a check that no `jakarta.validation` import exists in `domain`,
  `application/command`, `application/query`, `application/port` or `application/service`, and
  that every Request DTO field is constrained and every `@RequestBody` is `@Valid`.
- Every change MUST include a check that no `*Config` wiring class and no `*RefEntity` /
  `*RefJpaRepository` exists, and that each table has at most one `@Entity`.

## Governance

This constitution supersedes other practices. Amendments require a documented change to this
file, review approval, and a migration plan for any code that no longer complies. Versioning
follows semantic versioning: MAJOR for incompatible principle removals or redefinitions,
MINOR for new principles or materially expanded guidance, PATCH for clarifications. All
PRs and reviews MUST verify compliance, and any deviation MUST be justified in writing in
the PR. Runtime guidance: `AGENTS.md` and `CLAUDE.md`.

**Version**: 2.1.0 | **Ratified**: 2026-12-05 | **Last Amended**: 2026-12-05
