# Quickstart: Validate Correlation ID

Prerequisites: Java 25, `API_KEY` default `change-me`.

```bash
./mvnw test
./mvnw spring-boot:run
```

## Scenarios (see [contract](contracts/correlation-id.md))

1. **Generated ID**: `curl -i -H 'X-API-KEY: change-me' localhost:8080/api/v1/continents`
   → response has `X-Correlation-ID` (UUID); the console log lines for the request show the same value.
2. **Supplied ID**: add `-H 'X-Correlation-ID: abc-123'` → response and logs show `abc-123`.
3. **Invalid ID**: send `X-Correlation-ID: bad id!` or a 65-char value → a new UUID is returned; status unaffected.
4. **Validation error**: `POST /api/v1/continents` with a blank name → 400 body contains `correlationId` equal to the header.
5. **Unauthorized**: omit `X-API-KEY` → 401 with header and JSON body containing `correlationId`.
6. **No leakage**: run two requests in sequence; logs of the second never show the first ID. Startup log lines show an empty `[]`.
