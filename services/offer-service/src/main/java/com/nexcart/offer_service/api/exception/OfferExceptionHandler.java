package com.nexcart.offer_service.api.exception;

import com.nexcart.offer_service.domain.exception.DependencyUnavailableException;
import com.nexcart.offer_service.domain.exception.OfferNotAllowedException;
import com.nexcart.offer_service.domain.exception.OfferNotFoundException;
import com.nexcart.offer_service.domain.exception.OfferStateException;
import com.nexcart.offer_service.domain.exception.StaleOfferException;
import com.nexcart.offer_service.generated.model.ApiError;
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

/** One error format for the whole API. Never exposes SQL, stack traces or internal addresses. */
@RestControllerAdvice
public class OfferExceptionHandler {

    @ExceptionHandler(OfferNotFoundException.class)
    public ResponseEntity<ApiError> notFound(OfferNotFoundException exception) {
        return error(HttpStatus.NOT_FOUND, "OFFER_NOT_FOUND", exception.getMessage());
    }

    @ExceptionHandler(OfferStateException.class)
    public ResponseEntity<ApiError> state(OfferStateException exception) {
        return error(HttpStatus.CONFLICT, "STATE_CONFLICT", exception.getMessage());
    }

    @ExceptionHandler(OfferNotAllowedException.class)
    public ResponseEntity<ApiError> notAllowed(OfferNotAllowedException exception) {
        return error(HttpStatus.UNPROCESSABLE_CONTENT, "OFFER_NOT_ALLOWED", exception.getMessage());
    }

    @ExceptionHandler({StaleOfferException.class, OptimisticLockingFailureException.class})
    public ResponseEntity<ApiError> stale(RuntimeException exception) {
        return error(HttpStatus.PRECONDITION_FAILED, "OFFER_CHANGED",
                "The offer was changed since you read it. Reload it and try again.");
    }

    @ExceptionHandler(DependencyUnavailableException.class)
    public ResponseEntity<ApiError> unavailable(DependencyUnavailableException exception) {
        return error(HttpStatus.SERVICE_UNAVAILABLE, "DEPENDENCY_UNAVAILABLE",
                exception.getMessage() + ". Nothing was changed; try again.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> dataConflict(DataIntegrityViolationException exception) {
        return error(HttpStatus.CONFLICT, "DATA_CONSTRAINT_VIOLATION", "The request conflicts with existing data");
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ApiError> missingHeader(MissingRequestHeaderException exception) {
        if (HttpHeaders.IF_MATCH.equalsIgnoreCase(exception.getHeaderName())) {
            return error(HttpStatus.PRECONDITION_REQUIRED, "IF_MATCH_REQUIRED",
                    "Send If-Match with the ETag of the offer you last read");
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
