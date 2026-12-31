package com.nexcart.seller_service.api.exception;

import com.nexcart.seller_service.domain.exception.SellerIncompleteException;
import com.nexcart.seller_service.domain.exception.SellerNotFoundException;
import com.nexcart.seller_service.domain.exception.SellerStateException;
import com.nexcart.seller_service.domain.exception.StaleSellerException;
import com.nexcart.seller_service.generated.model.ApiError;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/** One error format for the whole API. Never exposes SQL, stack traces or contact details. */
@RestControllerAdvice
public class SellerExceptionHandler {

    @ExceptionHandler(SellerNotFoundException.class)
    public ResponseEntity<ApiError> notFound(SellerNotFoundException exception) {
        return error(HttpStatus.NOT_FOUND, "SELLER_NOT_FOUND", exception.getMessage());
    }

    @ExceptionHandler(SellerStateException.class)
    public ResponseEntity<ApiError> state(SellerStateException exception) {
        return error(HttpStatus.CONFLICT, "STATE_CONFLICT", exception.getMessage());
    }

    @ExceptionHandler(SellerIncompleteException.class)
    public ResponseEntity<ApiError> incomplete(SellerIncompleteException exception) {
        return error(HttpStatus.UNPROCESSABLE_CONTENT, "SELLER_INCOMPLETE", exception.getMessage());
    }

    @ExceptionHandler({StaleSellerException.class, OptimisticLockingFailureException.class})
    public ResponseEntity<ApiError> stale(RuntimeException exception) {
        return error(HttpStatus.PRECONDITION_FAILED, "SELLER_CHANGED",
                "The seller was changed since you read it. Reload it and try again.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> dataConflict(DataIntegrityViolationException exception) {
        return error(HttpStatus.CONFLICT, "DATA_CONSTRAINT_VIOLATION", "The request conflicts with existing data");
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ApiError> missingHeader(MissingRequestHeaderException exception) {
        if (HttpHeaders.IF_MATCH.equalsIgnoreCase(exception.getHeaderName())) {
            return error(HttpStatus.PRECONDITION_REQUIRED, "IF_MATCH_REQUIRED",
                    "Send If-Match with the ETag of the seller you last read");
        }
        return error(HttpStatus.BAD_REQUEST, "MALFORMED_REQUEST", exception.getHeaderName() + " is required");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> invalidBody(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(field -> field.getField() + ": " + field.getDefaultMessage())
                .orElse("Invalid request body");
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", message);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> invalid(IllegalArgumentException exception) {
        return error(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", exception.getMessage());
    }

    @ExceptionHandler({ConstraintViolationException.class, HandlerMethodValidationException.class,
            HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiError> malformed(Exception exception) {
        return error(HttpStatus.BAD_REQUEST, "MALFORMED_REQUEST",
                "A request body, header or parameter is missing or invalid");
    }

    private static ResponseEntity<ApiError> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status)
                .body(new ApiError(code, message, OffsetDateTime.now(ZoneOffset.UTC)));
    }
}
