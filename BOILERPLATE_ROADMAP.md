# Spring Boot Boilerplate Roadmap

A study and implementation checklist to turn this project into a clean, production-ready Java / Spring Boot boilerplate.

---

## Phase 1: Fix Existing Bugs & Config Issues

### 1. Fix Failing Tests & Validate Configuration Properties
- **Original issue**: `./mvnw test` failed with a `NullPointerException` in `ApiKeyFilter` because `src/test/resources/application.yml` replaces `src/main/resources/application.yml` and omitted `app.security.*`. The test properties were added later; the remaining gap was fail-fast validation, now done.
- **What to study**:
  - How Spring Boot loads `application.yml` vs `application-{profile}.yml` in `src/main/resources` and `src/test/resources`.
  - Validating `@ConfigurationProperties` records with `@Validated` and Jakarta Bean Validation (`@NotBlank`).
- **Resources**:
  - [Spring Boot: Externalized Configuration](https://docs.spring.io/spring-boot/reference/features/external-config.html)
  - [Spring Boot: Validating `@ConfigurationProperties`](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.typesafe-configuration-properties.validation)
- **Tasks**:
  - [x] Add `@Validated` and `@NotBlank` to `SecurityProperties` so missing properties fail fast with a clear message at startup.
  - [x] Provide test security properties in `src/test/resources/application.yml` (or use `@ActiveProfiles("test")` with `application-test.yml`).
  - [x] Verify `./mvnw test` passes.

### 2. Separate Environment Profiles & Harden Defaults
- **Current issue**: `src/main/resources/application.yml` defaults to H2 in-memory DB, `h2.console.enabled=true`, `ddl-auto: update`, `show-sql: true`, and `api-key: change-me`. Also, `spring.jpa.open-in-view` is not disabled.
- **What to study**:
  - Spring Profiles (`default`, `local`, `test`, `prod`).
  - Why `spring.jpa.open-in-view=false` matters (avoids hidden lazy-loading DB queries during JSON serialization and aligns with Hexagonal Architecture).
  - Why `ddl-auto: update` is unsafe in production (use `validate` + migration tool instead).
- **Resources**:
  - [Spring Boot: Profiles](https://docs.spring.io/spring-boot/reference/features/profiles.html)
  - [Vlad Mihalcea: The Open Session in View Anti-Pattern](https://vladmihalcea.com/the-open-session-in-view-anti-pattern/)
  - [Spring Boot: Initializing a Database Using Hibernate](https://docs.spring.io/spring-boot/how-to/data-initialization.html#howto.data-initialization.using-hibernate)
- **Tasks**:
  - [x] Make `application.yml` production-safe (PostgreSQL via env vars, `ddl-auto: validate`, `open-in-view: false`, `show-sql: false`, no default weak API key).
  - [x] Create `application-local.yml` for local development (local Postgres from `compose.yml` or H2 + H2 console).
  - [x] Remove H2 / `spring-boot-h2console` (local runs on Postgres; tests use Testcontainers).
  - [x] H2 console removed, so no `/h2-console/**` rule or `h2ConsoleEnabled` property remains.

### 3. Restrict `ResponseEnvelopeAdvice` Scope
- **Current issue**: `ResponseEnvelopeAdvice.supports(...)` returns `true` for every controller in the classpath.
- **What to study**:
  - How `ResponseBodyAdvice` interacts with Spring Boot Actuator, `springdoc-openapi` (Swagger), and non-JSON responses (`byte[]`, `Resource`, `ResponseEntity<Void>`).
- **Resources**:
  - [Spring Framework: `ResponseBodyAdvice` Javadoc](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/web/servlet/mvc/method/annotation/ResponseBodyAdvice.html)
  - [Spring Framework: `@ControllerAdvice` / `@RestControllerAdvice`](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-advice.html)
- **Tasks**:
  - [x] Restrict `@RestControllerAdvice(basePackages = "com.yourbasepackage")` so framework endpoints (Actuator, Swagger) are not wrapped.
  - [x] Skip wrapping for `byte[]`, `Resource`, `ProblemDetail`, or already-wrapped `ApiResponse`.

### 4. Align Code & Architecture Constitution (`.specify/memory/constitution.md`)
- **Current contradictions**:
  - **Error contract**: Constitution Principle VIII specifies RFC 7807 `ProblemDetail`, while `GlobalExceptionHandler` & `SecurityErrorHandler` return custom `ApiResponse<ApiError>`.
  - **Java version**: `pom.xml` uses Java `25`; `constitution.md` specifies Java `21`.
  - **Constructor injection**: Constitution Principle III requires Lombok `@RequiredArgsConstructor`, while `SecurityErrorHandler`, `ResponseEnvelopeAdvice`, and `WebMvcConfig` use hand-written constructors.
- **What to study**:
  - RFC 7807 (`ProblemDetail` in Spring 6 / Boot 3-4) vs custom response envelopes (`{ success, status, data }`) — pros and cons of each.
- **Resources**:
  - [Spring Framework: Error Responses (`ProblemDetail`)](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html)
  - [RFC 9457: Problem Details for HTTP APIs (supersedes RFC 7807)](https://www.rfc-editor.org/rfc/rfc9457.html)
- **Tasks**:
  - [x] Decide on one error/response format: errors are RFC 9457 `ProblemDetail` (`application/problem+json`, field errors under `violations`); successful responses keep the `ApiResponse` envelope.
  - [x] Align Java version between `pom.xml` and `constitution.md`.
  - [x] Standardize constructor injection style across all beans.

### 5. Clean Up Project-Specific Leftovers
- **Tasks**:
  - [x] Remove empty leftover test directories (`continent/` no longer exists; `todo/` now holds real tests, and no empty dirs remain under `src/test`).
  - [x] Decide whether Redis belongs in the boilerplate: **keep** it in `compose.yml` and `k8s/redis.yml`; the dependency + config are added in step 12 (caching).
  - [x] Verify PostgreSQL image tag in `compose.yml` and `k8s/postgres.yml`: `postgres:19-alpine` (and `redis:8-alpine`) exist on Docker Hub.
  - [ ] When turning this into a template repo, generalize `com.zooapp`, `ZooappApplication`, `zoodb`, and remove `db-diagrams/zoo_database.dbml`.

### 5.1 Fail Fast When `API_KEY` Is Unset (Security)
- **Original issue** (fixed): `application.yml` set `api-key: ${API_KEY}`. When `API_KEY` is unset, `@ConfigurationProperties` binding keeps the literal text `${API_KEY}`, which passed `@NotBlank`. The app started, and any request sending `X-API-KEY: ${API_KEY}` was authenticated (reproduced against the packaged jar: `200` on `/api/v1/todos`). This left a gap in #1 (fail fast) and #2 (no default weak API key).
- **What to study**:
  - How unresolved placeholders behave in `@ConfigurationProperties` binding compared with `@Value`.
  - Empty placeholder defaults (`${API_KEY:}`) so that `@NotBlank` rejects a missing variable.
- **Resources**:
  - [Spring Boot: Property Placeholders](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.files.property-placeholders)
- **Tasks**:
  - [x] Change `application.yml` to `api-key: ${API_KEY:}`.
  - [x] Add a test proving startup fails without `API_KEY`. It must load the main `application.yml`, which `src/test/resources/application.yml` currently shadows.
  - [x] Re-run the packaged app without `API_KEY` and confirm it refuses to start.

---

## Phase 2: Core Boilerplate Features to Study & Add

### 6. Database Migrations (Flyway or Liquibase)
- **Why it matters**: Version-controlled, repeatable schema changes instead of Hibernate `ddl-auto: update`.
- **What to study**:
  - Flyway basics (`src/main/resources/db/migration/V1__init.sql`, naming conventions, `spring.flyway.*`).
  - Combining Flyway with `spring.jpa.hibernate.ddl-auto: validate`.
- **Resources**:
  - [Spring Boot: Use a Higher-Level Database Migration Tool (Flyway)](https://docs.spring.io/spring-boot/how-to/data-initialization.html#howto.data-initialization.migration-tool.flyway)
  - [Flyway Documentation: Migrations & Naming](https://documentation.red-gate.com/fd/migrations-184127470.html)
- **Tasks**:
  - [x] Add Flyway dependency (`flyway-core` + `flyway-database-postgresql`).
  - [x] Create an initial baseline/example migration under `src/main/resources/db/migration/`.
  - [x] Set `spring.jpa.hibernate.ddl-auto: validate` (`application-local.yml` no longer overrides it).
  - [x] Dev-only seed data: `db/seed/R__seed_todos.sql`, loaded only by the `local` profile via `spring.flyway.locations`.
  - [x] Tests run on Postgres via Testcontainers (step 8) with Flyway enabled and `ddl-auto: validate`; H2 was removed entirely.

### 7. Observability & Health Checks (Spring Boot Actuator)
- **Why it matters**: Essential for Docker healthchecks, Kubernetes liveness/readiness probes, and monitoring.
- **What to study**:
  - `spring-boot-starter-actuator` endpoints (`/actuator/health`, `/actuator/health/liveness`, `/actuator/health/readiness`, `/actuator/info`, `/actuator/metrics`).
  - Securing Actuator endpoints in `SecurityConfig` (exposing only health probes publicly, protecting the rest).
  - Structured JSON logging (Spring Boot's built-in `logging.structured.format.console=ecs|logstash|gelf`).
- **Resources**:
  - [Spring Boot: Actuator Production-Ready Features](https://docs.spring.io/spring-boot/reference/actuator/index.html)
  - [Spring Boot: Kubernetes Probes](https://docs.spring.io/spring-boot/reference/actuator/endpoints.html#actuator.endpoints.kubernetes-probes)
  - [Spring Boot: Structured Logging](https://docs.spring.io/spring-boot/reference/features/logging.html#features.logging.structured)
- **Tasks**:
  - [x] Add `spring-boot-starter-actuator` to `pom.xml`.
  - [x] Enable liveness/readiness probes (`management.endpoint.health.probes.enabled: true`).
  - [x] Permit `/actuator/health/**` in `SecurityConfig` and ensure `ResponseEnvelopeAdvice` does not wrap it.
  - [x] Configure structured JSON logging for production profile.

### 8. Testing Foundation (Shared Infra Tests + Testcontainers)
- **Why it matters**: A boilerplate's shared plumbing must be proven to work, and DB tests should run against real PostgreSQL rather than H2 (which differs in SQL dialect, constraints, and types).
- **What to study**:
  - `@WebMvcTest` and MockMvc for testing filters, interceptors, security, and exception handling.
  - Testcontainers + `@ServiceConnection` in Spring Boot for zero-boilerplate PostgreSQL integration tests.
- **Resources**:
  - [Spring Boot: Auto-configured Spring MVC Tests (`@WebMvcTest`)](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html#testing.spring-boot-applications.spring-mvc-tests)
  - [Spring Boot: Testcontainers & `@ServiceConnection`](https://docs.spring.io/spring-boot/reference/testing/testcontainers.html)
  - [Testcontainers for Java: PostgreSQL Module](https://java.testcontainers.org/modules/databases/postgres/)
- **Tasks**:
  - [x] Add tests for `CorrelationIdFilter` (valid header reuse, invalid header replacement, MDC cleanup).
  - [x] Add tests for `ApiKeyFilter` & `SecurityErrorHandler` (missing key -> 401, wrong key -> 401, valid key -> 200).
  - [x] Add tests for `GlobalExceptionHandler` (validation errors -> 400 with field violations, 404, 500).
  - [x] Add tests for `ResponseEnvelopeAdvice` (JSON objects, `String` responses, already-wrapped responses).
  - [x] Add Testcontainers (`spring-boot-testcontainers` + `org.testcontainers:postgresql`) for persistence integration tests.

### 9. API Documentation (OpenAPI / Swagger)
- **Why it matters**: Interactive API docs and machine-readable OpenAPI specs out of the box.
- **What to study**:
  - `springdoc-openapi` compatibility with Spring Boot 4.
  - Configuring `X-API-KEY` security scheme in OpenAPI so Swagger UI can send the header.
  - Disabling Swagger UI in production profiles.
- **Resources**:
  - [springdoc-openapi Official Documentation](https://springdoc.org/)
  - [Swagger / OpenAPI Guide: API Keys Authentication](https://swagger.io/docs/specification/v3_0/authentication/api-keys/)
- **Tasks**:
  - [x] Add `springdoc-openapi-starter-webmvc-ui` 3.2.1 (3.x line targets Spring Boot 4; version pinned in `springdoc.version`).
  - [x] Configure global `X-API-KEY` security scheme in an `OpenApiConfig`.
  - [x] Permit `/v3/api-docs/**` and `/swagger-ui/**` in dev/local only (springdoc disabled by default, enabled in `application-local.yml`; `SecurityConfig` permits the paths only when enabled).

### 10. Containerization & Kubernetes App Manifests
- **Why it matters**: `compose.yml` and `k8s/` currently only run Postgres and Redis, not the Spring Boot app itself.
- **What to study**:
  - Multi-stage Dockerfiles for Java (build stage with Maven + minimal JRE runtime stage, non-root user).
  - Spring Boot layered JARs or Cloud Native Buildpacks (`./mvnw spring-boot:build-image`).
  - K8s `Deployment`, `Service`, `ConfigMap`, `Secret`, and HTTP probes pointing to `/actuator/health/readiness` and `/actuator/health/liveness`.
- **Resources**:
  - [Spring Boot: Efficient Container Images & Layered JARs](https://docs.spring.io/spring-boot/reference/packaging/container-images/dockerfiles.html)
  - [Docker Docs: Multi-Stage Builds](https://docs.docker.com/build/building/multi-stage/)
  - [Kubernetes Docs: Configure Liveness, Readiness and Startup Probes](https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/)
- **Tasks**:
  - [x] Create a multi-stage `Dockerfile` and `.dockerignore`.
  - [x] Add an `app` service to `compose.yml` (optional profile) or document running locally.
  - [x] Add `k8s/app.yml` with Deployment, Service, resource limits, and Actuator HTTP probes.

### 11. Architecture Enforcement & CI Pipeline
- **Why it matters**: Automates the rules in `.specify/memory/constitution.md` so violations are caught by the build instead of manual code review.
- **What to study**:
  - **ArchUnit**: Writing JUnit tests that enforce package dependencies (`domain` has no Spring/JPA/Lombok imports, `infrastructure -> application -> domain` only).
  - **Spotless** or **Checkstyle**: Automated code formatting/linting in Maven.
  - **GitHub Actions**: Running `./mvnw verify` on every push and PR.
- **Resources**:
  - [ArchUnit User Guide](https://www.archunit.org/userguide/html/000_Index.html)
  - [Spotless Maven Plugin](https://github.com/diffplug/spotless/tree/main/plugin-maven)
  - [GitHub Actions: Building and Testing Java with Maven](https://docs.github.com/en/actions/use-cases-and-examples/building-and-testing/building-and-testing-java-with-maven)
- **Tasks**:
  - [x] Add ArchUnit (`archunit-junit6`, matching the project's JUnit 6) and write architecture tests matching `constitution.md` (`src/test/java/com/zooapp/architecture/`; Lombok imports are checked by a source scan).
  - [x] Add Spotless (palantir-java-format) to `pom.xml`: `./mvnw verify` checks formatting, `./mvnw spotless:apply` fixes it.
  - [x] Add `.github/workflows/ci.yml` to run `./mvnw verify` on pull requests and pushes to `main` / `develop`.

### 12. Caching Strategy (Spring Cache + Redis / Caffeine)
- **Why it matters**: Reduces database load and latency for read-heavy endpoints, and puts the Redis setup in `compose.yml` and `k8s/redis.yml` (see #5) to real use.
- **What to study**:
  - Spring Cache abstraction (`@EnableCaching`, `@Cacheable`, `@CachePut`, `@CacheEvict`) and keeping caching out of the `domain` layer.
  - Core strategies & trade-offs: **Cache-Aside** (Spring's default with `@Cacheable`), TTL expiration, cache invalidation on writes, and in-memory (**Caffeine**) vs distributed (**Redis**).
  - Redis serialization (`RedisCacheConfiguration` with JSON instead of default Java serialization) and graceful fallback on Redis errors (`CacheErrorHandler`).
- **Resources**:
  - [Spring Boot: Caching](https://docs.spring.io/spring-boot/reference/io/caching.html)
  - [Spring Framework: Cache Abstraction](https://docs.spring.io/spring-framework/reference/integration/cache.html)
  - [Spring Data Redis: Redis Cache](https://docs.spring.io/spring-data/redis/reference/redis/redis-cache.html)
  - [Caffeine Cache Wiki](https://github.com/ben-manes/caffeine/wiki)
- **Tasks**:
  - [ ] Add `spring-boot-starter-cache` plus your chosen provider (`spring-boot-starter-data-redis` for distributed caching, or `caffeine` for in-memory).
  - [ ] Create a `CacheConfig` with `@EnableCaching`, default TTL, per-cache TTL overrides, and JSON value serialization (if using Redis).
  - [ ] Configure `spring.cache.type: none` in `application-test.yml` by default (enabling it only in dedicated cache tests).
  - [ ] Add a cache test verifying cache hits skip repeated repository calls and updates/deletes evict stale entries.

---

## Suggested Study & Implementation Order

1. **Spring Profiles & `@ConfigurationProperties` validation** -> Fix Phase 1 (#1, #2, #5.1)
2. **Error handling (`ProblemDetail` vs `ApiResponse`) & `ResponseBodyAdvice`** -> Fix Phase 1 (#3, #4)
3. **MockMvc / `@WebMvcTest`** -> Test all shared infrastructure (#8a)
4. **Flyway + `ddl-auto: validate` + Testcontainers** -> Real DB workflow (#6, #8b)
5. **Spring Boot Actuator + Docker + K8s probes** -> Production readiness (#7, #10)
6. **OpenAPI / Swagger** -> Developer experience (#9)
7. **ArchUnit + Spotless + GitHub Actions CI** -> Automated quality gates (#11)
8. **Spring Cache + Redis / Caffeine** -> Caching strategy (#12)
