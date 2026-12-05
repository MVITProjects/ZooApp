# Contract: Continent REST API

Base path: `/api/continents`. JSON only. Errors use `application/problem+json` (`type`, `title`, `status`, `detail`). A request body that fails validation returns `400` with an extra `errors` array: `[{ "field": "name", "message": "…" }]`.

**ContinentRequest**: `{ "name": "Africa" }`
**ContinentResponse**: `{ "id": "<uuid>", "name": "Africa" }`

| Operation | Request | Success | Errors |
|-----------|---------|---------|--------|
| Create | `POST /api/continents` + ContinentRequest | `201`, ContinentResponse, `Location: /api/continents/{id}` | `400` blank/too long/missing name (with `errors`); `409` duplicate name |
| Get | `GET /api/continents/{id}` | `200`, ContinentResponse | `400` malformed id; `404` |
| List | `GET /api/continents` | `200`, array of ContinentResponse (`[]` if none) | none |
| Update | `PUT /api/continents/{id}` + ContinentRequest | `200`, ContinentResponse | `400` invalid name (with `errors`) or id; `404`; `409` duplicate name |
| Delete | `DELETE /api/continents/{id}` | `204` | `400` malformed id; `404`; `409` continent has countries |

Duplicate check ignores case and surrounding spaces; renaming a continent to its own name (even changing case) is allowed.
