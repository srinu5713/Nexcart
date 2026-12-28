package com.nexcart.pricing_service.api.controller;

import com.nexcart.pricing_service.domain.exception.DomainConflictException;
import com.nexcart.pricing_service.domain.exception.InvalidDomainStateException;
import com.nexcart.pricing_service.domain.exception.ResourceNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.util.Map;

/** Consistent contract-compatible code/message error bodies; no SQL or stack trace leakage. */
@RestControllerAdvice
public class PricingExceptionHandler {
    private ResponseEntity<Map<String, String>> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(Map.of("code", code, "message", message));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> notFound(ResourceNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler({DomainConflictException.class, InvalidDomainStateException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, String>> conflict(RuntimeException ex) {
        return error(HttpStatus.CONFLICT, "BUSINESS_CONFLICT", ex.getMessage());
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<Map<String, String>> optimisticConflict(ObjectOptimisticLockingFailureException ex) {
        return error(HttpStatus.CONFLICT, "CONCURRENT_MODIFICATION", "Resource was changed by another transaction");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> integrityConflict(DataIntegrityViolationException ex) {
        return error(HttpStatus.CONFLICT, "DATA_CONSTRAINT_VIOLATION", "A uniqueness, relationship, or price validity constraint was violated");
    }

    @ExceptionHandler({IllegalArgumentException.class, ConstraintViolationException.class})
    public ResponseEntity<Map<String, String>> badRequest(RuntimeException ex) {
        return error(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", ex.getMessage() == null ? "Invalid request" : ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> validation(MethodArgumentNotValidException ex) {
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Request body validation failed");
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MissingRequestHeaderException.class,
            MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Map<String, String>> malformed(Exception ex) {
        return error(HttpStatus.BAD_REQUEST, "MALFORMED_REQUEST", "Request body, header, or parameter is missing or invalid");
    }
}
