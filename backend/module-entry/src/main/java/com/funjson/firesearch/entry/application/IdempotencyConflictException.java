package com.funjson.firesearch.entry.application;

public final class IdempotencyConflictException extends RuntimeException {
    public IdempotencyConflictException() {
        super("Idempotency key was already used with a different request");
    }
}
