package com.nexcart.catalog_service.api.exception;

import com.nexcart.catalog_service.domain.attribute.AttributeValidationException;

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