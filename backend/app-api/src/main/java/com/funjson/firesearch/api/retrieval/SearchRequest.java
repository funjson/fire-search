package com.funjson.firesearch.api.retrieval;

import com.funjson.firesearch.entry.domain.QueryMode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SearchRequest(
        @NotBlank String query,
        @NotNull QueryMode queryMode,
        @Valid BudgetRequest budget,
        String policyRef,
        @Min(0) @Max(30_000) Integer waitMs
) {
    public BudgetRequest effectiveBudget() {
        return budget == null ? new BudgetRequest(10_000L, 10) : budget;
    }

    public record BudgetRequest(
            @NotNull @Min(0) @Max(120_000) Long maxDurationMs,
            @NotNull @Min(0) @Max(100) Integer maxProviderCalls
    ) {
    }
}
