package com.zooapp.shared.infrastructure.web;

import jakarta.validation.ConstraintViolationException;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Maps common errors (400, 401, 403, 404, 405, 415, 500, ...) to RFC 9457 {@link ProblemDetail} bodies
 * ({@code application/problem+json}). The correlation id is only in the response header.
 *
 * <p>Note: 401/403 raised by the Spring Security filter chain (before reaching a controller) are
 * handled by {@code SecurityErrorHandler}; only those thrown from within controllers/services are seen here.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    /** Covers every standard Spring MVC exception (404, 405, 400, 415, ResponseStatusException, ...). */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode statusCode, WebRequest request) {
        if (statusCode.is5xxServerError()) {
            log.error("Server error: {}", ex.getMessage(), ex);
        }
        return super.handleExceptionInternal(ex, body, headers, statusCode, request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        List<ProblemDetails.FieldViolation> violations = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> new ProblemDetails.FieldViolation(f.getField(), f.getDefaultMessage()))
                .toList();
        return handleExceptionInternal(ex, ProblemDetails.of(status, "Validation failed", violations),
                headers, status, request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        List<ProblemDetails.FieldViolation> violations = ex.getConstraintViolations().stream()
                .map(v -> new ProblemDetails.FieldViolation(v.getPropertyPath().toString(), v.getMessage()))
                .toList();
        return ProblemDetails.of(HttpStatus.BAD_REQUEST, "Validation failed", violations);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthentication(AuthenticationException ex) {
        return ProblemDetails.of(HttpStatus.UNAUTHORIZED, "Authentication required");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex) {
        return ProblemDetails.of(HttpStatus.FORBIDDEN, "Access denied");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unhandled exception", ex);
        return ProblemDetails.of(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error");
    }
}
