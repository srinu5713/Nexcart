package com.nexcart.catalog_service.api.exception;

import com.nexcart.catalog_service.application.exception.AttributeSetConflictException;
import com.nexcart.catalog_service.domain.attribute.AttributeValidationException;
import com.nexcart.catalog_service.domain.exception.ResourceNotFoundException;
import com.nexcart.catalog_service.domain.product.DuplicateVariantConfigurationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class ProductExceptionHandler {

    @ExceptionHandler(AttributeValidationException.class)
    public ResponseEntity<ErrorResponse> handleAttributeValidation(
            AttributeValidationException exception
    ) {

        return error(
                HttpStatus.BAD_REQUEST,
                "ATTRIBUTE_VALIDATION_FAILED",
                exception.getMessage()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleRequestValidation(
            MethodArgumentNotValidException exception
    ) {

        String message = exception
                .getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error ->
                        error.getField() + ": "
                                + error.getDefaultMessage()
                )
                .orElse("Invalid request");

        return error(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                message
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleInvalidArgument(
            IllegalArgumentException exception
    ) {

        return error(
                HttpStatus.BAD_REQUEST,
                "INVALID_ARGUMENT",
                exception.getMessage()
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleInvalidState(
            IllegalStateException exception
    ) {

        return error(
                HttpStatus.CONFLICT,
                "INVALID_PRODUCT_STATE",
                exception.getMessage()
        );
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            ResourceNotFoundException exception
    ) {
        return error(
                HttpStatus.NOT_FOUND,
                "RESOURCE_NOT_FOUND",
                exception.getMessage()
        );
    }

    @ExceptionHandler(DuplicateVariantConfigurationException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateVariant(
            DuplicateVariantConfigurationException exception
    ) {
        return error(
                HttpStatus.CONFLICT,
                "DUPLICATE_VARIANT_CONFIGURATION",
                exception.getMessage()
        );
    }

    @ExceptionHandler(AttributeSetConflictException.class)
    public ResponseEntity<ErrorResponse> handleAttributeSetConflict(
            AttributeSetConflictException exception
    ) {
        return error(
                HttpStatus.CONFLICT,
                "ATTRIBUTE_SET_CONFLICT",
                exception.getMessage()
        );
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handleConcurrentModification(
            OptimisticLockingFailureException exception
    ) {
        return error(
                HttpStatus.CONFLICT,
                "CONCURRENT_MODIFICATION",
                "The resource was changed by another request. Reload it and try again."
        );
    }

    /** Last line of defence for races the application checks cannot see. Never exposes SQL. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(
            DataIntegrityViolationException exception
    ) {
        return error(
                HttpStatus.CONFLICT,
                "DATA_CONSTRAINT_VIOLATION",
                "The request conflicts with existing data"
        );
    }

    private ResponseEntity<ErrorResponse> error(
            HttpStatus status,
            String code,
            String message
    ) {

        return ResponseEntity
                .status(status)
                .body(new ErrorResponse(
                        code,
                        message,
                        Instant.now()
                ));
    }

    public record ErrorResponse(
            String code,
            String message,
            Instant timestamp
    ) {
    }
}