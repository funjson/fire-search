package com.funjson.firesearch.entry.domain;

public record BudgetEnvelope(long maxDurationMs, int maxProviderCalls) {
    public BudgetEnvelope {
        if (maxDurationMs < 0 || maxProviderCalls < 0) {
            throw new IllegalArgumentException("Budget values cannot be negative");
        }
    }

    public BudgetEnvelope restrictTo(long policyDurationMs, int policyProviderCalls) {
        return new BudgetEnvelope(
                Math.min(maxDurationMs, policyDurationMs),
                Math.min(maxProviderCalls, policyProviderCalls));
    }
}
