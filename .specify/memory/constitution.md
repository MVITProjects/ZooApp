<!--
Sync Impact Report (temporary; remove before commit)
- Version change: (blank template) → 1.0.0
- Modified principles: none renamed (all principles newly defined from template placeholders)
- Added sections: Core Principles I–V, Architecture Blueprint & Constraints,
  Development Workflow & Quality Gates, Governance
- Removed sections: none
- Deferred TODOs: none
-->
# NewZooApp Constitution

## Core Principles

### I. Inward Dependency Rule (NON-NEGOTIABLE)
Dependencies MUST point inward only: `infrastructure → application → domain`.
- `infrastructure` MAY depend on `application` and `domain`.
- `application` MAY depend on `domain` ONLY.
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
- Application services MUST implement inbound ports and depend only on domain objects and
  outbound ports.

Rationale: contracts make the application's needs and capabilities explicit and replaceable.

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
application/{port/in,port/out,service}
infrastructure/{adapter/in/rest/{dto,mapper,controller},
                adapter/out/persistence/{entity,mapper,adapter}, config}
```

Features MUST be built in this order: (1) `domain/model` and `domain/exception`;
(2) `application/port/in` and `port/out`; (3) `application/service`;
(4) `infrastructure/adapter/out` then `adapter/in`; (5) wiring in `infrastructure/config`
via constructor injection; (6) boundary verification of every import in `domain` and
`application`.

Rationale: building inward-first keeps the core free of outer-layer assumptions.

## Architecture Blueprint & Constraints

- Stack: Spring Boot 4.2.0, Java 21, Hibernate 7. Boot 4 modular coordinates MUST be used
  (e.g. `spring-boot-starter-webmvc`), not Boot 3 ones.
- Prefer `record`s for DTOs, commands and queries.
- The database schema in `DiagramSQL/` (`zoo_database.sql`, `zoo_database.dbml`,
  `diagram.md`) is authoritative; all three files MUST be kept in sync on any change.
- Bean wiring MUST occur in `infrastructure/config` with constructor injection.
- Detailed rules live in `AGENTS.md` and `.agents/rules/hexagonal-architecture.md`;
  `CLAUDE.md` summarizes them.

## Development Workflow & Quality Gates

- `./mvnw test` MUST pass after every change.
- Tests MUST mirror the main package layout: plain JUnit for domain/application,
  `@WebMvcTest` for REST adapters, `@DataJpaTest` for persistence adapters.
- Tests MUST be self-contained (H2/profiles) unless stated otherwise.
- Every change MUST include a review that `domain` and `application` contain no
  Spring/JPA/Jackson imports.

## Governance

This constitution supersedes other practices. Amendments require a documented change to this
file, review approval, and a migration plan for any code that no longer complies. Versioning
follows semantic versioning: MAJOR for incompatible principle removals or redefinitions,
MINOR for new principles or materially expanded guidance, PATCH for clarifications. All
PRs and reviews MUST verify compliance, and any deviation MUST be justified in writing in
the PR. Runtime guidance: `AGENTS.md` and `CLAUDE.md`.

**Version**: 1.0.0 | **Ratified**: 2026-12-05 | **Last Amended**: 2026-12-05
