package com.zooapp.shared.infrastructure.web;

import java.util.List;

/** Error payload carried in {@link ApiResponse#data()} for failed requests. */
public record ApiError(String error, String message, String path, List<FieldViolation> violations) {

    public record FieldViolation(String field, String message) {
    }
}
