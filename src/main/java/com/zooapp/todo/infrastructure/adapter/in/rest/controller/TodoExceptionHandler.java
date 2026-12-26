package com.zooapp.todo.infrastructure.adapter.in.rest.controller;

import com.zooapp.shared.infrastructure.web.ProblemDetails;
import com.zooapp.todo.domain.exception.InvalidTodoNameException;
import com.zooapp.todo.domain.exception.TodoNotFoundException;
import java.util.List;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = TodoController.class)
public class TodoExceptionHandler {

    @ExceptionHandler(TodoNotFoundException.class)
    public ProblemDetail handleNotFound(TodoNotFoundException ex) {
        return ProblemDetails.of(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(InvalidTodoNameException.class)
    public ProblemDetail handleInvalidName(InvalidTodoNameException ex) {
        return ProblemDetails.of(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                List.of(new ProblemDetails.FieldViolation("name", ex.getMessage())));
    }
}
