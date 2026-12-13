# Spring Boot Boilerplate Roadmap

A study and implementation checklist to turn this project into a clean, production-ready Java / Spring Boot boilerplate.

---

## Phase 1: Fix Existing Bugs & Config Issues

### 1. Fix Failing Tests & Validate Configuration Properties
- **Current issue**: `./mvnw test` fails with a `NullPointerException` in `ApiKeyFilter` because `src/test/resources/application.yml` replaces `src/main/resources/application.yml` and omits `app.security.*`.
- **What to study**:
  - How Spring Boot loads `application.yml` vs `application-{profile}.yml` in `src/main/resources` and `src/test/resources`.
  - Validating `@ConfigurationProperties` records with `@Validated` and Jakarta Bean Validation (`@NotBlank`).
- **Tasks**:
  - [ ] Add `@Validated` and `@NotBlank` to `SecurityProperties` so missing properties fail fast with a clear message at startup.
  - [ ] Provide test security properties in `src/test/resources/application.yml` (or use `@ActiveProfiles("test")` with `application-test.yml`).
  - [ ] Verify `./mvnw test` passes.

### 2. Separate Environment Profiles & Harden Defaults
- **Current issue**: `src/main/resources/application.yml` defaults to H2 in-memory DB, `h2.console.enabled=true`, `ddl-auto: update`, `show-sql: true`, and `api-key: change-me`. Also, `spring.jpa.open-in-view` is not disabled.
- **What to study**:
  - Spring Profiles (`default`, `local`, `test`, `prod`).
  - Why `spring.jpa.open-in-view=false` matters (avoids hidden lazy-loading DB queries during JSON serialization and aligns with Hexagonal Architecture).
  - Why `ddl-auto: update` is unsafe in production (use `validate` + migration tool instead).
- **Tasks**:
  - [ ] Make `application.yml` production-safe (PostgreSQL via env vars, `ddl-auto: validate`, `open-in-view: false`, `show-sql: false`, no default weak API key).
  - [ ] Create `application-local.yml` for local development (local Postgres from `compose.yml` or H2 + H2 console).
  - [ ] Move H2 / `spring-boot-h2console` to `test` scope (or keep only if you explicitly want an in-memory local profile).
  - [ ] If H2 console is kept for `local`, permit `/h2-console/**` only in the `local` profile.

### 3. Restrict `ResponseEnvelopeAdvice` Scope
- **Current issue**: `ResponseEnvelopeAdvice.supports(...)` returns `true` for every controller in the classpath.
- **What to study**:
  - How `ResponseBodyAdvice` interacts with Spring Boot Actuator, `springdoc-openapi` (Swagger), and non-JSON responses (`byte[]`, `Resource`, `ResponseEntity<Void>`).
- **Tasks**:
  - [ ] Restrict `@RestControllerAdvice(basePackages = "com.yourbasepackage")` so framework endpoints (Actuator, Swagger) are not wrapped.
  - [ ] Skip wrapping for `byte[]`, `Resource`, `ProblemDetail`, or already-wrapped `ApiResponse`.

### 4. Align Code & Architecture Constitution (`.specify/memory/constitution.md`)
- **Current contradictions**:
  - **Error contract**: Constitution Principle VIII specifies RFC 7807 `ProblemDetail`, while `GlobalExceptionHandler` & `SecurityErrorHandler` return custom `ApiResponse<ApiError>`.
  - **Java version**: `pom.xml` uses Java `25`; `constitution.md` specifies Java `21`.
  - **Constructor injection**: Constitution Principle III requires Lombok `@RequiredArgsConstructor`, while `SecurityErrorHandler`, `ResponseEnvelopeAdvice`, and `WebMvcConfig` use hand-written constructors.
- **What to study**:
  - RFC 7807 (`ProblemDetail` in Spring 6 / Boot 3-4) vs custom response envelopes (`{ success, status, data }`) — pros and cons of each.
- **Tasks**:
  - [ ] Decide on one error/response format (`ProblemDetail` or `ApiResponse`) and align both code and `constitution.md`.
  - [ ] Align Java version between `pom.xml` and `constitution.md`.
  - [ ] Standardize constructor injection style across all beans.

### 5. Clean Up Project-Specific Leftovers
- **Tasks**:
  - [ ] Remove empty leftover test directories (`src/test/java/com/zooapp/continent/`, `src/test/java/com/zooapp/todo/`).
  - [ ] Decide whether Redis belongs in the boilerplate: either add `spring-boot-starter-data-redis` + config, or remove Redis from `compose.yml` and `k8s/redis.yml`.
  - [ ] Verify PostgreSQL image tag in `compose.yml` and `k8s/postgres.yml` (currently `postgres:19-alpine`).
  - [ ] When turning this into a template repo, generalize `com.zooapp`, `ZooappApplication`, `zoodb`, and remove `db-diagrams/zoo_database.dbml`.

---

## Phase 2: Core Boilerplate Features to Study & Add

### 6. Database Migrations (Flyway or Liquibase)
- **Why it matters**: Version-controlled, repeatable schema changes instead of Hibernate `ddl-auto: update`.
- **What to study**:
  - Flyway basics (`src/main/resources/db/migration/V1__init.sql`, naming conventions, `spring.flyway.*`).
  - Combining Flyway with `spring.jpa.hibernate.ddl-auto: validate`.
- **Tasks**:
  - [ ] Add Flyway dependency (`flyway-core` + `flyway-database-postgresql`).
  - [ ] Create an initial baseline/example migration under `src/main/resources/db/migration/`.
  - [ ] Set `spring.jpa.hibernate.ddl-auto: validate`.

### 7. Observability & Health Checks (Spring Boot Actuator)
- **Why it matters**: Essential for Docker healthchecks, Kubernetes liveness/readiness probes, and monitoring.
- **What to study**:
  - `spring-boot-starter-actuator` endpoints (`/actuator/health`, `/actuator/health/liveness`, `/actuator/health/readiness`, `/actuator/info`, `/actuator/metrics`).
  - Securing Actuator endpoints in `SecurityConfig` (exposing only health probes publicly, protecting the rest).
  - Structured JSON logging (Spring Boot's built-in `logging.structured.format.console=ecs|logstash|gelf`).
- **Tasks**:
  - [ ] Add `spring-boot-starter-actuator` to `pom.xml`.
  - [ ] Enable liveness/readiness probes (`management.endpoint.health.probes.enabled: true`).
  - [ ] Permit `/actuator/health/**` in `SecurityConfig` and ensure `ResponseEnvelopeAdvice` does not wrap it.
  - [ ] Configure structured JSON logging for production profile.

### 8. Testing Foundation (Shared Infra Tests + Testcontainers)
- **Why it matters**: A boilerplate's shared plumbing must be proven to work, and DB tests should run against real PostgreSQL rather than H2 (which differs in SQL dialect, constraints, and types).
- **What to study**:
  - `@WebMvcTest` and MockMvc for testing filters, interceptors, security, and exception handling.
  - Testcontainers + `@ServiceConnection` in Spring Boot for zero-boilerplate PostgreSQL integration tests.
- **Tasks**:
  - [ ] Add tests for `CorrelationIdFilter` (valid header reuse, invalid header replacement, MDC cleanup).
  - [ ] Add tests for `ApiKeyFilter` & `SecurityErrorHandler` (missing key -> 401, wrong key -> 401, valid key -> 200).
  - [ ] Add tests for `GlobalExceptionHandler` (validation errors -> 400 with field violations, 404, 500).
  - [ ] Add tests for `ResponseEnvelopeAdvice` (JSON objects, `String` responses, already-wrapped responses).
  - [ ] Add Testcontainers (`spring-boot-testcontainers` + `org.testcontainers:postgresql`) for persistence integration tests.

### 9. API Documentation (OpenAPI / Swagger)
- **Why it matters**: Interactive API docs and machine-readable OpenAPI specs out of the box.
- **What to study**:
  - `springdoc-openapi` compatibility with Spring Boot 4.
  - Configuring `X-API-KEY` security scheme in OpenAPI so Swagger UI can send the header.
  - Disabling Swagger UI in production profiles.
- **Tasks**:
  - [ ] Add `springdoc-openapi-starter-webmvc-ui` (verify Spring Boot 4 compatible version).
  - [ ] Configure global `X-API-KEY` security scheme in an `OpenApiConfig`.
  - [ ] Permit `/v3/api-docs/**` and `/swagger-ui/**` in dev/local only.

### 10. Containerization & Kubernetes App Manifests
- **Why it matters**: `compose.yml` and `k8s/` currently only run Postgres and Redis, not the Spring Boot app itself.
- **What to study**:
  - Multi-stage Dockerfiles for Java (build stage with Maven + minimal JRE runtime stage, non-root user).
  - Spring Boot layered JARs or Cloud Native Buildpacks (`./mvnw spring-boot:build-image`).
  - K8s `Deployment`, `Service`, `ConfigMap`, `Secret`, and HTTP probes pointing to `/actuator/health/readiness` and `/actuator/health/liveness`.
- **Tasks**:
  - [ ] Create a multi-stage `Dockerfile` and `.dockerignore`.
  - [ ] Add an `app` service to `compose.yml` (optional profile) or document running locally.
  - [ ] Add `k8s/app.yml` with Deployment, Service, resource limits, and Actuator HTTP probes.

### 11. Architecture Enforcement & CI Pipeline
- **Why it matters**: Automates the rules in `.specify/memory/constitution.md` so violations are caught by the build instead of manual code review.
- **What to study**:
  - **ArchUnit**: Writing JUnit tests that enforce package dependencies (`domain` has no Spring/JPA/Lombok imports, `infrastructure -> application -> domain` only).
  - **Spotless** or **Checkstyle**: Automated code formatting/linting in Maven.
  - **GitHub Actions**: Running `./mvnw verify` on every push and PR.
- **Tasks**:
  - [ ] Add ArchUnit (`archunit-junit5`) and write architecture tests matching `constitution.md`.
  - [ ] Add Spotless or Checkstyle plugin to `pom.xml`.
  - [ ] Add `.github/workflows/ci.yml` to run `./mvnw verify` on pull requests.

### 12. Caching Strategy (Spring Cache + Redis / Caffeine)
- **Why it matters**: Reduces database load and latency for read-heavy endpoints, and puts the Redis setup in `compose.yml` and `k8s/redis.yml` (see #5) to real use.
- **What to study**:
  - Spring Cache abstraction (`@EnableCaching`, `@Cacheable`, `@CachePut`, `@CacheEvict`) and keeping caching out of the `domain` layer.
  - Core strategies & trade-offs: **Cache-Aside** (Spring's default with `@Cacheable`), TTL expiration, cache invalidation on writes, and in-memory (**Caffeine**) vs distributed (**Redis**).
  - Redis serialization (`RedisCacheConfiguration` with JSON instead of default Java serialization) and graceful fallback on Redis errors (`CacheErrorHandler`).
- **Tasks**:
  - [ ] Add `spring-boot-starter-cache` plus your chosen provider (`spring-boot-starter-data-redis` for distributed caching, or `caffeine` for in-memory).
  - [ ] Create a `CacheConfig` with `@EnableCaching`, default TTL, per-cache TTL overrides, and JSON value serialization (if using Redis).
  - [ ] Configure `spring.cache.type: none` in `application-test.yml` by default (enabling it only in dedicated cache tests).
  - [ ] Add a cache test verifying cache hits skip repeated repository calls and updates/deletes evict stale entries.

---

## Suggested Study & Implementation Order

1. **Spring Profiles & `@ConfigurationProperties` validation** -> Fix Phase 1 (#1, #2)
2. **Error handling (`ProblemDetail` vs `ApiResponse`) & `ResponseBodyAdvice`** -> Fix Phase 1 (#3, #4)
3. **MockMvc / `@WebMvcTest`** -> Test all shared infrastructure (#8a)
4. **Flyway + `ddl-auto: validate` + Testcontainers** -> Real DB workflow (#6, #8b)
5. **Spring Boot Actuator + Docker + K8s probes** -> Production readiness (#7, #10)
6. **OpenAPI / Swagger** -> Developer experience (#9)
7. **ArchUnit + Spotless + GitHub Actions CI** -> Automated quality gates (#11)
8. **Spring Cache + Redis / Caffeine** -> Caching strategy (#12)
