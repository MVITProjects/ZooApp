---

description: "Task list for Correlation ID"
---

# Tasks: Correlation ID

**Input**: Design documents from `/specs/002-correlation-id/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/correlation-id.md

**Tests**: Included, as the constitution requires tests mirroring the main package layout and a passing `./mvnw test`.

**Organization**: Grouped by user story. All paths are relative to the repository root; main code under `src/main/java/com/zooapp/shared/infrastructure/`, tests under `src/test/java/com/zooapp/shared/infrastructure/`.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: US1, US2, US3

## Phase 1: Setup

- [X] T001 Add `logging.pattern.correlation: "[%X{correlationId:-}] "` under a `logging.pattern` key in `src/main/resources/application.yml` (research R2)

---

## Phase 2: Foundational

**Purpose**: The filter skeleton every story builds on. No `jakarta.validation`, no `@Autowired`, no hand-written constructors.

- [X] T002 Create `CorrelationIdFilter` (extends `OncePerRequestFilter`, `@Component`, `@Order(Ordered.HIGHEST_PRECEDENCE)`) in `src/main/java/com/zooapp/shared/infrastructure/web/CorrelationIdFilter.java`. Expose public constants `HEADER = "X-Correlation-ID"` and `MDC_KEY = "correlationId"`. In `doFilterInternal`: resolve the ID, `MDC.put(MDC_KEY, id)`, `response.setHeader(HEADER, id)` BEFORE `chain.doFilter`, and `MDC.remove(MDC_KEY)` in a `finally` block. For this task resolve by always generating `UUID.randomUUID().toString()`.

**Checkpoint**: Every response carries a generated ID and the logging context is cleaned up.

---

## Phase 3: User Story 1 - Trace a request end to end (Priority: P1) 🎯 MVP

**Goal**: Every request gets an ID visible in logs, response header and error responses (including 401).

**Independent Test**: Request without an ID; the response header ID matches the ID in the log lines for that request; a 401 response also carries it.

### Tests for User Story 1

- [X] T003 [P] [US1] Write `CorrelationIdFilterTest` in `src/test/java/com/zooapp/shared/infrastructure/web/CorrelationIdFilterTest.java` (plain JUnit with `MockHttpServletRequest`/`Response`/`MockFilterChain`): response header present and a UUID when none supplied; two requests get different IDs; MDC holds the ID during `chain.doFilter` (capture inside a custom chain) and is empty afterwards, also when the chain throws.
- [X] T004 [P] [US1] Write `CorrelationIdProblemAdviceTest` in `src/test/java/com/zooapp/shared/infrastructure/web/CorrelationIdProblemAdviceTest.java` (`@WebMvcTest` with a small test controller throwing a validation error and the existing `GlobalExceptionHandler`): the 400 `ProblemDetail` body has `correlationId` equal to the `X-Correlation-ID` response header, and the existing `errors` property is unchanged.
- [X] T005 [P] [US1] Write `ApiKeyAuthenticationEntryPointTest` in `src/test/java/com/zooapp/shared/infrastructure/security/ApiKeyAuthenticationEntryPointTest.java`: a request without the API key to a protected path returns 401, `application/problem+json`, body with `status` 401 and `correlationId` equal to the header (use `@WebMvcTest` + `@Import(SecurityConfig.class, CorrelationIdFilter.class)` with the existing security properties).

### Implementation for User Story 1

- [X] T006 [P] [US1] Create `CorrelationIdProblemAdvice` (`@RestControllerAdvice implements ResponseBodyAdvice<ProblemDetail>`) in `src/main/java/com/zooapp/shared/infrastructure/web/CorrelationIdProblemAdvice.java`: supports `ProblemDetail` return bodies and sets property `correlationId` from `MDC.get(CorrelationIdFilter.MDC_KEY)` when present (research R5).
- [X] T007 [P] [US1] Create `ApiKeyAuthenticationEntryPoint` (`@Component`, implements `AuthenticationEntryPoint`, `@RequiredArgsConstructor` with a Jackson `ObjectMapper` field if used) in `src/main/java/com/zooapp/shared/infrastructure/security/ApiKeyAuthenticationEntryPoint.java`: write status 401, `application/problem+json`, a `ProblemDetail` JSON (status 401, title "Unauthorized") including `correlationId` from MDC (research R6).
- [X] T008 [US1] Update `src/main/java/com/zooapp/shared/infrastructure/security/SecurityConfig.java` to use `ApiKeyAuthenticationEntryPoint` (injected into the `securityFilterChain` bean method) instead of `HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)`; remove unused imports.
- [X] T009 [US1] Run `./mvnw test` and confirm T003–T005 and the existing continent tests pass.

**Checkpoint**: MVP. Every response and error body (including 401) has an ID and logs show it.

---

## Phase 4: User Story 2 - Honor a caller-supplied correlation ID (Priority: P2)

**Goal**: Valid supplied IDs are reused; invalid ones are replaced without rejecting the request.

**Independent Test**: Send `X-Correlation-ID: abc-123` and see it in the response and logs; send `bad id!` and see a new UUID with the request still processed.

### Tests for User Story 2

- [X] T010 [P] [US2] Extend `CorrelationIdFilterTest` in `src/test/java/com/zooapp/shared/infrastructure/web/CorrelationIdFilterTest.java`: valid values reused (`abc-123`, `A_b-9`, 64-char value); replaced by a new UUID when empty, blank, 65 chars, containing space, `!`, CR/LF or other non-allowed characters; with duplicate header values the first is evaluated; the chain still runs in every case.

### Implementation for User Story 2

- [X] T011 [US2] In `src/main/java/com/zooapp/shared/infrastructure/web/CorrelationIdFilter.java` replace the always-generate resolution with: read first value of `HEADER` (`request.getHeader`), accept it only if it matches the pattern `^[A-Za-z0-9_-]{1,64}$` per data-model.md `Correlation ID.Value`; otherwise generate a UUID (research R3).
- [X] T012 [US2] Run `./mvnw test` and confirm T010 passes.

**Checkpoint**: Cross-service ID propagation works; log injection is blocked.

---

## Phase 5: User Story 3 - Correlation ID in error payloads (Priority: P3)

**Goal**: Support can take the ID from any error body to the logs. Most of this is delivered by T006–T008; this phase verifies it across existing features.

**Independent Test**: Trigger validation, not-found, conflict and unauthorized errors; each body's `correlationId` equals the response header.

### Tests for User Story 3

- [X] T013 [P] [US3] Extend the existing continent REST test in `src/test/java/com/zooapp/continent/infrastructure/adapter/in/rest/` (the `@WebMvcTest` class for `ContinentController`; add `CorrelationIdFilter` and `CorrelationIdProblemAdvice` to its `@Import`): assert a 404 on get-by-unknown-id and a 409 on duplicate name include `correlationId` equal to the header, and that a supplied `X-Correlation-ID` is echoed in the body.

### Implementation for User Story 3

- [X] T014 [US3] If T013 reveals any error path without the ID (e.g. handlers returning bodies other than `ProblemDetail`), fix it in `CorrelationIdProblemAdvice` or the offending handler under `src/main/java/com/zooapp/**/rest/`; otherwise mark done with no change. (no change needed: T013 passed)

**Checkpoint**: All stories verified.

---

## Phase 6: Polish & Cross-Cutting

- [X] T015 [P] Verify no log-pattern regression: run the app (`./mvnw spring-boot:run`) and walk through the scenarios in `specs/002-correlation-id/quickstart.md`, including empty `[]` at startup and no ID leakage between sequential requests.
- [X] T016 [P] Constitution review: no Spring/Lombok/Jackson imports in `domain`, `application/*` or `application/port`; no `@Autowired`, hand-written DI constructors, or `*Config` wiring classes added; no `jakarta.validation` outside DTOs.
- [X] T017 [P] Update `CLAUDE.md` / `AGENTS.md` (if present) with a one-line note that all requests carry `X-Correlation-ID` and new error handlers must return `ProblemDetail`. (N/A: neither file exists)
- [X] T018 Final `./mvnw test` run.

---

## Dependencies & Execution Order

- Phase 1 → Phase 2 → US1 → US2 → US3 → Polish.
- US2 edits the same filter file as T002 (sequential after Phase 2); US2 and US3 only depend on US1/Foundational and can be reordered, but US3 tests rely on T006–T008.
- Within US1: T003–T005 (tests) and T006–T007 (new files) are parallel; T008 needs T007; T009 last.

### Parallel example (US1)

```text
T003, T004, T005 (tests)  |  T006, T007 (new classes)
then T008 → T009
```

## Implementation Strategy

1. MVP: Phases 1–3 deliver traceable requests and error bodies.
2. Add US2 (caller-supplied IDs) as an increment.
3. US3 verification and polish last.
