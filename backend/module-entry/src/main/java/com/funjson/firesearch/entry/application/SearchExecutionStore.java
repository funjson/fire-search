package com.funjson.firesearch.entry.application;

import com.funjson.firesearch.ranking.StandardSearchHit;

import java.util.List;
import java.util.UUID;

public interface SearchExecutionStore {
    void save(SearchExecutionRecord record);
    List<StandardSearchHit> findHits(UUID runId);
    int providerCallsConsumed(UUID runId);
}
