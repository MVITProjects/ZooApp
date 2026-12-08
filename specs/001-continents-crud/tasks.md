# Tasks: Continents CRUD

**Input**: Design documents from `/specs/001-continents-crud/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/continents-api.md, quickstart.md
**Tests**: Included — the constitution requires tests mirroring the main package layout (plain JUnit for domain/application, `@WebMvcTest` for REST, `@DataJpaTest` for persistence) and `./mvnw test` passing.
**Organization**: Grouped by user story. Within each phase, work inside-out (domain → application → infrastructure) per the constitution.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: parallelizable (different files, no dependency on incomplete tasks)
- Base paths: `src/main/java/com/zooapp/continent` (main), `src/test/java/com/zooapp/continent` (tests). Layout per plan.md. No `*Config` wiring classes; Lombok `@RequiredArgsConstructor` on beans; no Spring/JPA/Jackson/Lombok in `domain`, `application/command|query|port`.

---

## Phase 1: Setup

- [X] T001 Set `spring.jpa.open-in-view: false` in `src/main/resources/application.yml` (Principle II)

---

## Phase 2: Foundational (blocks all user stories)

**Purpose**: Domain core, persistence, error handling and REST skeleton shared by every story.

- [X] T002 [P] Create `Continent` domain model in `domain/model/Continent.java`: UUID id + name; factory for new continents and a rename operation; trims name and enforces non-blank/max length per data-model.md `Continent.name` (throws `InvalidContinentException`)
- [X] T003 [P] Create domain exceptions in `domain/exception/`: `InvalidContinentException`, `DuplicateContinentNameException`, `ContinentNotFoundException`, `ContinentInUseException` (pure Java, unchecked)
- [X] T004 [P] Unit tests for `Continent` (valid, trimmed, blank, too long, boundary length) in `src/test/java/com/zooapp/continent/domain/model/ContinentTest.java`
- [X] T005 Create outbound port `ContinentRepositoryPort` in `application/port/out/ContinentRepositoryPort.java`: `save`, `findById`, `findAllOrderedByName`, `existsByNameIgnoreCase(name, excludeId)`, `deleteById` — domain types only
- [X] T006 Create `ContinentEntity` in `infrastructure/adapter/out/persistence/entity/ContinentEntity.java` mapped to table `continents` per data-model.md `ContinentEntity.continent_name`, `ContinentEntity.createdAt`, `ContinentEntity.updatedAt` (`@PrePersist`/`@PreUpdate`, `createdAt updatable=false`; `deletedAt` mapped but unused); `@Column(unique)` guard on name
- [X] T007 [P] Create Spring Data `ContinentJpaRepository` (name-ignore-case existence checks, name-ordered list) in `infrastructure/adapter/out/persistence/adapter/ContinentJpaRepository.java`
- [X] T008 [P] Create `ContinentPersistenceMapper` (entity ↔ domain, mapped inside the transaction) in `infrastructure/adapter/out/persistence/mapper/ContinentPersistenceMapper.java`
- [X] T009 Create `ContinentPersistenceAdapter` (`@Repository`, `@RequiredArgsConstructor`) implementing `ContinentRepositoryPort` in `infrastructure/adapter/out/persistence/adapter/ContinentPersistenceAdapter.java`; translate FK `DataIntegrityViolationException` on delete → `ContinentInUseException` and unique violations on save → `DuplicateContinentNameException` (Principle VII)
- [X] T010 [P] `@DataJpaTest` for the adapter (save/find/ordered list case-insensitive, existence check with exclusion, unique violation → duplicate, audit timestamps set) in `src/test/java/com/zooapp/continent/infrastructure/adapter/out/persistence/adapter/ContinentPersistenceAdapterTest.java`
- [X] T011 [P] Create `ContinentRequest` (`@NotBlank`, `@Size` per data-model.md `ContinentEntity.continent_name`) and `ContinentResponse` records in `infrastructure/adapter/in/rest/dto/`
- [X] T012 [P] Create `ContinentRestMapper` (request → commands/queries, domain → response) in `infrastructure/adapter/in/rest/mapper/ContinentRestMapper.java` (after T013/T017/T021/T025 command and query records exist, add their mappings incrementally in each story)
- [X] T013 [P] Create shared `GlobalExceptionHandler` (`@RestControllerAdvice`) in `src/main/java/com/zooapp/shared/infrastructure/rest/GlobalExceptionHandler.java`: `ProblemDetail` 400 (validation with `errors[{field,message}]`, `InvalidContinentException`), 404 (not found), 409 (duplicate, in use) per contracts/continents-api.md
- [X] T014 Create `ContinentService` skeleton (`@Service`, `@RequiredArgsConstructor`, `@Transactional`, single class for all use cases) in `application/service/ContinentService.java`, and `ContinentController` skeleton (`@RestController`, `@Validated`, `@RequestMapping("/api/v1/continents")`) in `infrastructure/adapter/in/rest/controller/ContinentController.java`; stories add methods to both

**Checkpoint**: foundation ready; user stories can begin (they share `ContinentService`, `ContinentController` and `ContinentRestMapper`, so edits to those files are sequential across stories).

---

## Phase 3: User Story 1 — View continents (P1) 🎯 MVP

**Goal**: List all continents (alphabetical) and view one.
**Independent Test**: Seed continents via the persistence port; `GET /api/v1/continents` returns them sorted; `GET /{id}` returns one or 404; empty list returns `[]`.

- [X] T015 [P] [US1] Create `GetContinentQuery` and `ListContinentsQuery` records in `application/query/`
- [X] T016 [P] [US1] Create `GetContinentUseCase` and `ListContinentsUseCase` in `application/port/in/`
- [X] T017 [US1] Implement get/list in `ContinentService` (404 via `ContinentNotFoundException`; alphabetical, FR-010) in `application/service/ContinentService.java`
- [X] T018 [P] [US1] Plain JUnit service tests (fake port) for get/list/not-found/empty in `src/test/java/com/zooapp/continent/application/service/ContinentServiceQueryTest.java`
- [X] T019 [US1] Add `GET /api/v1/continents` and `GET /api/v1/continents/{id}` to `ContinentController` and query mappings to `ContinentRestMapper`
- [X] T020 [P] [US1] `@WebMvcTest` for list/get/404/empty asserting versioned URLs in `src/test/java/com/zooapp/continent/infrastructure/adapter/in/rest/controller/ContinentControllerQueryTest.java`

**Checkpoint**: US1 independently functional (MVP read-only).

---

## Phase 4: User Story 2 — Create a continent (P1)

**Goal**: Add a continent with a valid, unique name.
**Independent Test**: `POST` valid name → 201 + `Location`, appears in list; duplicate (any case) → 409; blank/too long → 400.

- [X] T021 [P] [US2] Create `CreateContinentCommand` record in `application/command/` and `CreateContinentUseCase` in `application/port/in/`
- [X] T022 [US2] Implement create in `ContinentService` (pre-check duplicate ignoring case → `DuplicateContinentNameException`; build via `Continent` factory) in `application/service/ContinentService.java`
- [X] T023 [P] [US2] Plain JUnit service tests for create (success, duplicate different case, invalid) in `src/test/java/com/zooapp/continent/application/service/ContinentServiceCreateTest.java`
- [X] T024 [US2] Add `POST /api/v1/continents` (`@Valid @RequestBody`, 201 + `Location`) to `ContinentController` and command mapping to `ContinentRestMapper`
- [X] T025 [P] [US2] `@WebMvcTest` for create (201, 400 field errors for blank and over-length, 409) in `src/test/java/com/zooapp/continent/infrastructure/adapter/in/rest/controller/ContinentControllerCreateTest.java`

**Checkpoint**: US1 + US2 work independently.

---

## Phase 5: User Story 3 — Edit a continent (P2)

**Goal**: Rename an existing continent.
**Independent Test**: `PUT /{id}` valid name → 200 and visible in list/get; duplicate of another → 409; unknown id → 404; renaming to its own name succeeds.

- [X] T026 [P] [US3] Create `UpdateContinentCommand` record in `application/command/` and `UpdateContinentUseCase` in `application/port/in/`
- [X] T027 [US3] Implement update in `ContinentService` (find or 404; duplicate check excluding self; rename via domain) in `application/service/ContinentService.java`
- [X] T028 [P] [US3] Plain JUnit service tests for update (success, same name, duplicate of other, not found, invalid) in `src/test/java/com/zooapp/continent/application/service/ContinentServiceUpdateTest.java`
- [X] T029 [US3] Add `PUT /api/v1/continents/{id}` to `ContinentController` and command mapping to `ContinentRestMapper`
- [X] T030 [P] [US3] `@WebMvcTest` for update (200, 400, 404, 409) in `src/test/java/com/zooapp/continent/infrastructure/adapter/in/rest/controller/ContinentControllerUpdateTest.java`

---

## Phase 6: User Story 4 — Delete a continent (P3)

**Goal**: Remove an unused continent; block deletion of one in use.
**Independent Test**: `DELETE /{id}` → 204 then `GET` → 404; unknown id → 404; in-use → 409 (simulated FK violation until countries exists).

- [X] T031 [P] [US4] Create `DeleteContinentCommand` record in `application/command/` and `DeleteContinentUseCase` in `application/port/in/`
- [X] T032 [US4] Implement delete in `ContinentService` (find or 404; delegate to port; `ContinentInUseException` propagates) in `application/service/ContinentService.java`
- [X] T033 [P] [US4] Plain JUnit service tests for delete (success, not found, in-use propagates) in `src/test/java/com/zooapp/continent/application/service/ContinentServiceDeleteTest.java`
- [X] T034 [US4] Add `DELETE /api/v1/continents/{id}` (204) to `ContinentController` and command mapping to `ContinentRestMapper`
- [X] T035 [P] [US4] `@WebMvcTest` for delete (204, 404, 409) in `src/test/java/com/zooapp/continent/infrastructure/adapter/in/rest/controller/ContinentControllerDeleteTest.java`
- [X] T036 [P] [US4] FK-violation → `ContinentInUseException` (Mockito-simulated) in `ContinentPersistenceAdapterDeleteTest.java`; success case in `ContinentPersistenceAdapterTest.java`

---

## Phase 7: Polish & Cross-Cutting

- [X] T037 Run `./mvnw test`; fix any failures
- [X] T038 Constitution compliance review: no Spring/JPA/Jackson/Lombok imports in `domain`, `application/command|query|port`; no `jakarta.validation` outside DTOs; no hand-written bean constructors or `@Autowired`; no `*Config`/`*RefEntity`; versioned paths asserted in tests; audit callbacks without Spring/Hibernate auditing annotations
- [X] T039 Walk through `quickstart.md` against the running app (`./mvnw spring-boot:run`) including 401 without API key

---

## Dependencies & Execution Order

- Phase 1 → Phase 2 → Phases 3–6 → Phase 7.
- Foundational: T002/T003 first (T004 after T002; T005 after T002; T006 after T002; T007/T008 after T006; T009 after T005–T008; T010 after T009; T011–T013 independent; T014 after T005, T011).
- Stories 3–6 depend only on Phase 2, but all edit `ContinentService`, `ContinentController` and `ContinentRestMapper`, so run those edits sequentially in priority order (US1 → US2 → US3 → US4). US2–US4 do not depend on each other's behavior.
- Within a story: command/query + port (parallel) → service → controller; tests marked [P] can be written alongside.

## Parallel Examples

- Phase 2: T002, T003 together; then T007, T008, T011, T013 together.
- US1: T015 + T016 together; T018 + T020 after their implementation tasks.
- Across stories (different developers): command/port/test files (T021, T026, T031 and the test files) are fully parallel; merge service/controller edits in order.

## Implementation Strategy

- **MVP**: Phases 1–3 (read-only list/get). Practically useful MVP is US1 + US2 (both P1), since data needs creating.
- Then add US3, US4 incrementally, running `./mvnw test` after each story.
