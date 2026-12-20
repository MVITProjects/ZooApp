package com.zooapp.shared.infrastructure.web;

/** Standard envelope for successful responses (errors use RFC 9457 ProblemDetail): outcome flag, HTTP status code and the payload. */
public record ApiResponse<T>(boolean success, int status, T data) {
}
