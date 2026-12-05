---

description: "Task list for Continent CRUD"
---

# Tasks: Continent CRUD

**Input**: Design documents from `/specs/001-continent-crud/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/continent-api.md

**Tests**: Included. The constitution requires tests mirroring the main layout: plain JUnit for domain/application, `@WebMvcTest` for REST, `@DataJpaTest` for persistence.

**Organization**: Grouped by user story. Build inside-out per the constitution (domain → command/query + ports → service → adapters). Regenerated for constitution v2.1.0 (REST boundary validation), v2.0.0 (annotation auto-wiring, no shadow entities) on top of v1.2.0 (Light CQRS): command/query records live in `application/command` and `application/query`, are framework-free, and are the inputs of every inbound port; ONE `ContinentService` (`@Service`) implements all inbound use cases; no `*Config` classes; blocked delete relies on the database foreign key. Tasks whose code already exists and still matches the plan are marked `[X]`; the rest are open.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete tasks)
- **[Story]**: US1, US2, US3 (maps to spec.md)

## Path Conventions

- Main: `src/main/java/com/zoo/zooapp/continent/` (written `<main>/` below)
- Tests: `src/test/java/com/zoo/zooapp/continent/` (written `<test>/` below)
- Constraints cited from [data-model.md](data-model.md) by `Entity.field`; they are not restated here.

## Phase 1: Setup

**Purpose**: Schema documents and package skeleton

- [X] T001 [P] Add unique name rule `uq_continent_name` on `continent.continent_name` (per data-model.md `continent.continent_name`) in `DiagramSQL/zoo_database.sql`
- [X] T002 [P] Mark `continent_name` unique in `DiagramSQL/zoo_database.dbml`
- [X] T003 [P] Show the unique key on `continent` in `DiagramSQL/diagram.md`
- [X] T004 Create the package directories listed in plan.md under `<main>/` and `<test>/`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Domain, outbound port, persistence and REST plumbing shared by all stories

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [X] T005 Create domain model `Continent` in `<main>/domain/model/Continent.java` with factory `create(name)` and `rename(name)`; enforce the rules for `Continent.name` and `Continent.id` from data-model.md; no framework imports
- [X] T006 [P] Create domain exceptions `InvalidContinentException`, `DuplicateContinentException`, `ContinentNotFoundException`, `ContinentHasCountriesException` in `<main>/domain/exception/`
- [X] T007 [P] Unit test `Continent` (blank, whitespace-only, trimming, over-length, rename) in `<test>/domain/model/ContinentTest.java`
- [X] T008 Update outbound port `ContinentRepositoryPort` in `<main>/application/port/out/ContinentRepositoryPort.java` to `save`, `findById`, `findAll`, `existsByNameIgnoreCase(name, excludedId)`, `deleteById`; remove `hasCountries(id)`; domain types only; document that `deleteById` throws `ContinentHasCountriesException` when countries reference the continent
- [X] T009 [P] Create `ContinentEntity` in `<main>/infrastructure/adapter/out/persistence/entity/ContinentEntity.java` mapped to table `continent`; column length and uniqueness per data-model.md `continent.continent_name`
- [X] T010 [P] Delete `CountryRefEntity` (`<main>/infrastructure/adapter/out/persistence/entity/CountryRefEntity.java`) and `CountryRefJpaRepository` (`.../adapter/CountryRefJpaRepository.java`); `ContinentEntity` stays the only `@Entity` for table `continent` (constitution VII; data-model.md "Persistence: `country` table (not mapped here)")
- [X] T011 Annotate `ContinentPersistenceMapper` (`<main>/infrastructure/adapter/out/persistence/mapper/ContinentPersistenceMapper.java`) with `@Component`; keep `ContinentJpaRepository` as the only Spring Data repository in `.../adapter/`
- [X] T012 Update `ContinentPersistenceAdapter` in `<main>/infrastructure/adapter/out/persistence/adapter/ContinentPersistenceAdapter.java`: annotate `@Repository`, drop the `CountryRefJpaRepository` dependency and `hasCountries`, implement `deleteById` with `deleteAndFlush` and translate `DataIntegrityViolationException` into `ContinentHasCountriesException` (research.md "Blocking delete when countries exist")
- [X] T013 [P] Update `@DataJpaTest` in `<test>/infrastructure/adapter/out/persistence/adapter/ContinentPersistenceAdapterTest.java`: remove `CountryRefEntity`/`CountryRefJpaRepository` usage and the `hasCountries` test; add a test that creates a minimal `country` table with an `fk_continent` foreign key through test-only SQL (`JdbcTemplate`, no entity), inserts a referencing row, and asserts `deleteById` throws `ContinentHasCountriesException` and the continent remains; keep save, find, list, case-insensitive exists, delete and `uq_continent_name` tests; `@Import` the adapter and mapper in the test since there is no config class
- [X] T014 [P] Add Bean Validation to `ContinentRequest` in `<main>/infrastructure/adapter/in/rest/dto/ContinentRequest.java` for `ContinentRequest.name`, matching `continent.continent_name` per data-model.md "REST Request DTO: `ContinentRequest`" (`@NotBlank` and the trimmed-length `@Pattern` from research.md "Validation split", not `@Size`); keep `ContinentResponse` and `ContinentRestMapper` unchanged; `jakarta.validation` only in this package
- [X] T015 Update `ContinentExceptionHandler` in `<main>/infrastructure/adapter/in/rest/controller/ContinentExceptionHandler.java`: add a `MethodArgumentNotValidException` handler returning `400` `ProblemDetail` (title "Invalid request") with an `errors` property, a list of `{field, message}` per field error per contracts/continent-api.md; keep the existing handlers (only a `uq_continent_name` violation maps to "Duplicate continent"); no `ConstraintViolationException` handler yet (no constrained path/query parameters)
- [X] T016 Delete `ContinentConfig` (`<main>/infrastructure/config/ContinentConfig.java`) and the empty `config` package; the adapter (`@Repository`), mappers (`@Component`) and `ContinentService` (`@Service`) are auto-wired by constructor injection (constitution V)

**Checkpoint**: Foundation ready; `./mvnw test` passes.

---

## Phase 3: User Story 1 - Register and view continents (Priority: P1) 🎯 MVP

**Goal**: Create a continent; get it by id; list all.

**Independent Test**: POST "Africa", GET it by id, see it in the list; duplicate name returns 409.

### Tests for User Story 1

- [X] T017 [P] [US1] Create `ContinentServiceTest` in `<test>/application/service/ContinentServiceTest.java` (using `InMemoryContinentRepository`) covering create ok, duplicate ignoring case/spaces, invalid name, get found/not found, list empty/non-empty
- [X] T018 [P] [US1] `@WebMvcTest` for `POST`, `GET /{id}`, `GET` list including 201+`Location`, 400, 404, 409 (plus unique-violation 409 cases) in `<test>/infrastructure/adapter/in/rest/controller/ContinentControllerTest.java`

### Implementation for User Story 1

- [X] T019 [P] [US1] Create framework-free records `CreateContinentCommand(String name)` in `<main>/application/command/CreateContinentCommand.java`, `GetContinentQuery(UUID id)` in `<main>/application/query/GetContinentQuery.java` and `ListContinentsQuery()` in `<main>/application/query/ListContinentsQuery.java`; no Spring, JPA or Jackson imports
- [X] T020 [US1] Change `CreateContinentUseCase`, `GetContinentUseCase`, `ListContinentsUseCase` in `<main>/application/port/in/` to take `CreateContinentCommand`, `GetContinentQuery`, `ListContinentsQuery`; remove the nested `CreateContinentCommand` record from `CreateContinentUseCase`
- [X] T021 [US1] Update `ContinentService` in `<main>/application/service/ContinentService.java` so `create`, `get`, `list` use the new records (queries stay read-only); keep it the single service
- [X] T022 [US1] Add `toCommand(ContinentRequest)` and `toGetQuery(UUID)` / `toListQuery()` to `ContinentRestMapper` in `<main>/infrastructure/adapter/in/rest/mapper/ContinentRestMapper.java`; make `ContinentController` (`<main>/infrastructure/adapter/in/rest/controller/ContinentController.java`) build commands/queries only through the mapper
- [X] T023 [US1] Adjust `<test>/application/service/ContinentServiceTest.java` and `ContinentControllerTest.java` for the new command/query signatures; add mapper unit test `<test>/infrastructure/adapter/in/rest/mapper/ContinentRestMapperTest.java`
- [X] T024 [US1] Annotate `ContinentService` in `<main>/application/service/ContinentService.java` with `@Service` and `@Transactional` on `create`, `update` and `delete` (queries `@Transactional(readOnly = true)`); no other Spring or any JPA/Jackson import; constructor injection of `ContinentRepositoryPort` only
- [X] T039 [US1] Annotate the `@RequestBody` of `POST /api/continents` with `@Valid` in `<main>/infrastructure/adapter/in/rest/controller/ContinentController.java`
- [X] T040 [P] [US1] Update `ContinentControllerTest` in `<test>/infrastructure/adapter/in/rest/controller/ContinentControllerTest.java`: POST with blank, whitespace-only, missing and over-length (21 trimmed chars) name returns `400` with an `errors` entry for field `name`; a 20-character name padded with spaces is accepted (`201`); use `MockMvc` so validation actually runs

**Checkpoint**: US1 fully functional and testable on its own (MVP).

---

## Phase 4: User Story 2 - Rename a continent (Priority: P2)

**Goal**: Change a continent's name, keeping its id.

**Independent Test**: Create, `PUT` a new name, `GET` shows it; unknown id 404; used name 409; own name with different case allowed.

### Tests for User Story 2

- [X] T025 [P] [US2] Update cases in `<test>/application/service/ContinentServiceTest.java` (rename ok, same name different case ok, duplicate of another, not found, invalid name)
- [X] T026 [P] [US2] `@WebMvcTest` cases for `PUT /api/continents/{id}` (200, 400, 404, 409) in `ContinentControllerTest.java`

### Implementation for User Story 2

- [X] T027 [P] [US2] Create framework-free record `UpdateContinentCommand(UUID id, String name)` in `<main>/application/command/UpdateContinentCommand.java`
- [X] T028 [US2] Change `UpdateContinentUseCase` in `<main>/application/port/in/` to take the new `UpdateContinentCommand` and remove its nested record; update `ContinentService.update` accordingly
- [X] T029 [US2] Add `toCommand(UUID, ContinentRequest)` to `ContinentRestMapper` and use it in `PUT /api/continents/{id}` in `ContinentController.java`; adjust tests from T025/T026 to compile
- [X] T041 [US2] Annotate the `@RequestBody` of `PUT /api/continents/{id}` with `@Valid` in `ContinentController.java`
- [X] T042 [P] [US2] Add `PUT` validation cases (blank and over-length name give `400` with `errors` for field `name`) to `ContinentControllerTest.java`

**Checkpoint**: US1 and US2 work independently.

---

## Phase 5: User Story 3 - Delete a continent (Priority: P3)

**Goal**: Delete a continent with no countries; block otherwise.

**Independent Test**: Delete an empty continent (204, then 404); delete one with a country (409, both remain).

### Tests for User Story 3

- [X] T030 [P] [US3] Update delete cases in `<test>/application/service/ContinentServiceTest.java` (delete ok, not found, has countries) and the fake `<test>/application/service/InMemoryContinentRepository.java`: remove `hasCountries`, make its `deleteById` throw `ContinentHasCountriesException` for ids in `withCountries`
- [X] T031 [P] [US3] `@WebMvcTest` cases for `DELETE /api/continents/{id}` (204, 400, 404, 409) in `ContinentControllerTest.java`

### Implementation for User Story 3

- [X] T032 [P] [US3] Create framework-free record `DeleteContinentCommand(UUID id)` in `<main>/application/command/DeleteContinentCommand.java`
- [X] T033 [US3] Update `ContinentService.delete` in `<main>/application/service/ContinentService.java`: existence check (404), then `repository.deleteById`; remove the `hasCountries` call (the adapter raises `ContinentHasCountriesException`)
- [X] T034 [US3] Add `toCommand` for delete to `ContinentRestMapper` and use it in `DELETE /api/continents/{id}` in `ContinentController.java`; adjust tests from T030/T031

**Checkpoint**: All stories work independently.

---

## Phase 6: Polish & Cross-Cutting

- [X] T035 Verify boundaries: grep `<main>/domain`, `<main>/application/command`, `<main>/application/query`, `<main>/application/port` for `org.springframework`, `jakarta.persistence`, `com.fasterxml` (expect none); in `<main>/application/service` only `org.springframework.stereotype.Service` and `org.springframework.transaction.annotation.Transactional` are allowed and exactly one class exists; grep `domain`, `application/command`, `application/query`, `application/port`, `application/service` for `jakarta.validation` (expect none; it appears only in `<main>/infrastructure/adapter/in/rest`); confirm every Request DTO field is constrained, every `@RequestBody` is `@Valid`, no `*Config`, `*RefEntity` or `*RefJpaRepository` class exists, and `continent` has exactly one `@Entity`
- [X] T036 Run `./mvnw test` and fix any failures
- [X] T037 Run the manual steps in quickstart.md against `./mvnw spring-boot:run` (including a blank name returning `400` with an `errors` array)
- [X] T038 [P] Confirm the three `DiagramSQL/` files agree on the continent unique rule

---

## Dependencies & Execution Order

- Phase 1 → Phase 2 → stories → Polish. Phase 1 `[P]` tasks are independent.
- Within a story: command/query records → port signatures → service → REST mapper/controller → tests. The records (T019, T027, T032) are independent files and can run in parallel.
- Validation chain: T014 (DTO) and T015 (handler) first, then T039/T041 (`@Valid`), then tests T040/T042 (same file, sequential). Phase 2 order: T008 → T010 → T011 → T012 → T013, and T016 after T012 (nothing may reference the removed classes). T033 needs T012 and T008 first.
- US1, US2, US3 depend only on Phase 2, but T021, T028 and T033 all edit `ContinentService.java`, T022, T029 and T034 edit `ContinentRestMapper.java`/`ContinentController.java`, and test edits share files, so those edits are sequential. Do US1 first: the code does not compile between a port change and its service/controller update, so finish each story's chain before running tests.

### Parallel Example

```text
T019, T027, T032 (record files) together, then T020 → T021 → T022 → T023, then T028 → T029, then T033 → T034.
```

## Implementation Strategy

- **MVP**: Phases 1–3 (create, get, list). Validate, then US2, then US3.
- Remaining work is the Light CQRS refactor: move the nested command records out of `port/in` into `application/command`, add the query records, and make the REST mapper build them.
- Remaining work is the v2.1.0 conformance (T014, T015, T039–T042: DTO annotations, `@Valid`, field-error handler, tests, then T035–T037). Earlier v2.0.0 work: remove `ContinentConfig`, `CountryRefEntity`, `CountryRefJpaRepository` and `hasCountries`; add `@Service`/`@Transactional`/`@Repository`/`@Component`; translate the foreign-key violation on delete.
- When the country feature is built, replace the test-only `country` table in T013 with its real schema.
