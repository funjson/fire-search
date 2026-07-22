package com.funjson.firesearch.entry.domain;

import com.fasterxml.jackson.annotation.JsonValue;

public enum RetrievalStatus {
    ACCEPTED, QUEUED, RUNNING, SUCCESS, PARTIAL, DEGRADED, REJECTED, FAILED, CANCELLING, CANCELLED;

    public boolean terminal() {
        return this == SUCCESS || this == PARTIAL || this == DEGRADED || this == REJECTED
                || this == FAILED || this == CANCELLED;
    }

    @JsonValue
    public String apiValue() {
        return name().toLowerCase();
    }
}
