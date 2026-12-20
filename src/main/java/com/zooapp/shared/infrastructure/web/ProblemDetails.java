package com.zooapp.shared.infrastructure.web;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;

/** Builds RFC 9457 {@link ProblemDetail} error bodies; the single error contract of the API. */
public final class ProblemDetails {

    private ProblemDetails() {
    }

    public static ProblemDetail of(HttpStatusCode status, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        HttpStatus known = HttpStatus.resolve(status.value());
        if (known != null) {
            problem.setTitle(known.getReasonPhrase());
        }
        return problem;
    }

    public static ProblemDetail of(HttpStatusCode status, String detail, List<FieldViolation> violations) {
        ProblemDetail problem = of(status, detail);
        if (!violations.isEmpty()) {
            problem.setProperty("violations", violations);
        }
        return problem;
    }

    /** Field-level validation error, exposed under the {@code violations} extension member. */
    public record FieldViolation(String field, String message) {
    }
}
