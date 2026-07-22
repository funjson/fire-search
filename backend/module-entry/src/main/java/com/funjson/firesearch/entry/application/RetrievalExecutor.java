package com.funjson.firesearch.entry.application;

import com.funjson.firesearch.entry.domain.RetrievalRun;

public interface RetrievalExecutor {
    ExecutionOutcome execute(RetrievalRun run, RunRequestSnapshot request);
}
