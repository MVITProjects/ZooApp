# Quickstart: Continent CRUD validation

Prerequisites: Java, `API_KEY` env var (default `change-me`).

1. Run tests: `./mvnw test` — all domain, `@WebMvcTest` and `@DataJpaTest` suites pass.
2. Start app: `./mvnw spring-boot:run`.
3. Scenarios (see [contracts/continents-api.md](contracts/continents-api.md)), each with `-H 'X-API-KEY: change-me'`:
   - POST `{"name":"Africa"}` → 201; GET list shows it (US1).
   - POST `{"name":" africa "}` → 409 duplicate (SC-002).
   - POST `{"name":""}` and a 21-char name → 400 with field error.
   - PUT `/{id}` `{"name":"Afrika"}` → 200, `updatedAt` changes (US2).
   - DELETE `/{id}` → 204; GET `/{id}` → 404; list no longer includes it; POST `Africa` again → 201 (US3, SC-004).
   - Unknown UUID on GET/PUT/DELETE → 404.
4. Review gates from the constitution (import checks, `@Valid`, versioned URL, `@PrePersist` auditing, key naming).
