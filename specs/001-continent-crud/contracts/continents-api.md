# Contract: Continents API (v1)

Base path: `/api/v1/continents`. All requests need header `X-API-KEY`. Errors use `application/problem+json`.

Request body (create/update) `ContinentRequest`: `{ "name": "Africa" }` — required, non-blank, max 20 chars.

Response `ContinentResponse`: `{ "id": "uuid", "name": "Africa", "createdAt": "ISO-8601", "updatedAt": "ISO-8601" }`

| Method | Path | Success | Errors |
|---|---|---|---|
| POST | `/api/v1/continents` | 201 + body + `Location` | 400 validation, 409 duplicate name |
| GET | `/api/v1/continents` | 200 array, sorted by name (empty array if none) | — |
| GET | `/api/v1/continents/{id}` | 200 | 404 |
| PUT | `/api/v1/continents/{id}` | 200 + body | 400, 404, 409 duplicate |
| DELETE | `/api/v1/continents/{id}` | 204 | 404, 409 in use (once Country exists) |

400 body includes `errors: [{ "field": "name", "message": "..." }]`.
