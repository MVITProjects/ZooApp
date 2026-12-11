# Implementation Plan: Correlation ID

**Branch**: `002-correlation-id` | **Date**: 2026-12-11 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `/specs/002-correlation-id/spec.md`

## Summary

Every HTTP request gets a correlation ID: reused from `X-Correlation-ID` when valid, otherwise a generated UUID. A servlet filter running ahead of the security chain places the ID in the logging context (MDC), echoes it in the response header, and always clears it afterwards. The log pattern prints it on every line, and error bodies (`ProblemDetail`) gain a `correlationId` property. This is purely cross-cutting infrastructure under `com.zooapp.shared`; domain and application layers are untouched.

## Technical Context

**Language/Version**: Java 25 (per `pom.xml`)

**Primary Dependencies**: Spring Boot 4.2.0 (`spring-boot-starter-webmvc`, `-security`), Lombok; no new dependencies (SLF4J MDC ships with Boot)

**Storage**: N/A (the ID is never persisted)

**Testing**: JUnit 5; `@WebMvcTest` for filter/header/error-body behavior, plain JUnit for ID validation; `./mvnw test`

**Target Platform**: Linux server, REST/JSON service

**Project Type**: web-service (single Maven module)

**Performance Goals**: negligible overhead per request (one header read, one UUID, one MDC put/remove)

**Constraints**: constitution principles I–XII; must also cover requests rejected by the API-key security chain (401)

**Scale/Scope**: all HTTP endpoints; 1 filter, 1 response advice, 1 entry point, 1 logging property

## Constitution Check

*GATE: passed before Phase 0; re-checked after Phase 1.*

| Principle | Status | How the plan complies |
|---|---|---|
| I Inward dependency | PASS | All new code is in `shared/infrastructure`; domain/application untouched and framework-free |
| II Three-model separation | PASS | No new models; no entities or domain types exposed |
| III Ports / services / injection | PASS | No use cases needed; new beans use `@RequiredArgsConstructor` where they have dependencies, no `@Autowired` |
| IV Rich domain | N/A | No business rules involved |
| V Package-by-feature / no `*Config` wiring | PASS | Lives in `shared/infrastructure/web`; beans are `@Component`, no feature `*Config`. Existing `SecurityConfig` is cross-cutting and only touched for the 401 entry point |
| VI CQRS | N/A | No commands or queries |
| VII Single entity per table | N/A | No persistence |
| VIII Boundary validation | PASS | Header value validated at the boundary (filter); no `jakarta.validation` in core |
| IX URL versioning | N/A | No new endpoints |
| X Audit timestamps | N/A | |
| XI Key naming | N/A | |
| XII Value objects | N/A | ID is a transport concern, not a domain concept; kept out of `domain` |

## Project Structure

### Documentation (this feature)

```text
specs/002-correlation-id/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── correlation-id.md
└── tasks.md             # created by /speckit-tasks
```

### Source Code (repository root)

```text
src/main/java/com/zooapp/shared/infrastructure/
├── web/
│   ├── CorrelationIdFilter.java          # NEW: resolve/generate ID, MDC, response header
│   └── CorrelationIdProblemAdvice.java   # NEW: adds correlationId to ProblemDetail bodies
└── security/
    ├── SecurityConfig.java               # CHANGED: 401 entry point writes ProblemDetail
    └── ApiKeyAuthenticationEntryPoint.java # NEW: JSON 401 with correlationId

src/main/resources/application.yml        # CHANGED: logging.pattern.correlation

src/test/java/com/zooapp/shared/infrastructure/web/
├── CorrelationIdFilterTest.java
└── CorrelationIdProblemAdviceTest.java
```

**Structure Decision**: Cross-cutting concern, so it goes in `com.zooapp.shared.infrastructure` next to existing security and global exception handling, not in a feature package.

## Complexity Tracking

No constitution violations.
