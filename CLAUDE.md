# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

The project constitution (`.specify/memory/constitution.md`) is the authoritative rule set; `AGENTS.md` holds additional project context. Read them before implementing features. Key points are summarized here.

## Commands

Use the Maven Wrapper from the repo root:

- `./mvnw test` — run all tests (must pass after every change)
- `./mvnw test -Dtest=HelloControllerTest` — single test class (`-Dtest=Class#method` for one method)
- `./mvnw spring-boot:run` — run locally on :8080 (H2 console at `/h2-console`, JDBC `jdbc:h2:mem:zoodb`, user `sa`)
- `./mvnw clean package` — full build

No linter is configured.

## Stack gotchas (Spring Boot 4.2.0, Java 21, Hibernate 7)

Boot 4 is modularized; do not use Boot 3 coordinates/imports:
- Starters: `spring-boot-starter-webmvc` (not `-web`), tests via `spring-boot-starter-webmvc-test` / `spring-boot-starter-data-jpa-test`.
- `@WebMvcTest` import is `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`.
- Lombok is wired via explicit `annotationProcessorPaths` in `pom.xml` for both `default-compile` and `default-testCompile`; any new annotation processor (e.g. MapStruct) must be registered in both.
- `spring.jpa.open-in-view=false`: no lazy loading outside transactions; map JPA entities to domain models inside persistence adapters.
- The app currently uses in-memory H2 (temporary); PostgreSQL (`compose.yaml`, `k8s/full-postgres.yaml`) is not yet wired in. Keep tests self-contained (H2/profiles) unless asked otherwise.

## Architecture

Hexagonal (Ports & Adapters), package-by-feature under `com.zoo.zooapp.<feature>/`:

```
domain/{model,exception,service}
application/{command,query,port/in,port/out,service}
infrastructure/{adapter/in/rest/{dto,mapper,controller}, adapter/out/persistence/{entity,mapper,adapter}}
```

- Dependencies point inward only: `infrastructure → application → domain`. `domain`, `application/command`, `application/query` and `application/port` have no Spring/JPA/Jackson imports; `application/service` may use only `@Service` / `@Transactional`.
- Three separate models (REST DTO ↔ domain model ↔ JPA entity) with explicit mappers in `infrastructure`; never expose entities or domain models from controllers.
- Light CQRS: commands in `application/command`, queries in `application/query`, both framework-free immutable `record`s taking part in every inbound port.
- Inbound ports are granular use cases (`CreateXUseCase`); ONE `@Service` class per feature implements them all. Outbound ports (`XRepositoryPort`) use domain types only.
- Beans are auto-wired (`@Service`, `@Repository`, `@Component`, constructor injection). No per-feature `*Config` classes.
- One `@Entity` per table; no `*RefEntity`/`*RefJpaRepository`. Blocked deletes rely on the DB foreign key: the persistence adapter translates `DataIntegrityViolationException` into a domain conflict exception.
- Boundary validation: Request DTO fields carry `jakarta.validation` constraints matching the SQL columns, `@RequestBody` is `@Valid`, and the exception handler returns `400` `ProblemDetail` with field errors. No `jakarta.validation` in `domain` or `application`.
- Build inside-out: domain → commands/queries + ports → service → adapters → boundary verification.
- Prefer `record`s for DTOs/commands/queries. Tests mirror the main package layout: plain JUnit for domain/application, `@WebMvcTest` for REST adapters, `@DataJpaTest` for persistence adapters.
- `controller/HelloController` is only a smoke test, not a pattern to follow.

## Database schema

Authoritative schema is in `DiagramSQL/` (`zoo_database.sql`, `zoo_database.dbml`, `diagram.md`); keep all three in sync when changing it. Conventions:
- English names only (diagram.md maps legacy Spanish names).
- 9 tables, UUID PKs named `id_<table>`; FKs named `fk_<role>` with index `idx_<table>_<fk_column>`.
- `animal.fk_zoo` is the only nullable FK. `country` is referenced twice (`city.fk_country`, `animal.fk_origin`).
- `conservation_status.status_code` (VARCHAR(5)) and `status_name` (VARCHAR(20)) are unique; match the SQL column lengths in `@Column(length=…)` and validation.

## Infrastructure

- `.env` is gitignored; update `.env.example` when adding variables.
- `compose.yaml` healthcheck passes `-d ${DB_PASSWORD}` to `pg_isready` — keep in mind when debugging container health.
