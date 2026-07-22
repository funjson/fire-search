package com.funjson.firesearch.api.error;

import java.util.List;
import java.util.UUID;

public record ApiErrorResponse(
        UUID requestId,
        String code,
        String message,
        boolean retryable,
        List<FieldError> fieldErrors
) {
    public record FieldError(String field, String message) {
    }
}
