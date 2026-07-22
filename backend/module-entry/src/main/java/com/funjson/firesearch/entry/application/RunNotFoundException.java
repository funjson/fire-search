package com.funjson.firesearch.entry.application;

public final class RunNotFoundException extends RuntimeException {
    public RunNotFoundException() {
        super("Retrieval run was not found");
    }
}
