package com.funjson.firesearch.entry.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record RetrievalRun(
        UUID id,
        UUID tenantId,
        UUID projectId,
        UUID principalId,
        String operation,
        QueryMode queryMode,
        RetrievalStatus status,
        String policyVersion,
        String stopReason,
        BudgetEnvelope budget,
        String idempotencyKey,
        String requestHash,
        Instant createdAt,
        Instant updatedAt,
        long version
) {
    public RetrievalRun {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(budget, "budget");
    }

    public RetrievalRun transition(RetrievalStatus target, String reason, Instant now) {
        if (status.terminal()) {
            throw new IllegalStateException("Terminal run cannot transition: " + status);
        }
        if (!allowed(status, target)) {
            throw new IllegalStateException("Invalid transition: " + status + " -> " + target);
        }
        return new RetrievalRun(id, tenantId, projectId, principalId, operation, queryMode, target,
                policyVersion, reason, budget, idempotencyKey, requestHash, createdAt, now, version + 1);
    }

    private static boolean allowed(RetrievalStatus from, RetrievalStatus to) {
        return switch (from) {
            case ACCEPTED -> to == RetrievalStatus.RUNNING || to == RetrievalStatus.QUEUED
                    || to == RetrievalStatus.REJECTED || to == RetrievalStatus.PARTIAL
                    || to == RetrievalStatus.CANCELLED;
            case QUEUED -> to == RetrievalStatus.RUNNING || to == RetrievalStatus.CANCELLED;
            case RUNNING -> to.terminal() || to == RetrievalStatus.CANCELLING;
            case CANCELLING -> to == RetrievalStatus.CANCELLED;
            default -> false;
        };
    }
}
