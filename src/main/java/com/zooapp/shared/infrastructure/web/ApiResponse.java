package com.zooapp.shared.infrastructure.web;

/** Standard response envelope: outcome flag, HTTP status code and the payload (or {@link ApiError}). */
public record ApiResponse<T>(boolean success, int status, T data) {
}
