# Quickstart: Validating Continents CRUD

**Prerequisites**: Java 21; run from repo root. API key defaults to `change-me` (`API_KEY` env var overrides).

1. Run automated tests: `./mvnw test` — all domain, service, `@WebMvcTest` and `@DataJpaTest` suites pass.
2. Start the app: `./mvnw spring-boot:run`.
3. Walk through the scenarios with `curl -H "X-API-KEY: change-me"` against `http://localhost:8080/api/v1/continents`:
   - `GET` on empty store → `200 []` (US1.3)
   - `POST {"name":"Africa"}` → `201`; appears in `GET` list (US2.1, US1.1)
   - `POST {"name":"africa"}` → `409`; `POST {"name":" "}` → `400`; 21-char name → `400` (US2.2/2.3, edge cases)
   - `PUT /{id} {"name":"Asia"}` → `200`; renaming to an existing name → `409` (US3)
   - `DELETE /{id}` → `204`, then `GET /{id}` → `404` (US4.1)
   - Missing/invalid API key → `401`.
4. In-use delete (US4.2, SC-003): verified by adapter test now; end-to-end once the countries feature exists.

Details: [contracts/continents-api.md](contracts/continents-api.md), [data-model.md](data-model.md).
