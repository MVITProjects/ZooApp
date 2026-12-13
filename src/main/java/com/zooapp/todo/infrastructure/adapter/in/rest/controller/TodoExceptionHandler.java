package com.zooapp.todo.infrastructure.adapter.in.rest.controller;

import com.zooapp.todo.domain.exception.InvalidTodoNameException;
import com.zooapp.todo.domain.exception.TodoNotFoundException;
import com.zooapp.shared.infrastructure.web.ApiError;
import com.zooapp.shared.infrastructure.web.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = TodoController.class)
public class TodoExceptionHandler {

    @ExceptionHandler(TodoNotFoundException.class)
    public ResponseEntity<ApiResponse<ApiError>> handleNotFound(TodoNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request, List.of());
    }

    @ExceptionHandler(InvalidTodoNameException.class)
    public ResponseEntity<ApiResponse<ApiError>> handleInvalidName(InvalidTodoNameException ex,
                                                                   HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request,
                List.of(new ApiError.FieldViolation("name", ex.getMessage())));
    }

    private ResponseEntity<ApiResponse<ApiError>> build(HttpStatus status, String message,
                                                        HttpServletRequest request,
                                                        List<ApiError.FieldViolation> violations) {
        ApiError error = new ApiError(status.getReasonPhrase(), message, request.getRequestURI(), violations);
        return ResponseEntity.status(status).body(new ApiResponse<>(false, status.value(), error));
    }
}
