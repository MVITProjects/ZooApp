# AGENTS.md

Instructions and project context for AI coding agents working in **NewZooApp** (`com.zoo:zooapp`).

---

## 1. Project Overview

- **What it is:** A Java 21 / Spring Boot 4.2.0 REST API backend for a zoo management system (zoos, animals, taxonomy, and geographic hierarchy).
- **Current state:** Early development. Contains `ZooappApplication`, a smoke-test `HelloController` (`GET /hello`), the first feature (`continent` CRUD), tests, an in-memory H2 configuration in `src/main/resources/application.yml`, and complete PostgreSQL schema + container/K8s definitions ready to be wired in.
- **Root package:** `com.zoo.zooapp`

---

## 2. Build, Run & Test Commands

Always use the Maven Wrapper (`./mvnw`) from the repository root:

- **Run all tests:** `./mvnw test`
- **Run a single test class:** `./mvnw test -Dtest=HelloControllerTest`
- **Compile only:** `./mvnw test-compile`
- **Run locally:** `./mvnw spring-boot:run`
- **Clean build:** `./mvnw clean package`

Verify `./mvnw test` passes after every code change.

---

## 3. Tech Stack & Spring Boot 4.2.0 Specifics

This project uses **Spring Boot 4.2.0** (with Hibernate ORM 7.x and Java 21). Pay close attention to Spring Boot 4 modularization changes — do **not** fall back to Spring Boot 3 coordinates or imports:

- **Web starter:** `spring-boot-starter-webmvc` (not `spring-boot-starter-web`).
- **Test starters:** `spring-boot-starter-webmvc-test` and `spring-boot-starter-data-jpa-test`.
- **Web slice test import:** Use `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` (see `src/test/java/com/zoo/zooapp/controller/HelloControllerTest.java`), **not** the legacy `org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest`.
- **H2 Console:** Provided by `spring-boot-h2console`.
- **Lombok:** Configured with explicit `annotationProcessorPaths` in `pom.xml` for both `default-compile` and `default-testCompile`. When adding another annotation processor (e.g., MapStruct), register it in both executions in `pom.xml`.
- **JPA OSIV:** `spring.jpa.open-in-view=false` is explicitly set. Never rely on lazy loading outside transactional boundaries; map JPA entities to domain models inside persistence adapters (`infrastructure/adapter/out/persistence`).

---

## 4. Database Schema & Domain Model

The authoritative schema lives in `DiagramSQL/`:
- `DiagramSQL/zoo_database.sql` — PostgreSQL 13+ (tested on 18) DDL
- `DiagramSQL/zoo_database.dbml` — DBML definition
- `DiagramSQL/diagram.md` — Mermaid ER diagram, FK matrix, and legacy Spanish → English mapping

### Schema Rules & Conventions
- **English naming only:** Use the English table/column names defined in `DiagramSQL/`. Never introduce legacy Spanish names.
- **Primary keys:** All 9 tables use `UUID` primary keys (`DEFAULT gen_random_uuid()`), named `id_<table_name>` (e.g., `id_animal`, `id_zoo`, `id_conservation_status`).
- **Foreign keys:** Named `fk_<role>` (e.g., `fk_continent`, `fk_country`, `fk_city`, `fk_zoo`, `fk_origin`, `fk_sex`, `fk_species`, `fk_family`, `fk_conservation_status`), each backed by an index `idx_<table>_<fk_column>`.
- **Important relationships & constraints:**
  - `animal.fk_zoo` is **nullable** (an animal may belong to zero or one zoo). All other FKs are `NOT NULL`.
  - `country` is referenced twice: `city.fk_country` (location) and `animal.fk_origin` (animal's country of origin).
  - `conservation_status.status_code` (`VARCHAR(5)`) and `conservation_status.status_name` (`VARCHAR(20)`) both have `UNIQUE` constraints.
  - Respect column length constraints from `zoo_database.sql` (e.g., `VARCHAR(20)`, `VARCHAR(30)`, `VARCHAR(15)`, `VARCHAR(5)`) when adding `@Column(length = ...)` and validation annotations.
- **Keep schema artifacts in sync:** If you modify the database schema, update `zoo_database.sql`, `zoo_database.dbml`, and `diagram.md` together (and any migration scripts once Flyway/Liquibase is introduced).
- **H2 vs. PostgreSQL:** `application.yml` currently uses H2 (`jdbc:h2:mem:zoodb`) temporarily. Keep tests self-contained (e.g., via H2 or Spring profiles) unless explicitly asked to wire PostgreSQL/Testcontainers.

---

## 5. Architecture & Code Conventions

This project strictly follows **Hexagonal Architecture (Ports & Adapters)** organized by feature/bounded context.

- **Authoritative rules:** The project constitution, [`.specify/memory/constitution.md`](.specify/memory/constitution.md), is the source of truth. Read it before implementing features; this section only summarizes it.
- **Layout:** `com.zoo.zooapp.<feature>/` with `domain/{model,exception,service}`, `application/{command,query,port/in,port/out,service}` and `infrastructure/{adapter/in/rest/{dto,mapper,controller},adapter/out/persistence/{entity,mapper,adapter}}`. Build inside-out: domain → commands/queries + ports → service → adapters → boundary verification.
- **Inward dependencies:** `infrastructure → application → domain`. `domain`, `application/command`, `application/query` and `application/port` are 100% framework-free. `application/service` may use only `@Service` / `@Transactional`.
- **One service per feature:** a single `@Service` class in `application/service` implements all of the feature's inbound use cases. Inbound ports are granular (`CreateXUseCase`) and take command/query records; outbound ports (`XRepositoryPort`) use domain types only.
- **Light CQRS:** commands (`application/command`) mutate state; queries (`application/query`) are read-only. Both are framework-free immutable `record`s.
- **Auto-wiring, no config classes:** use `@Service`, `@Repository` and `@Component` with constructor injection. Do **not** create per-feature `*Config` classes.
- **Three models:** REST DTO ↔ domain model ↔ JPA entity, with explicit mappers in `infrastructure`. Never expose entities or domain models from controllers.
- **One entity per table:** no `*RefEntity` / `*RefJpaRepository` shadow mappings of another feature's table. Rely on the database foreign key and translate `DataIntegrityViolationException` into the feature's domain conflict exception in the persistence adapter.
- **Boundary validation:** every Request DTO field carries `jakarta.validation` constraints matching `DiagramSQL/zoo_database.sql`; every `@RequestBody` is `@Valid` (`@Validated` for path/query params); the exception handler returns `400` `ProblemDetail` with field-level errors for `MethodArgumentNotValidException` / `ConstraintViolationException`. `jakarta.validation` must never appear in `domain` or `application`; the domain still enforces business invariants itself.
- **DTOs:** Prefer immutable Java `record`s for REST request/response DTOs and use-case commands/queries.
- **Note on existing scaffold:** `HelloController` under `com.zoo.zooapp.controller` is only the initial smoke test; all real domain features must follow the feature-based hexagonal layout under `com.zoo.zooapp.<feature>/`.

---

## 6. Infrastructure & Security Notes

- **Secrets:** Never commit `.env` (already in `.gitignore`). Update `.env.example` whenever new environment variables are introduced.
- **Docker Compose (`compose.yaml`):** Runs `postgres:18.4-alpine3.22`. Note: the existing healthcheck currently passes `-d ${DB_PASSWORD}` to `pg_isready`; be aware of this if troubleshooting container healthchecks.
- **Kubernetes (`k8s/full-postgres.yaml`):** Contains `Secret`, `PersistentVolumeClaim`, `Deployment`, and `NodePort` `Service` for `postgres:18.4-alpine3.22`. Hardcoded base64 credentials in this manifest are for local development only.

---

## 7. Testing Guidelines

- Write pure, fast JUnit 5 unit tests (no Spring context) for `domain` models/services and `application` services (mocking outbound ports).
- Add slice tests (`@WebMvcTest` for REST adapters in `infrastructure/adapter/in/rest`, `@DataJpaTest` for persistence adapters in `infrastructure/adapter/out/persistence`).
- Cover validation with `@WebMvcTest` (invalid body → `400` with field errors).
- Mirror the `src/main/java` package structure under `src/test/java`.
- Ensure `./mvnw test` passes cleanly before finishing any task.
- Before finishing, check: no Spring/JPA/Jackson imports in `domain`, `application/command`, `application/query`, `application/port`; `application/service` uses only `@Service`/`@Transactional`; no `jakarta.validation` outside `infrastructure`; no `*Config` wiring class; no `*RefEntity`; at most one `@Entity` per table.
