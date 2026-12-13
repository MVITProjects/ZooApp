package com.zooapp.shared.infrastructure.web;

import jakarta.servlet.http.HttpServletRequest;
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
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Maps common errors (400, 401, 403, 404, 405, 415, 500, ...) to a consistent
 * {@link ApiResponse}&lt;{@link ApiError}&gt; body (success=false). The correlation id is only in the response header.
 *
 * <p>Note: 401/403 raised by the Spring Security filter chain (before reaching a controller) are
 * not seen here; only those thrown from within controllers/services are.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    /** Covers every standard Spring MVC exception (404, 405, 400, 415, ResponseStatusException, ...). */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode statusCode, WebRequest request) {
        String message = body instanceof ProblemDetail pd && pd.getDetail() != null
                ? pd.getDetail()
                : ex.getMessage();
        if (statusCode.is5xxServerError()) {
            log.error("Server error: {}", ex.getMessage(), ex);
        }
        return build(statusCode, message, request, List.of(), headers);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        List<ApiError.FieldViolation> violations = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> new ApiError.FieldViolation(f.getField(), f.getDefaultMessage()))
                .toList();
        return build(status, "Validation failed", request, violations, headers);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException ex, WebRequest request) {
        List<ApiError.FieldViolation> violations = ex.getConstraintViolations().stream()
                .map(v -> new ApiError.FieldViolation(v.getPropertyPath().toString(), v.getMessage()))
                .toList();
        return build(HttpStatus.BAD_REQUEST, "Validation failed", request, violations, new HttpHeaders());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> handleAuthentication(AuthenticationException ex, WebRequest request) {
        return build(HttpStatus.UNAUTHORIZED, "Authentication required", request, List.of(), new HttpHeaders());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> handleAccessDenied(AccessDeniedException ex, WebRequest request) {
        return build(HttpStatus.FORBIDDEN, "Access denied", request, List.of(), new HttpHeaders());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception ex, WebRequest request) {
        log.error("Unhandled exception", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error", request, List.of(), new HttpHeaders());
    }

    private ResponseEntity<Object> build(HttpStatusCode status, String message, WebRequest request,
                                         List<ApiError.FieldViolation> violations, HttpHeaders headers) {
        String reason = status instanceof HttpStatus hs ? hs.getReasonPhrase() : HttpStatus.valueOf(status.value()).getReasonPhrase();
        String path = request instanceof ServletWebRequest swr ? pathOf(swr.getRequest()) : null;
        ApiError error = new ApiError(reason, message, path, violations);
        return ResponseEntity.status(status).headers(headers)
                .body(new ApiResponse<>(false, status.value(), error));
    }

    private static String pathOf(HttpServletRequest request) {
        return request.getRequestURI();
    }
}
