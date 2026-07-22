package com.funjson.firesearch.api.error;

import com.funjson.firesearch.api.security.UnauthorizedApiKeyException;
import com.funjson.firesearch.entry.application.IdempotencyConflictException;
import com.funjson.firesearch.entry.application.RunNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.UUID;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(UnauthorizedApiKeyException.class)
    ResponseEntity<ApiErrorResponse> unauthorized(UnauthorizedApiKeyException failure) {
        return error(HttpStatus.UNAUTHORIZED, "unauthorized", failure.getMessage(), false, List.of());
    }

    @ExceptionHandler(IdempotencyConflictException.class)
    ResponseEntity<ApiErrorResponse> idempotencyConflict(IdempotencyConflictException failure) {
        return error(HttpStatus.CONFLICT, "idempotency_conflict", failure.getMessage(), false, List.of());
    }

    @ExceptionHandler(RunNotFoundException.class)
    ResponseEntity<ApiErrorResponse> notFound(RunNotFoundException failure) {
        return error(HttpStatus.NOT_FOUND, "not_found", failure.getMessage(), false, List.of());
    }

    @ExceptionHandler(IllegalStateException.class)
    ResponseEntity<ApiErrorResponse> conflict(IllegalStateException failure) {
        return error(HttpStatus.CONFLICT, "conflict", failure.getMessage(), false, List.of());
    }

    @ExceptionHandler({IllegalArgumentException.class})
    ResponseEntity<ApiErrorResponse> invalid(IllegalArgumentException failure) {
        return error(HttpStatus.BAD_REQUEST, "invalid_request", failure.getMessage(), false, List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiErrorResponse> validation(MethodArgumentNotValidException failure) {
        List<ApiErrorResponse.FieldError> fields = failure.getBindingResult().getFieldErrors().stream()
                .map(error -> new ApiErrorResponse.FieldError(error.getField(), error.getDefaultMessage()))
                .toList();
        return error(HttpStatus.BAD_REQUEST, "invalid_request", "Request validation failed", false, fields);
    }

    private ResponseEntity<ApiErrorResponse> error(
            HttpStatus status,
            String code,
            String message,
            boolean retryable,
            List<ApiErrorResponse.FieldError> fields
    ) {
        return ResponseEntity.status(status)
                .body(new ApiErrorResponse(UUID.randomUUID(), code, message, retryable, fields));
    }
}
