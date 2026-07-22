package com.funjson.firesearch.entry.application;

import com.funjson.firesearch.entry.domain.RetrievalRun;

import java.util.Optional;
import java.util.UUID;

public interface RetrievalRunStore {
    Optional<RetrievalRun> findById(UUID projectId, UUID runId);

    Optional<RetrievalRun> findByIdempotencyKey(UUID projectId, String operation, String idempotencyKey);

    void create(RetrievalRun run, RunRequestSnapshot request, RunEvent event);

    void update(RetrievalRun run, RunEvent event);
}
