package com.funjson.firesearch.entry.application;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record RunEvent(
        UUID eventId,
        UUID runId,
        String eventType,
        Instant occurredAt,
        Map<String, Object> redactedPayload
) {
    public static RunEvent status(UUID runId, String eventType, String status, String reason, Instant now) {
        return new RunEvent(UUID.randomUUID(), runId, eventType, now,
                Map.of("status", status, "reason", reason == null ? "" : reason));
    }
}
