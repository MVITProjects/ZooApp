# Contract: Correlation ID

Applies to every HTTP endpoint (including 401 responses).

## Request header (optional)

`X-Correlation-ID: <1–64 chars of A-Z a-z 0-9 _ ->`

Invalid values are silently replaced by a generated ID; the request is not rejected.

## Response header (always)

`X-Correlation-ID: <id>` — the supplied valid ID, or a generated UUID.

## Error body (all error responses, `application/problem+json`)

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Validation failed",
  "correlationId": "3f0c2b1e-8d41-4c0a-9a53-6a1f2f1d7b10"
}
```

`correlationId` always equals the response header value. Existing properties (e.g. `errors`) are unchanged.

## 401 change

Previously an empty body; now a `ProblemDetail` JSON body with status 401 and `correlationId`.

## Log line

```text
2026-12-11T10:15:30.123Z  INFO 1234 --- [zooapp] [nio-8080-exec-1] [3f0c2b1e-...] c.z.continent... : message
```

Lines outside a request show an empty `[]`.
