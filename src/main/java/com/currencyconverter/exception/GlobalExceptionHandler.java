package com.currencyconverter.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Global exception handler for the REST API.
 * Uses @RestControllerAdvice so exceptions thrown in controllers or services
 * are intercepted in one place and returned as structured JSON instead of raw stack traces.
 */
@RestControllerAdvice // Applies @ExceptionHandler methods across all @RestController classes
public class GlobalExceptionHandler {

    // SLF4J logger to record validation failures and invalid input errors
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles request body validation failures triggered by @Valid on ConversionRequest.
     * For example, when a currency code is blank or amount is null, zero, or negative.
     *
     * @param ex exception containing all field-level constraint violations
     * @return HTTP 400 Bad Request with a map of offending field names and messages
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(MethodArgumentNotValidException ex) {
        // LinkedHashMap preserves the order in which field errors are collected
        Map<String, String> fieldErrors = new LinkedHashMap<>();

        // Pull each invalid field name and its validation message (e.g., "amount": "Amount must be greater than zero")
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> fieldErrors.put(error.getField(), error.getDefaultMessage()));

        log.warn("Request validation failed: {}", fieldErrors);

        // Build a clear, consistent JSON error payload
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Validation Failed");
        body.put("details", fieldErrors);

        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Handles IllegalArgumentException thrown by services (such as blank/null currency codes
     * or unsupported currency pairs from ExchangeRateService).
     *
     * @param ex exception describing why the input or currency pair was invalid
     * @return HTTP 400 Bad Request with the exception message in JSON
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Bad request error: {}", ex.getMessage());

        // Build a structured 400 Bad Request JSON response
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Bad Request");
        body.put("message", ex.getMessage());

        return ResponseEntity.badRequest().body(body);
    }
}
