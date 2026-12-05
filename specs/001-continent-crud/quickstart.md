# Quickstart: validate Continent CRUD

## Prerequisites
Java 21; run from the repo root. Contract: [contracts/continent-api.md](contracts/continent-api.md).

## Automated
```bash
./mvnw test
```
Expected: all tests pass, including the continent domain, service, `@WebMvcTest` and `@DataJpaTest` suites.

## Manual
```bash
./mvnw spring-boot:run
curl -i -X POST localhost:8080/api/continents -H 'Content-Type: application/json' -d '{"name":"Africa"}'
curl -i localhost:8080/api/continents
curl -i -X POST localhost:8080/api/continents -H 'Content-Type: application/json' -d '{"name":" africa "}'
```
Expected: `201` with a `Location` header; the list contains Africa; the third call returns `409`.

Then update with `PUT /api/continents/{id}` (expect `200`), delete with `DELETE` (expect `204`), and `GET` the same id (expect `404`). A blank or missing name returns `400` with an `errors` array naming the `name` field. The blocked delete (`409`) is proven by the `@DataJpaTest`, which creates a minimal `country` table with a foreign key. To try it by hand, create such a table and insert a row referencing the continent in `/h2-console` (or wait for the country feature), then `DELETE` the continent (expect `409`).
