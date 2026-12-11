# Research: Correlation ID

## R1: Where to resolve the ID
- **Decision**: A `OncePerRequestFilter` registered as a `@Component` with `@Order(Ordered.HIGHEST_PRECEDENCE)`.
- **Rationale**: Runs before Spring Security's filter chain, so requests rejected with 401 are still tagged (spec edge case). It is the only layer that sees every request.
- **Alternatives**: `HandlerInterceptor` (never runs for security rejections); filter inside the security chain (misses rejections before it).

## R2: Carrying the ID into logs
- **Decision**: SLF4J MDC key `correlationId`, set at request start and removed in a `finally` block. Log pattern via Boot's `logging.pattern.correlation: "[%X{correlationId:-}] "`.
- **Rationale**: Built in, no dependency. `finally` removal guarantees no leakage between requests on reused threads (FR-007). Outside a request the placeholder prints empty.
- **Alternatives**: `ThreadLocal` holder (reinvents MDC); Micrometer tracing (heavy, different semantics).

## R3: ID format and validation
- **Decision**: Accept a supplied value only if it matches `^[A-Za-z0-9_-]{1,64}$`; otherwise discard and generate `UUID.randomUUID()`. Use the first header value when several are sent.
- **Rationale**: The strict allowlist blocks log injection (CR/LF) and bounds size. UUIDs satisfy the uniqueness requirement (FR-008).
- **Alternatives**: Reject the request with 400 (spec says process normally); ULIDs (no benefit here).

## R4: Header name
- **Decision**: `X-Correlation-ID` for request and response (spec assumption). MDC key `correlationId`.

## R5: ID in error bodies
- **Decision**: A `ResponseBodyAdvice<ProblemDetail>` adds `correlationId` from MDC to every `ProblemDetail` response. This covers current and future `@RestControllerAdvice` handlers (`GlobalExceptionHandler`, `ContinentExceptionHandler`) without editing each one.
- **Rationale**: One place; features cannot forget it.
- **Alternatives**: Edit every handler (error-prone); custom error DTO (breaks existing ProblemDetail contract).

## R6: 401 responses
- **Decision**: Replace `HttpStatusEntryPoint(UNAUTHORIZED)` with an entry point that writes a `ProblemDetail` JSON 401 including `correlationId`. The header is already set by the filter.
- **Rationale**: The advice does not run for security-chain rejections, and FR-006 requires the ID in every error body. This changes the 401 body from empty to JSON; status code is unchanged.

## R7: Response header timing
- **Decision**: Set the response header before calling the rest of the chain, so it is present even if the response is committed early or an exception propagates.
