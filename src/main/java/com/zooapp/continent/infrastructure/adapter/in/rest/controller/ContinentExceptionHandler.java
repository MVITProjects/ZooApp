package com.zooapp.continent.infrastructure.adapter.in.rest.controller;

import com.zooapp.continent.domain.exception.ContinentInUseException;
import com.zooapp.continent.domain.exception.ContinentNotFoundException;
import com.zooapp.continent.domain.exception.DuplicateContinentNameException;
import com.zooapp.continent.domain.exception.InvalidContinentException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ContinentExceptionHandler {

    @ExceptionHandler(ContinentNotFoundException.class)
    ProblemDetail notFound(ContinentNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler({DuplicateContinentNameException.class, ContinentInUseException.class})
    ProblemDetail conflict(RuntimeException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(InvalidContinentException.class)
    ProblemDetail invalid(InvalidContinentException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }
}
