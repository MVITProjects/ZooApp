# Implementation Plan: Continent CRUD

**Branch**: `001-continent-crud` | **Date**: 2026-12-09 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `/specs/001-continent-crud/spec.md`

## Summary

Deliver create / get / list / update / soft-delete for continents as a REST API under `/api/v1/continents`, built as the first `com.zooapp.continent` feature package following the hexagonal layout in the constitution (domain → application → infrastructure). Names are trimmed, ≤20 chars, unique among active continents (case-insensitive). Removal is a soft delete (`deleted_at`). Blocking removal when active countries exist (FR-009) cannot be enforced yet because no country feature exists; see research.md R4.

## Technical Context

**Language/Version**: Java 25 (per `pom.xml`; constitution text says 21, which is satisfied as a minimum)

**Primary Dependencies**: Spring Boot 4.2.0 (`spring-boot-starter-webmvc`, `-data-jpa`, `-validation`, `-security`), Hibernate 7, Lombok

**Storage**: H2 in-memory (dev/tests, `ddl-auto: update`); PostgreSQL driver present for production. Schema source of truth: `db-diagrams/zoo_database.dbml`

**Testing**: JUnit 5; plain JUnit (domain/application), `@WebMvcTest` (REST), `@DataJpaTest` (persistence); `./mvnw test`

**Target Platform**: Linux server, REST/JSON service

**Project Type**: web-service (single Maven module)

**Performance Goals**: list of up to 1,000 continents returned in <1 s (SC-005)

**Constraints**: constitution principles I–XI; API-key security filter already protects `/api/**`

**Scale/Scope**: dozens of continents; 5 endpoints; no pagination

## Constitution Check

*GATE: passed before Phase 0; re-checked after Phase 1.*

| Principle | Status | How the plan complies |
|---|---|---|
| I Inward dependency | PASS | Packages split domain/application/infrastructure; domain is pure Java |
| II Three-model separation | PASS | `Continent` (domain), `ContinentRequest/Response` DTOs, `ContinentEntity` (JPA), explicit mappers |
| III Ports & single service | PASS | 5 use-case interfaces, one `ContinentService`, `ContinentRepositoryPort` |
| IV Rich domain | PASS | Name trimming/length/blank rules enforced in `Continent` |
| V Package-by-feature | PASS | `com.zooapp.continent.*`, no `*Config` class |
| VI Light CQRS | PASS | Commands: Create/Update/Delete; Queries: Get/List (records) |
| VII Single entity per table | PASS (with caveat) | Only `ContinentEntity`; no `CountryRefEntity`. Caveat: FK cannot guard soft delete, see R4 |
| VIII Boundary validation | PASS | `@NotBlank @Size(max=20)` on request DTO, `@Valid` on body, 400 `ProblemDetail` |
| IX URL versioning | PASS | `/api/v1/continents` |
| X Audit timestamps | PASS | `@PrePersist`/`@PreUpdate`, `createdAt` `updatable=false` |
| XI Key naming | **ACTION REQUIRED** | Current DBML uses `id_continent` / `fk_continent`; must be renamed to `id` / `continent_id` (all tables) as part of this feature, see R5 |

No unjustified violations; Complexity Tracking is empty.

## Project Structure

### Documentation (this feature)

```text
specs/001-continent-crud/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── continents-api.md
└── tasks.md             # created by /speckit-tasks
```

### Source Code (repository root)

```text
src/main/java/com/zooapp/
├── continent/
│   ├── domain/
│   │   ├── model/Continent.java
│   │   └── exception/{ContinentNotFoundException,DuplicateContinentNameException,
│   │                  ContinentInUseException,InvalidContinentException}.java
│   ├── application/
│   │   ├── command/{CreateContinentCommand,UpdateContinentCommand,DeleteContinentCommand}.java
│   │   ├── query/{GetContinentQuery,ListContinentsQuery}.java
│   │   ├── port/in/{CreateContinentUseCase,GetContinentUseCase,ListContinentsUseCase,
│   │   │            UpdateContinentUseCase,DeleteContinentUseCase}.java
│   │   ├── port/out/ContinentRepositoryPort.java
│   │   └── service/ContinentService.java
│   └── infrastructure/adapter/
│       ├── in/rest/{dto/{ContinentRequest,ContinentResponse},
│       │            mapper/ContinentRestMapper,
│       │            controller/{ContinentController,ContinentExceptionHandler}}.java
│       └── out/persistence/{entity/ContinentEntity,
│                            mapper/ContinentPersistenceMapper,
│                            adapter/{ContinentJpaRepository,ContinentPersistenceAdapter}}.java
└── shared/infrastructure/adapter/in/rest/GlobalExceptionHandler.java   # validation → 400 ProblemDetail

src/test/java/com/zooapp/continent/   # mirrors main layout
db-diagrams/zoo_database.dbml         # key renames + continent uniqueness note
```

**Structure Decision**: Single Maven module, package-by-feature per Principle V. Built inside-out: domain → commands/queries/ports → service → persistence adapter → REST adapter.

## Complexity Tracking

No violations to justify.
