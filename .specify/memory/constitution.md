<!--
Sync Impact Report
Version change: 1.2.0 -> 1.3.0
Added: XIII (Adapter Call Logging & Correlation ID).
Earlier (1.2.0): Modified principles: IV (value objects live in domain/valueobject), V (layout adds domain/valueobject);
  Added: XII (Value Objects for Domain Concepts).
  Earlier: XI (Primary & Foreign Key Naming). Previously: I-X (Inward Dependency, Three-Model Separation,
  Explicit Ports, Rich Domain, Package-by-Feature, Light CQRS, Single Entity per Table, Boundary
  Validation, REST Versioning, Audit Timestamps)
Added sections: Architecture Blueprint & Constraints; Development Workflow & Quality Gates; Governance
Removed sections: none
Follow-up TODOs: create AGENTS.md and CLAUDE.md (derived summaries); schema.sql/diagram.md do not
  exist yet (only db-diagrams/zoo_database.dbml); existing code (com.zooapp.controller, security)
  predates this constitution and needs a migration plan.
-->
# ZooApp Constitution

## Core Principles

### I. Inward Dependency Rule (NON-NEGOTIABLE)
Dependencies MUST point inward only: `infrastructure → application → domain`.
- `infrastructure` MAY depend on `application` and `domain`.
- `application` MAY depend on `domain` ONLY, plus the Spring `@Service` and `@Transactional`
  annotations and Lombok's `@RequiredArgsConstructor` (compile-time only), and only inside
  `application/service`.
- `domain` MUST NOT depend on `application`, `infrastructure`, or any external
  framework/library (no Spring, JPA, Jackson, Lombok, or HTTP types).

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
  needed) and `@RequiredArgsConstructor` with `private final` dependency fields (constructor
  injection; no hand-written constructor), and depend only on domain objects, commands,
  queries and inbound/outbound ports. It MUST NOT import JPA or Jackson types or any other
  Spring API.
- Every Spring-managed bean with dependencies (`@Service` in `application/service`;
  `@RestController`, `@Repository`, `@Component` in `infrastructure`) MUST use Lombok's
  `@RequiredArgsConstructor` with `private final` fields instead of a hand-written constructor.
  `@Autowired` field injection MUST NOT be used.
- `domain/` (models, exceptions, domain services), `application/command`, `application/query`
  and `application/port` MUST be 100% framework-free and Lombok-free (pure Java / records; no
  Spring, JPA, Jackson or Lombok annotations or imports). Only `application/service` MAY use
  `@Service` / `@Transactional` / `@RequiredArgsConstructor`.

Rationale: granular ports keep contracts and callers narrow, while a single service per
feature avoids a proliferation of near-identical classes sharing the same outbound ports.

### IV. Rich Domain Model
Business invariants, state transitions and validation rules MUST live in `domain/model`
entities and `domain/valueobject` value objects (Principle XII), not in controllers, mappers or repositories. Business rule
violations MUST be expressed as exceptions in `domain/exception`. Domain services are allowed
only when logic spans multiple entities.

Rationale: avoids anemic models and scattered rules.

### V. Package-by-Feature & Inside-Out Delivery
Every feature MUST live under `com.zooapp.<feature>/` using this layout:

```text
domain/{model,valueobject,exception,service}
application/{command,query,port/in,port/out,service}
infrastructure/{adapter/in/rest/{dto,mapper,controller},
                adapter/out/persistence/{entity,mapper,adapter}}
```

Features MUST be built in this order: (1) `domain/model` and `domain/exception`;
(2) `application/command`, `application/query`, `application/port/in` and `port/out`;
(3) the feature's single `application/service` class;
(4) `infrastructure/adapter/out` then `adapter/in`, with adapters and mappers annotated
`@Repository` / `@Component` (controllers `@RestController`) and `@RequiredArgsConstructor` so
Spring auto-wires them; (5) boundary verification of every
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
  exception. Violations of other constraints (e.g. unique) MUST be translated into their own
  matching domain exception, not reported as an FK conflict.
- If the other feature already exists and a business query is genuinely needed, the feature MUST
  depend on that feature's explicit port, never on its JPA entity or repository.

Rationale: shadow mappings drift from the owning entity and blur aggregate boundaries; the
foreign key is the authoritative integrity guard.

### VIII. Boundary Input Validation (REST)
HTTP input shape MUST be validated at the REST boundary with Jakarta Bean Validation.
- Every REST Request DTO record in `infrastructure/adapter/in/rest/dto` MUST carry
  `jakarta.validation.constraints.*` annotations (e.g. `@NotBlank`, `@NotNull`, `@Size`, `@Min`,
  `@Max`, `@Pattern`) that match the nullability and length constraints of the corresponding
  columns in `db-diagrams/zoo_database.dbml`.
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

### IX. REST API URL Versioning
Every feature REST API MUST be versioned in its URL path.
- Every feature controller in `infrastructure/adapter/in/rest/controller` MUST prefix its base
  `@RequestMapping` path with `/api/v<major>/<plural-resource>` (currently
  `/api/v1/<plural-resource>`, e.g. `@RequestMapping("/api/v1/continents")`).
- Unversioned API paths such as `/api/continents` MUST NOT be used for domain/feature endpoints.
- Resource path segments MUST be lowercase, plural, kebab-case nouns (e.g. `/api/v1/continents`, `/api/v1/conservation-statuses`).
- Breaking API contract changes MUST increment the major version segment (e.g. `/api/v2/...`)
  instead of mutating an existing `/api/v1/...` contract in place.
- Smoke-test/infrastructure endpoints (e.g. a `/hello` smoke-test controller) are excluded from
  this rule.

Rationale: explicit versions let clients keep working while the contract evolves.

### X. Audit Timestamps via JPA Lifecycle Callbacks
Every JPA `@Entity` in `infrastructure/adapter/out/persistence/entity` with `createdAt` and
`updatedAt` fields MUST populate and maintain them using standard JPA lifecycle callbacks
(`jakarta.persistence.PrePersist` and `jakarta.persistence.PreUpdate`).
- A `@PrePersist` method MUST set both `createdAt` and `updatedAt` to the current UTC timestamp
  (matching the schema's `timestamptz` columns) when persisting a new entity.
- A `@PreUpdate` method MUST update `updatedAt` to the current UTC timestamp on every update.
  `createdAt` MUST be immutable after insert (`@Column(..., updatable = false)`) and MUST NOT be
  modified in `@PreUpdate`.
- Spring Data auditing (`@CreatedDate`, `@LastModifiedDate`, `AuditingEntityListener`,
  `@EnableJpaAuditing`) and Hibernate-specific timestamp annotations (`@CreationTimestamp`,
  `@UpdateTimestamp`) MUST NOT be used in place of `@PrePersist` / `@PreUpdate`.
- REST Request DTOs, commands, application services and domain models MUST NOT accept or manually
  assign `createdAt` or `updatedAt` for persistence writes; audit timestamp assignment lives
  exclusively in the JPA entity lifecycle in `infrastructure`.

Rationale: standard JPA callbacks keep audit timestamps predictable across runtime and
`@DataJpaTest` slices without extra auditing configuration, while keeping persistence metadata out
of the domain and application layers.

### XI. Primary & Foreign Key Naming
Database keys MUST follow a fixed naming convention in `db-diagrams/zoo_database.dbml` and in
every schema artifact, JPA mapping and migration derived from it.
- Every table's primary key column MUST be named exactly `id` (never `id_<table>`, `<table>_id`
  or any other variant).
- Every foreign key column MUST be named `<referenced_table_singular>_id` in snake_case, e.g.
  `continent_id` referencing `continents.id`, `country_id` referencing `countries.id`.
- JPA `@Column(name = ...)` / `@JoinColumn(name = ...)` values MUST match these names exactly.

Rationale: a uniform, predictable key convention makes schemas, queries and mappings readable
and removes per-table naming exceptions.

### XII. Value Objects for Domain Concepts
Domain concepts that carry validation or normalization rules (names, codes, emails, quantities,
etc.) MUST be modelled as value objects, not as raw `String`/primitive fields with helper methods.
- Value objects MUST live in `domain/valueobject`, be immutable Java `record`s, and be
  framework-free (no Spring, JPA, Jackson, Lombok or `jakarta.validation`).
- A value object MUST enforce all of its rules (trimming, null/blank checks, length and format
  limits) in its compact constructor and throw the feature's domain exception on violation. It
  MUST expose a static `of(...)` factory and compare by value.
- Entities in `domain/model` MUST hold such fields as the value object type and MUST accept the
  value object (never a raw `String`/primitive) in their `create`, `restore` and mutator methods
  (e.g. `Continent.create(ContinentName)`, `rename(ContinentName)`). Entities MUST NOT contain
  static `normalize`/`validate` helpers for these rules, and MUST reject `null` value objects.
- Raw values are converted to value objects at the boundary of the domain: application services
  build them from commands (`ContinentName.of(command.name())`) and persistence mappers build
  them when restoring from entities. Commands, queries, REST DTOs and JPA entities keep plain
  types. Outbound port and other domain-facing signatures SHOULD use the value object too.
- Each value object MUST have its own unit test in the mirrored `domain/valueobject` test
  package covering its rules; entity tests MUST NOT duplicate those rules.

Rationale: validation is defined once, invalid values cannot exist in the domain, and method
signatures are self-describing and type-safe.

### XIII. Adapter Call Logging & Correlation ID
Every inbound REST call and every outbound persistence call MUST be logged so a request can be
traced end to end.
- Every `@RestController` method in `infrastructure/adapter/in/rest/controller` MUST log at
  `INFO` immediately BEFORE invoking its use case (`Calling <UseCase>: <key identifiers>`) and
  immediately AFTER it returns (`<UseCase> completed: <result id or count>`).
- Every `@Repository` persistence adapter method in
  `infrastructure/adapter/out/persistence/adapter` MUST log at `INFO` immediately BEFORE each call
  to a JPA repository (`Calling <Repository>.<method>: <key arguments>`) and immediately AFTER it
  returns (`<Repository>.<method> completed: <id, count, found or exists flag>`).
- Logging MUST use Lombok `@Slf4j` with SLF4J parameterized messages (`log.info("...{}", x)`), never
  string concatenation, `System.out` or `printStackTrace`.
- Logs MUST contain identifiers and counts only. They MUST NOT contain entities, request/response
  bodies, secrets (API keys), or personal data.
- Logging MUST live only in `infrastructure`. `domain`, `application/command`, `application/query`,
  `application/port` and `application/service` MUST NOT log.
- Every HTTP request MUST carry a correlation ID: the `X-Correlation-ID` request header is reused
  when it matches `^[A-Za-z0-9_-]{1,64}$`, otherwise a UUID is generated. It MUST be placed in the
  SLF4J MDC under `correlationId` (printed via `logging.pattern.correlation`), returned in the
  `X-Correlation-ID` response header, cleared in a `finally` block, and included as a
  `correlationId` property in every error `ProblemDetail` body. Error handlers MUST return
  `ProblemDetail` so the ID is added automatically.
- New features MUST follow these rules from their first controller and persistence adapter.

Rationale: uniform before/after logs tied to a correlation ID make request flow and failures
diagnosable without a debugger, while keeping the core free of logging concerns.

## Architecture Blueprint & Constraints

- Stack: Spring Boot 4.2.0, Java 21, Hibernate 7. Boot 4 modular coordinates MUST be used
  (e.g. `spring-boot-starter-webmvc`), not Boot 3 ones.
- Prefer `record`s for DTOs, commands and queries.
- Request DTO validation constraints MUST stay consistent with `db-diagrams/zoo_database.dbml`;
  when a column's nullability or length changes, the matching DTO annotations MUST change too.
- The database schema in `db-diagrams/` (currently `zoo_database.dbml`) is authoritative. Any
  additional schema artifact (e.g. `schema.sql`, `diagram.md`) added later MUST be kept in sync
  with it on any change.
- Beans MUST be auto-wired through `@Service` (`application/service`) and `@RestController` /
  `@Repository` / `@Component` (infrastructure) using Lombok `@RequiredArgsConstructor` with
  `private final` fields; no hand-written constructors, no `@Autowired` field injection, and
  no per-feature `*Config` classes.
- Feature REST endpoints MUST use versioned `/api/v<major>/<plural-resource>` paths
  (Principle IX).
- JPA entities MUST populate `createdAt` and `updatedAt` via `@PrePersist` and `@PreUpdate`
  lifecycle callbacks (Principle X).
- Primary keys MUST be named `id` and foreign keys `<table_singular>_id` (Principle XI).
- Validated domain concepts MUST be value objects in `domain/valueobject` and entities MUST take
  them, not raw `String`/primitives, in `create`/`restore`/mutators (Principle XII).
- Controllers and persistence adapters MUST log before/after every use-case / repository call with
  `@Slf4j`, and every request MUST carry a correlation ID (Principle XIII).
- This constitution is the authoritative rule set. `AGENTS.md` and `CLAUDE.md` summarize it and
  MUST be kept consistent with it on every amendment.

## Development Workflow & Quality Gates

- `./mvnw test` MUST pass after every change.
- Tests MUST mirror the main package layout: plain JUnit for domain/application,
  `@WebMvcTest` for REST adapters, `@DataJpaTest` for persistence adapters.
- Tests MUST be self-contained (H2/profiles) unless stated otherwise.
- Every change MUST include a review that `domain`, `application/command`, `application/query`
  and `application/port` contain no Spring/JPA/Jackson/Lombok imports, and that
  `application/service` uses only `@Service` / `@Transactional` from Spring plus Lombok's
  `@RequiredArgsConstructor`, and no JPA or Jackson types.
- Every change MUST include a check that no Spring bean has a hand-written constructor for
  dependency injection or uses `@Autowired` field injection.
- Every change MUST include a check that no `jakarta.validation` import exists in `domain`,
  `application/command`, `application/query`, `application/port` or `application/service`, and
  that every Request DTO field is constrained, every `@RequestBody` is `@Valid`, and every
  controller validating path/query parameters is `@Validated`.
- Every change MUST include a check that no `*Config` wiring class and no `*RefEntity` /
  `*RefJpaRepository` exists, and that each table has at most one `@Entity`.
- Every change MUST include a check that every feature `@RestController` uses a versioned
  `/api/v<major>/...` `@RequestMapping` path and that its `@WebMvcTest` tests assert the
  versioned URL.
- Every change MUST include a check that JPA entities with `createdAt` and `updatedAt` manage them
  via `@PrePersist` and `@PreUpdate` (with `createdAt` marked `updatable = false`), without Spring
  Data or Hibernate timestamp auditing annotations, and that Request DTOs and commands do not accept
  client-supplied audit timestamps.
- Every change MUST include a check that every primary key column is named `id` and every
  foreign key column is named `<table_singular>_id` (e.g. `continent_id`) in the DBML schema and
  in JPA column/join-column mappings.

- Every change MUST include a check that validated domain fields use a `domain/valueobject`
  record (framework-free, rules enforced in its constructor), that entity `create`/`restore`/
  mutator signatures take value objects rather than raw `String`/primitives, and that no static
  `normalize`/`validate` helpers remain in entities.
- Every change MUST include a check that every controller method logs before and after its use-case
  call and every persistence adapter method logs before and after each JPA repository call (`@Slf4j`,
  parameterized messages, identifiers/counts only, no entities, bodies or secrets), that no logging
  exists in `domain` or `application`, and that error handlers return `ProblemDetail`.

## Governance

This constitution supersedes other practices. Amendments require a documented change to this
file, review approval, and a migration plan for any code that no longer complies. Versioning
follows semantic versioning: MAJOR for incompatible principle removals or redefinitions,
MINOR for new principles or materially expanded guidance, PATCH for clarifications. All
PRs and reviews MUST verify compliance, and any deviation MUST be justified in writing in
the PR. Runtime guidance: `AGENTS.md` and `CLAUDE.md` (derived from this file).

**Version**: 1.3.0 | **Ratified**: 2026-12-08 | **Last Amended**: 2026-12-11
