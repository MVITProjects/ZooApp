package com.zoo.zooapp.continent.infrastructure.adapter.in.rest.controller;

import com.zoo.zooapp.continent.domain.exception.ContinentAlreadyExistsException;
import com.zoo.zooapp.continent.domain.exception.ContinentNotFoundException;
import com.zoo.zooapp.continent.domain.exception.InvalidContinentNameException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

@RestControllerAdvice(assignableTypes = ContinentController.class)
public class ContinentExceptionHandler {

    @ExceptionHandler(ContinentNotFoundException.class)
    public ProblemDetail onContinentMissing(ContinentNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Continent Not Found");
        return problem;
    }

    @ExceptionHandler(ContinentAlreadyExistsException.class)
    public ProblemDetail onDuplicateContinent(ContinentAlreadyExistsException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Continent Already Exists");
        return problem;
    }

    @ExceptionHandler(InvalidContinentNameException.class)
    public ProblemDetail onInvalidContinentName(InvalidContinentNameException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Invalid Continent Name");
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail onPayloadValidationFailure(MethodArgumentNotValidException ex) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        if (detail.isEmpty()) {
            detail = "Invalid continent request payload";
        }
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        problem.setTitle("Invalid Continent Request");
        return problem;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail onMalformedContinentId(MethodArgumentTypeMismatchException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Invalid continent identifier: " + ex.getValue());
        problem.setTitle("Invalid Continent Identifier");
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail onUnreadableContinentPayload(HttpMessageNotReadableException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Malformed or missing continent JSON payload");
        problem.setTitle("Malformed Continent Request");
        return problem;
    }
}
