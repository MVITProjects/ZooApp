# Implementation Plan: Continent CRUD

**Branch**: `001-continent-crud` | **Date**: 2026-12-05 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `/specs/001-continent-crud/spec.md`

## Summary

Provide create, get, list, rename and delete for continents. Delete is blocked while countries reference the continent, and names are unique ignoring case and surrounding spaces. Built as the first feature under hexagonal package-by-feature `com.zoo.zooapp.continent`, exposed as a REST resource, persisted through JPA on the existing in-memory H2 database.

## Technical Context

**Language/Version**: Java 21

**Primary Dependencies**: Spring Boot 4.2.0 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation` already in `pom.xml`), Hibernate 7, Lombok; Jakarta Bean Validation on Request DTOs

**Storage**: In-memory H2 (temporary, per project config); PostgreSQL not wired yet

**Testing**: JUnit 5; `@WebMvcTest` (REST), `@DataJpaTest` (persistence); run via `./mvnw test`

**Target Platform**: Linux server (JVM)

**Project Type**: web-service

**Performance Goals**: Each operation under 1 s for up to 1,000 continents (SC-004)

**Constraints**: Constitution rules (inward dependencies, three models); name max 20 chars; `open-in-view=false`

**Scale/Scope**: About 7 real continents; no pagination

## Constitution Check

| Gate | Status | How the plan satisfies it |
|------|--------|---------------------------|
| I. Inward dependencies | Pass | `domain`, `application/command`, `application/query` and `application/port` are plain Java. Only `ContinentService` uses `@Service`/`@Transactional`; no JPA/Jackson in `application`. |
| II. Three-model separation | Pass | `ContinentRequest`/`ContinentResponse` DTOs, `Continent` domain model, `ContinentEntity`, with explicit mappers on each boundary. |
| III. Granular ports, single service | Pass | One inbound port per action, taking command/query records; all five are implemented by one `ContinentService`; `ContinentRepositoryPort` uses domain types only. |
| IV. Rich domain | Pass | `Continent` validates and normalizes its own name (blank, length, trim). |
| V. Package-by-feature, inside-out | Pass | Layout below includes `application/command` and `application/query`; tasks are ordered domain → command/query + ports → service → adapters. No `ContinentConfig`; beans are auto-wired (`@Service`, `@Repository`, `@Component`). |
| VI. Light CQRS (v1.2.0) | Pass | Writes are `CreateContinentCommand`, `UpdateContinentCommand`, `DeleteContinentCommand`; reads are `GetContinentQuery`, `ListContinentsQuery`. All are framework-free records outside `port/in`; `ContinentRestMapper` turns DTOs into commands/queries; queries have no side effects. |
| VII. Single entity per table (v2.0.0) | Pass | `ContinentEntity` is the only entity mapped to `continent`; `CountryRefEntity` and `CountryRefJpaRepository` are removed. Blocked delete relies on the `country.fk_continent` foreign key: the adapter catches `DataIntegrityViolationException` and throws `ContinentHasCountriesException`. |

| VIII. Boundary input validation (v2.1.0) | Pass | `ContinentRequest.name` carries Bean Validation matching `continent.continent_name` (`VARCHAR(20) NOT NULL`); `@RequestBody` is `@Valid` in `ContinentController`; `ContinentExceptionHandler` maps `MethodArgumentNotValidException` to a `400` `ProblemDetail` with field errors. `jakarta.validation` appears only in `infrastructure/adapter/in/rest`; `Continent` still enforces the same rules in plain Java. No `@Validated` or `ConstraintViolationException` handler is needed yet: the only path parameter is a `UUID`, whose malformed values are already a `400` through type mismatch. |

Constitution v2.1.0 adds boundary validation on top of v2.0.0, which replaced explicit `*Config` wiring with annotation auto-wiring and banned shadow entities. Re-check after design: still passes. No violations, so Complexity Tracking is empty.

## Project Structure

### Documentation (this feature)

```text
specs/001-continent-crud/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/continent-api.md
└── tasks.md             # created later by /speckit-tasks
```

### Source Code (repository root)

```text
src/main/java/com/zoo/zooapp/continent/
├── domain/
│   ├── model/Continent.java
│   └── exception/{InvalidContinentException, DuplicateContinentException,
│                  ContinentNotFoundException, ContinentHasCountriesException}.java
├── application/
│   ├── command/{Create,Update,Delete}ContinentCommand.java   # records, framework-free
│   ├── query/{GetContinentQuery,ListContinentsQuery}.java                  # records, framework-free
│   ├── port/in/{Create,Get,List,Update,Delete}ContinentUseCase.java
│   ├── port/out/ContinentRepositoryPort.java
│   └── service/ContinentService.java   # @Service (+ @Transactional); implements all five use cases
└── infrastructure/
    ├── adapter/in/rest/
    │   ├── dto/{ContinentRequest (Bean Validation), ContinentResponse}.java
    │   ├── mapper/ContinentRestMapper.java
    │   └── controller/{ContinentController (@Valid), ContinentExceptionHandler (field errors)}.java
    ├── adapter/out/persistence/
    │   ├── entity/ContinentEntity.java
    │   ├── mapper/ContinentPersistenceMapper.java      (@Component)
    │   └── adapter/{ContinentPersistenceAdapter (@Repository), ContinentJpaRepository}.java

src/test/java/com/zoo/zooapp/continent/   # mirrors main layout
DiagramSQL/{zoo_database.sql, zoo_database.dbml, diagram.md}  # add unique name rule
```

**Structure Decision**: Single Spring Boot project, package-by-feature as mandated by the constitution; the existing `controller/HelloController` is left untouched.

## Complexity Tracking

No constitution violations.
