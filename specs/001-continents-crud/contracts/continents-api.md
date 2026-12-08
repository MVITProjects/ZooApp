# Contract: Continents REST API (v1)

Base path: `/api/v1/continents`. All requests require the `X-API-KEY` header. Errors use `application/problem+json`.

| Operation | Request | Success | Errors |
|-----------|---------|---------|--------|
| List | `GET /api/v1/continents` | 200 `[ContinentResponse]` sorted by name (empty array if none) | 401 |
| Get | `GET /api/v1/continents/{id}` | 200 `ContinentResponse` | 401, 404 |
| Create | `POST /api/v1/continents` body `ContinentRequest` | 201 `ContinentResponse` + `Location` | 400 (blank / >20 chars), 401, 409 (duplicate name) |
| Update | `PUT /api/v1/continents/{id}` body `ContinentRequest` | 200 `ContinentResponse` | 400, 401, 404, 409 (duplicate name) |
| Delete | `DELETE /api/v1/continents/{id}` | 204 | 401, 404, 409 (in use by other records) |

## ContinentRequest
```json
{ "name": "Africa" }
```
`name`: required, not blank, max 20 chars (trimmed server-side).

## ContinentResponse
```json
{ "id": "uuid", "name": "Africa", "createdAt": "2026-12-08T10:00:00Z", "updatedAt": "2026-12-08T10:00:00Z" }
```

## Validation error (400)
`ProblemDetail` with an `errors` array of `{ "field": "name", "message": "..." }`.
Confirm-before-delete (US4 scenario 3) is a client concern; the API deletes on request.
