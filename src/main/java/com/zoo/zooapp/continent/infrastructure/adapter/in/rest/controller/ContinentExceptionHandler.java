package com.zoo.zooapp.continent.infrastructure.adapter.in.rest.controller;

import com.zoo.zooapp.continent.domain.exception.ContinentHasCountriesException;
import com.zoo.zooapp.continent.domain.exception.ContinentNotFoundException;
import com.zoo.zooapp.continent.domain.exception.DuplicateContinentException;
import com.zoo.zooapp.continent.domain.exception.InvalidContinentException;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(assignableTypes = ContinentController.class)
public class ContinentExceptionHandler {

    @ExceptionHandler(InvalidContinentException.class)
    ProblemDetail invalid(InvalidContinentException e) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid continent", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail validation(MethodArgumentNotValidException e) {
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "Invalid request", "Request validation failed");
        pd.setProperty("errors", e.getBindingResult().getFieldErrors().stream()
                .map(f -> Map.of("field", f.getField(),
                        "message", String.valueOf(f.getDefaultMessage())))
                .toList());
        return pd;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ProblemDetail malformedId(MethodArgumentTypeMismatchException e) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid identifier", "Malformed continent id: " + e.getValue());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail unreadable(HttpMessageNotReadableException e) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid request", "Request body is missing or malformed");
    }

    @ExceptionHandler(ContinentNotFoundException.class)
    ProblemDetail notFound(ContinentNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "Continent not found", e.getMessage());
    }

    @ExceptionHandler(DuplicateContinentException.class)
    ProblemDetail duplicate(DuplicateContinentException e) {
        return problem(HttpStatus.CONFLICT, "Duplicate continent", e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail integrity(DataIntegrityViolationException e) {
        if (e.getMessage() != null && e.getMessage().toLowerCase().contains("uq_continent_name")) {
            return problem(HttpStatus.CONFLICT, "Duplicate continent", "A continent with this name already exists");
        }
        return problem(HttpStatus.CONFLICT, "Data conflict", "The request conflicts with existing data");
    }

    @ExceptionHandler(ContinentHasCountriesException.class)
    ProblemDetail hasCountries(ContinentHasCountriesException e) {
        return problem(HttpStatus.CONFLICT, "Continent in use", e.getMessage());
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        return pd;
    }
}
