# Tasks: Continent CRUD

**Input**: Design documents in `/specs/001-continent-crud/` (plan.md, spec.md, research.md, data-model.md, contracts/continents-api.md, quickstart.md)

**Prerequisites**: plan.md, spec.md. Constitution at `.specify/memory/constitution.md` (principles I–XI) applies to every task.

**Tests**: Included, because the constitution requires tests mirroring the main layout (plain JUnit for domain/application, `@WebMvcTest` for REST, `@DataJpaTest` for persistence) and `./mvnw test` passing.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: US1/US2/US3 (user story phases only)

## Path Conventions

Base main path `src/main/java/com/zooapp/continent/` (abbrev. `C/`), test path `src/test/java/com/zooapp/continent/` (abbrev. `CT/`), mirroring the layout in plan.md. Constraints on fields are defined in `data-model.md`; tasks cite them rather than restate them.

---

## Phase 1: Setup

- [X] T001 Rename keys in `db-diagrams/zoo_database.dbml` per Principle XI and research.md R5: every PK to `id`, every FK to `<table_singular>_id` (e.g. `countries.continent_id`), update all `Ref` lines and index names; keep `continent_name` column
- [X] T002 In `db-diagrams/zoo_database.dbml`, add a note/partial unique index on `lower(continent_name) where deleted_at is null` for `continents` (per data-model.md `Continent.name`, research.md R1)

---

## Phase 2: Foundational (blocks all user stories)

- [X] T003 [P] Create domain exceptions `ContinentNotFoundException`, `DuplicateContinentNameException`, `ContinentInUseException`, `InvalidContinentException` in `C/domain/exception/` (pure Java, no framework imports)
- [X] T004 Create domain model `Continent` in `C/domain/model/Continent.java` with factory `create(name)`, `rename(name)`, `markDeleted()`, `isDeleted()`; enforce rules for data-model.md `Continent.name` (trim, non-blank, max length) by throwing `InvalidContinentException`; fields `id`, `createdAt`, `updatedAt`, `deletedAt` per data-model.md `Continent.id`, `Continent.createdAt`, `Continent.updatedAt`, `Continent.deletedAt` (pure Java, no Lombok)
- [X] T005 [P] Create `C/application/port/out/ContinentRepositoryPort.java` with `save`, `findActiveById`, `findAllActiveOrderByName`, `existsActiveByNameIgnoreCase(name, excludeId)` using domain types only
- [X] T006 Create JPA entity `ContinentEntity` in `C/infrastructure/adapter/out/persistence/entity/ContinentEntity.java` for table `continents`: columns `id`, `continent_name`, `created_at` (`updatable=false`), `updated_at`, `deleted_at` per data-model.md (`Continent.id`, `Continent.name`, `Continent.createdAt`, `Continent.updatedAt`, `Continent.deletedAt`); audit via `@PrePersist`/`@PreUpdate` only (Principle X)
- [X] T007 [P] Create `ContinentJpaRepository` in `C/infrastructure/adapter/out/persistence/adapter/ContinentJpaRepository.java` with derived queries `findByIdAndDeletedAtIsNull`, `findAllByDeletedAtIsNullOrderByNameAsc`, and case-insensitive active-name existence queries (research.md R2)
- [X] T008 [P] Create `ContinentPersistenceMapper` in `C/infrastructure/adapter/out/persistence/mapper/ContinentPersistenceMapper.java` (entity ↔ domain, `@Component`)
- [X] T009 Create `ContinentPersistenceAdapter` in `C/infrastructure/adapter/out/persistence/adapter/ContinentPersistenceAdapter.java` implementing the port (`@Repository`, `@RequiredArgsConstructor`, map inside transaction; translate unique-constraint `DataIntegrityViolationException` to `DuplicateContinentNameException`, FK violations to `ContinentInUseException`, per Principle VII)
- [X] T010 [P] Create `C/infrastructure/adapter/in/rest/dto/ContinentRequest.java` (record; validation annotations matching `ContinentRequest.name` → data-model.md `Continent.name`) and `ContinentResponse.java` (record: id, name, createdAt, updatedAt)
- [X] T011 [P] Create shared `src/main/java/com/zooapp/shared/infrastructure/adapter/in/rest/GlobalExceptionHandler.java` handling `MethodArgumentNotValidException` (and `ConstraintViolationException`) → 400 `ProblemDetail` with `errors[{field,message}]`
- [X] T012 [P] Create `C/infrastructure/adapter/in/rest/controller/ContinentExceptionHandler.java` (`@RestControllerAdvice`) mapping not found → 404, duplicate → 409, in use → 409, invalid → 400, as `ProblemDetail`
- [X] T013 [P] Add `CT/domain/model/ContinentTest.java`: JUnit tests for `Continent.name` rules (trim, blank, too long) and `markDeleted`
- [X] T014 [P] Add `CT/infrastructure/adapter/out/persistence/adapter/ContinentPersistenceAdapterTest.java` (`@DataJpaTest`): save/find, audit timestamps set on persist and `updatedAt` changes on update, `createdAt` unchanged, soft-deleted rows excluded, name existence check ignores case and removed rows

**Checkpoint**: persistence and error handling ready.

---

## Phase 3: User Story 1 - Register and view continents (Priority: P1) 🎯 MVP

**Goal**: Create, get by id, and list continents.

**Independent Test**: POST "Africa" → 201; GET by id and list return it; duplicate/blank/21-char names rejected; unknown id → 404.

### Tests for US1

- [X] T015 [P] [US1] `CT/application/service/ContinentServiceTest.java` (plain JUnit with in-memory fake port): create success, duplicate name (case/whitespace) rejected, get found/not found, list sorted
- [X] T016 [P] [US1] `CT/infrastructure/adapter/in/rest/controller/ContinentControllerTest.java` (`@WebMvcTest`, asserts `/api/v1/continents` URLs, sends `X-API-KEY`): POST 201 + `Location`, POST 400 blank/oversized with field error, POST 409 duplicate, GET list 200 (incl. empty), GET by id 200/404

### Implementation for US1

- [X] T017 [P] [US1] Create commands/queries `CreateContinentCommand` (`C/application/command/`), `GetContinentQuery`, `ListContinentsQuery` (`C/application/query/`) as framework-free records
- [X] T018 [P] [US1] Create inbound ports `CreateContinentUseCase`, `GetContinentUseCase`, `ListContinentsUseCase` in `C/application/port/in/`
- [X] T019 [US1] Create `C/application/service/ContinentService.java` (`@Service`, `@RequiredArgsConstructor`, `@Transactional`) implementing the three US1 use cases (single service per feature, Principle III); uniqueness check per research.md R1
- [X] T020 [P] [US1] Create `C/infrastructure/adapter/in/rest/mapper/ContinentRestMapper.java` (`@Component`): request → command/query, domain → `ContinentResponse`
- [X] T021 [US1] Create `C/infrastructure/adapter/in/rest/controller/ContinentController.java` (`@RestController`, `@RequestMapping("/api/v1/continents")`, `@RequiredArgsConstructor`, `@Valid` on body) with POST, GET list, GET `/{id}` per contracts/continents-api.md

**Checkpoint**: US1 independently functional and testable (MVP).

---

## Phase 4: User Story 2 - Correct a continent's name (Priority: P2)

**Goal**: Rename a continent.

**Independent Test**: PUT new name → 200, `updatedAt` changes; duplicate → 409; unknown id → 404.

- [X] T022 [P] [US2] Extend `CT/application/service/ContinentServiceTest.java`: update success, duplicate with another continent rejected, renaming to own name (different case) allowed, not found
- [X] T023 [P] [US2] Extend `CT/infrastructure/adapter/in/rest/controller/ContinentControllerTest.java`: PUT 200, 400, 404, 409 at `/api/v1/continents/{id}`
- [X] T024 [P] [US2] Create `UpdateContinentCommand` in `C/application/command/` and `UpdateContinentUseCase` in `C/application/port/in/`
- [X] T025 [US2] Implement `UpdateContinentUseCase` in `C/application/service/ContinentService.java` (exclude own id in duplicate check)
- [X] T026 [US2] Add PUT `/{id}` to `C/infrastructure/adapter/in/rest/controller/ContinentController.java` and the request→command mapping in `ContinentRestMapper.java`

**Checkpoint**: US1 + US2 work independently.

---

## Phase 5: User Story 3 - Remove a continent (Priority: P3)

**Goal**: Soft-delete a continent.

**Independent Test**: DELETE → 204; then GET → 404, absent from list; name reusable; unknown/already-removed id → 404.

- [X] T027 [P] [US3] Extend `CT/application/service/ContinentServiceTest.java`: delete success, delete twice → not found, name reusable after delete
- [X] T028 [P] [US3] Extend `CT/infrastructure/adapter/in/rest/controller/ContinentControllerTest.java`: DELETE 204 and 404
- [X] T029 [P] [US3] Create `DeleteContinentCommand` in `C/application/command/` and `DeleteContinentUseCase` in `C/application/port/in/`
- [X] T030 [US3] Implement `DeleteContinentUseCase` in `C/application/service/ContinentService.java` using `Continent.markDeleted()` then save
- [X] T031 [US3] Add DELETE `/{id}` to `C/infrastructure/adapter/in/rest/controller/ContinentController.java`
- [X] T032 [US3] Confirm no enforcement of FR-009 is added in this feature; leave `ContinentInUseException` and its 409 mapping (T003, T012) ready for the Country feature (research.md R4)

**Checkpoint**: all stories complete.

---

## Phase 6: Polish & Cross-Cutting

- [X] T033 Run `./mvnw test` and fix failures
- [X] T034 Run constitution review checks: no Spring/JPA/Jackson/Lombok/`jakarta.validation` imports in `domain`, `application/command|query|port`; `application/service` only `@Service`/`@Transactional`/`@RequiredArgsConstructor`; no hand-written DI constructors, `@Autowired`, `*Config` or `*RefEntity`; controller path versioned; `@PrePersist`/`@PreUpdate` used; keys named `id`/`continent_id` in DBML and JPA
- [X] T035 Walk through `specs/001-continent-crud/quickstart.md` against the running app

---

## Dependencies & Execution Order

- Phase 1 → Phase 2 → US1 (MVP) → US2 → US3 → Polish. US2/US3 depend on US1's controller, service and mapper files (same files), so they run sequentially in practice; their tests/commands/ports are parallel.
- Within Phase 2: T004 needs T003; T006 → T007/T008 → T009; T013, T014 after their targets.
- Follow-up outside this feature: enforce FR-009 once the Country feature exposes a port (plan research R4).

## Parallel Examples

- Phase 2: T003, T005, T010, T011, T012 together.
- US1: T015, T016, T017, T018, T020 together, then T019, T021.

## Implementation Strategy

MVP = Phases 1–3 (create/get/list). Then add rename (US2) and soft delete (US3), validating each at its checkpoint.
