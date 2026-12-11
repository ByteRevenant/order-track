package com.ordertrack.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

/**
 * Central place that turns our custom exceptions into clean HTTP error
 * bodies instead of a 500 with a stack trace. Add a new @ExceptionHandler
 * here whenever your module introduces a new custom exception type.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(OrderAlreadyAssignedException.class)
    public ResponseEntity<Map<String, Object>> handleAlreadyAssigned(OrderAlreadyAssignedException ex) {
        return error(HttpStatus.CONFLICT, "ORDER_ALREADY_ASSIGNED", ex.getMessage());
    }

    @ExceptionHandler(InvalidOrderStateException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidState(InvalidOrderStateException ex) {
        return error(HttpStatus.BAD_REQUEST, "INVALID_ORDER_STATE", ex.getMessage());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "NOT_FOUND", ex.getMessage());
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(Map.of(
                "timestamp", Instant.now().toString(),
                "error", code,
                "message", message
        ));
    }
}
