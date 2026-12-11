# Data Model: Correlation ID

No persisted data and no domain model changes.

## Correlation ID (request-scoped value)

| Attribute | Description |
|---|---|
| Value | String, 1–64 chars, `[A-Za-z0-9_-]` |
| Source | Caller header `X-Correlation-ID` if valid; else generated UUID |
| Lifetime | One request; set in the logging context on entry, cleared on exit |
| Appears in | Response header, error response body (`correlationId`), every log line |

### Resolution rules
1. Header absent, blank, too long, or containing disallowed characters → generate a new UUID.
2. Multiple header values → first value is evaluated by rule 1.
3. Valid → reused unchanged.
