# Implementation Plan: Continents CRUD

**Branch**: `feature/continents-crud` | **Date**: 2026-12-08 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `/specs/001-continents-crud/spec.md`

## Summary

Deliver list/get/create/update/delete for continents as a versioned REST API (`/api/v1/continents`),
built as the first feature module `com.zooapp.continent` following the constitution's hexagonal,
package-by-feature layout with light CQRS. Name uniqueness (case-insensitive) is enforced by the domain
plus a DB constraint; deletion of a continent still referenced by `countries` is blocked via the database
foreign key (Principle VII). See [research.md](research.md).

## Technical Context

**Language/Version**: Java 21
**Primary Dependencies**: Spring Boot 4.2.0 (webmvc, data-jpa, validation, security), Hibernate 7, Lombok
**Storage**: H2 in-memory (dev/tests), PostgreSQL driver present; schema per `db-diagrams/zoo_database.dbml` (`continents` table)
**Testing**: JUnit 5; `@WebMvcTest` (REST), `@DataJpaTest` (persistence), plain JUnit (domain/application); `./mvnw test`
**Target Platform**: Linux server (REST web service)
**Project Type**: web-service
**Performance Goals**: list of up to 100 continents renders in <1 s (SC-004)
**Constraints**: name ≤ 20 chars (schema `varchar(20)`), not blank, unique ignoring case; API-key auth already applies to all endpoints
**Scale/Scope**: tens of rows; no pagination/search

## Constitution Check

*GATE: passes before research; re-checked after design — still passes.*

| Principle | Status | How satisfied |
|-----------|--------|---------------|
| I Inward dependency | Pass | domain pure Java; application depends on domain only |
| II Three-model separation | Pass | `Continent` (domain), `ContinentEntity` (JPA), Request/Response DTOs, explicit mappers |
| III Ports & use cases | Pass | 5 inbound use cases, one `ContinentService`, `ContinentRepositoryPort` outbound |
| IV Rich domain | Pass | name validation/normalization in `Continent`; `Invalid/Duplicate/NotFound/InUse` domain exceptions |
| V Package-by-feature | Pass | layout below; no `*Config` class |
| VI Light CQRS | Pass | Create/Update/Delete commands; Get/List queries as records |
| VII Single entity per table | Pass | only `ContinentEntity`; FK violation → `ContinentInUseException`; unique violation → `DuplicateContinentNameException` |
| VIII Boundary validation | Pass | `@NotBlank @Size(max=20)` on request DTO, `@Valid` on bodies, 400 `ProblemDetail` with field errors |
| IX URL versioning | Pass | `/api/v1/continents` |
| X Audit timestamps | Pass | `@PrePersist`/`@PreUpdate` on entity, `createdAt updatable=false` |

No violations; Complexity Tracking not needed.

## Project Structure

### Documentation (this feature)

```text
specs/001-continents-crud/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/continents-api.md
└── tasks.md             # created by /speckit-tasks
```

### Source Code (repository root)

```text
src/main/java/com/zooapp/continent/
├── domain/
│   ├── model/Continent.java
│   └── exception/{InvalidContinentException,DuplicateContinentNameException,
│                  ContinentNotFoundException,ContinentInUseException}.java
├── application/
│   ├── command/{CreateContinentCommand,UpdateContinentCommand,DeleteContinentCommand}.java
│   ├── query/{GetContinentQuery,ListContinentsQuery}.java
│   ├── port/in/{Create,Get,List,Update,Delete}ContinentUseCase.java
│   ├── port/out/ContinentRepositoryPort.java
│   └── service/ContinentService.java
└── infrastructure/adapter/
    ├── in/rest/{dto,mapper,controller}/   # ContinentController, ContinentRestMapper, request/response DTOs
    └── out/persistence/{entity,mapper,adapter}/  # ContinentEntity, JpaRepository, mapper, adapter

src/main/java/com/zooapp/shared/infrastructure/rest/GlobalExceptionHandler.java  # ProblemDetail mapping (400/404/409)

src/test/java/com/zooapp/continent/...   # mirrors main layout
```

**Structure Decision**: First feature module under the constitution's mandated layout; one shared REST
exception handler under `shared/infrastructure` (cross-cutting, not feature wiring).

## Complexity Tracking

No violations.
