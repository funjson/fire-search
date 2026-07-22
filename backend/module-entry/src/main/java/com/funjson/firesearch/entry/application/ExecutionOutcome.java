package com.funjson.firesearch.entry.application;

import com.funjson.firesearch.entry.domain.RetrievalStatus;
import com.funjson.firesearch.ranking.StandardSearchHit;

import java.util.List;

public record ExecutionOutcome(RetrievalStatus status, String reason, int providerCallsConsumed,
                               List<StandardSearchHit> hits) {
    public ExecutionOutcome {
        if (status == null || !status.terminal() || status == RetrievalStatus.REJECTED) {
            throw new IllegalArgumentException("Executor outcome must be a non-rejected terminal status");
        }
        if (providerCallsConsumed < 0) {
            throw new IllegalArgumentException("providerCallsConsumed cannot be negative");
        }
        hits = hits == null ? List.of() : List.copyOf(hits);
    }
}
