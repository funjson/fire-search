package com.funjson.firesearch.api.security;

public final class UnauthorizedApiKeyException extends RuntimeException {
    public UnauthorizedApiKeyException() {
        super("A valid API bearer key is required");
    }
}
