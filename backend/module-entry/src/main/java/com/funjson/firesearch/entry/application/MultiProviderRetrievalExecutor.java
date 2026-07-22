package com.funjson.firesearch.entry.application;

import com.funjson.firesearch.entry.domain.RetrievalRun;
import com.funjson.firesearch.entry.domain.RetrievalStatus;
import com.funjson.firesearch.orchestration.DerivedQuery;
import com.funjson.firesearch.orchestration.DeterministicQueryPlanner;
import com.funjson.firesearch.provider.ProviderSearchCommand;
import com.funjson.firesearch.provider.ProviderSearchResult;
import com.funjson.firesearch.provider.SearchProvider;
import com.funjson.firesearch.ranking.ReciprocalRankFusion;
import com.funjson.firesearch.ranking.StandardSearchHit;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class MultiProviderRetrievalExecutor implements RetrievalExecutor {
    private final List<SearchProvider> providers;
    private final DeterministicQueryPlanner queryPlanner;
    private final ReciprocalRankFusion fusion;
    private final SearchExecutionStore executionStore;
    private final Clock clock;

    public MultiProviderRetrievalExecutor(List<SearchProvider> providers,
                                          DeterministicQueryPlanner queryPlanner,
                                          ReciprocalRankFusion fusion,
                                          SearchExecutionStore executionStore,
                                          Clock clock) {
        this.providers = List.copyOf(providers);
        this.queryPlanner = queryPlanner;
        this.fusion = fusion;
        this.executionStore = executionStore;
        this.clock = clock;
    }

    @Override
    public ExecutionOutcome execute(RetrievalRun run, RunRequestSnapshot request) {
        int allowedCalls = Math.min(run.budget().maxProviderCalls(), providers.size());
        List<QueryExecutionRecord> executions = new ArrayList<>();
        List<ProviderSearchResult> results = new ArrayList<>();
        int failures = 0;

        for (int index = 0; index < allowedCalls; index++) {
            SearchProvider provider = providers.get(index);
            DerivedQuery query = queryPlanner.plan(run.id(), request.query(), request.queryMode(),
                    provider.profile().providerKey(), index + 1);
            Instant started = clock.instant();
            ProviderSearchResult result = provider.search(new ProviderSearchCommand(
                    run.id(), query.id(), query.text(),
                    Math.min(provider.profile().maxResults(), 10),
                    started.plusMillis(run.budget().maxDurationMs())));
            Instant ended = clock.instant();
            executions.add(new QueryExecutionRecord(query, new ProviderInvocationRecord(
                    UUID.randomUUID(), run.id(), query.id(), result.providerKey(), result.providerVersion(),
                    result.status(), started, ended, result.hits().size(), result.errorCode())));
            results.add(result);
            if (!"success".equals(result.status())) {
                failures++;
            }
        }

        List<StandardSearchHit> hits = fusion.fuse(run.id(), results);
        executionStore.save(new SearchExecutionRecord(executions, hits, executions.size()));

        if (hits.isEmpty() && failures > 0) {
            return new ExecutionOutcome(RetrievalStatus.FAILED, "all_providers_failed", executions.size(), hits);
        }
        if (failures > 0) {
            return new ExecutionOutcome(RetrievalStatus.DEGRADED, "provider_fallback_completed",
                    executions.size(), hits);
        }
        return new ExecutionOutcome(RetrievalStatus.SUCCESS, "search_completed", executions.size(), hits);
    }
}
