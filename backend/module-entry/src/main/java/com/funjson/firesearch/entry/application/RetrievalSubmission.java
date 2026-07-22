package com.funjson.firesearch.entry.application;

import com.funjson.firesearch.entry.domain.RetrievalRun;
import com.funjson.firesearch.ranking.StandardSearchHit;

import java.util.List;

public record RetrievalSubmission(RetrievalRun run, List<StandardSearchHit> hits, int providerCallsConsumed) {
    public RetrievalSubmission {
        hits = hits == null ? List.of() : List.copyOf(hits);
        if (providerCallsConsumed < 0) {
            throw new IllegalArgumentException("providerCallsConsumed cannot be negative");
        }
    }
}
