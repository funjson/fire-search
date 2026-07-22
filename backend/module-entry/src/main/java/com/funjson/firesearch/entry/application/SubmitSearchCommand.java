package com.funjson.firesearch.entry.application;

import com.funjson.firesearch.entry.domain.BudgetEnvelope;
import com.funjson.firesearch.entry.domain.QueryMode;
import com.funjson.firesearch.policy.AccessScope;

import java.util.Objects;

public record SubmitSearchCommand(
        AccessScope accessScope,
        String query,
        QueryMode queryMode,
        BudgetEnvelope budget,
        String policyReference,
        String idempotencyKey
) {
    public SubmitSearchCommand {
        Objects.requireNonNull(accessScope, "accessScope");
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("query must not be blank");
        }
        Objects.requireNonNull(queryMode, "queryMode");
        Objects.requireNonNull(budget, "budget");
        query = query.strip();
    }
}
