package com.taskgo.taskservice.infrastructure.rest.exception;

import com.taskgo.taskservice.domain.exception.TaskNotFoundException;
import com.taskgo.taskservice.domain.exception.ConcurrencyConflictException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.http.ProblemDetail;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.WebRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.validation.FieldError;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    @SuppressWarnings("null")
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status,
                "Validation failed for one or more fields");
        problemDetail.setTitle("Validation Error");
        problemDetail.setType(URI.create("https://api.taskgo.com/errors/validation-error"));
        problemDetail.setProperty("errors", errors);
        problemDetail.setProperty("timestamp", Instant.now());

        return new ResponseEntity<>(problemDetail, status);
    }

    @ExceptionHandler(TaskNotFoundException.class)
    @SuppressWarnings("null")
    public ProblemDetail handleTaskNotFoundException(TaskNotFoundException ex) {
        String detail = ex.getMessage() != null ? ex.getMessage() : "Task not found";
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, detail);
        problemDetail.setTitle("Task Not Found");
        problemDetail.setType(URI.create("https://api.taskgo.com/errors/task-not-found"));
        problemDetail.setProperty("timestamp", Instant.now());
        return problemDetail;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @SuppressWarnings("null")
    public ProblemDetail handleIllegalArgumentException(IllegalArgumentException ex) {
        String detail = ex.getMessage() != null ? ex.getMessage() : "Invalid argument provided";
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        problemDetail.setTitle("Invalid Argument");
        problemDetail.setProperty("timestamp", Instant.now());
        return problemDetail;
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    @SuppressWarnings("null")
    public ProblemDetail handleOptimisticLockingFailureException(ObjectOptimisticLockingFailureException ex) {
        return createConcurrencyProblemDetail("The task was updated by another user. Please refresh and try again.");
    }

    @ExceptionHandler(ConcurrencyConflictException.class)
    @SuppressWarnings("null")
    public ProblemDetail handleConcurrencyConflictException(ConcurrencyConflictException ex) {
        return createConcurrencyProblemDetail(ex.getMessage());
    }

    @SuppressWarnings("null")
    private ProblemDetail createConcurrencyProblemDetail(String detail) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, detail);
        problemDetail.setTitle("Concurrent Update Conflict");
        problemDetail.setType(URI.create("https://api.taskgo.com/errors/concurrent-update"));
        problemDetail.setProperty("timestamp", Instant.now());
        return problemDetail;
    }

    @ExceptionHandler(Exception.class)
    @SuppressWarnings("null")
    public ProblemDetail handleGlobalException(Exception ex) {
        String detail = ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred";
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, detail);
        problemDetail.setTitle("Internal Server Error");
        problemDetail.setProperty("timestamp", Instant.now());
        return problemDetail;
    }
}
