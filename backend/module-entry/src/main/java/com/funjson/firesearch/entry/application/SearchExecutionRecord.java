package com.funjson.firesearch.entry.application;

import com.funjson.firesearch.ranking.StandardSearchHit;

import java.util.List;

public record SearchExecutionRecord(List<QueryExecutionRecord> queryExecutions,
                                    List<StandardSearchHit> hits, int providerCallsConsumed) {
    public SearchExecutionRecord {
        queryExecutions = List.copyOf(queryExecutions);
        hits = List.copyOf(hits);
        if (providerCallsConsumed != queryExecutions.size()) {
            throw new IllegalArgumentException("Each provider call must have one persisted query execution");
        }
    }
}
