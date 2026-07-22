package com.funjson.firesearch.api.retrieval;

import com.funjson.firesearch.entry.application.RetrievalSubmission;
import com.funjson.firesearch.entry.domain.RetrievalStatus;
import com.funjson.firesearch.ranking.StandardSearchHit;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record RetrievalRunResponse(
        UUID requestId,
        UUID runId,
        RetrievalStatus status,
        String stopReason,
        List<HitResponse> results,
        Usage usage,
        Instant createdAt,
        Instant updatedAt,
        Map<String, String> links
) {
    public static RetrievalRunResponse from(RetrievalSubmission submission) {
        var run = submission.run();
        return new RetrievalRunResponse(
                UUID.randomUUID(),
                run.id(),
                run.status(),
                run.stopReason(),
                submission.hits().stream().map(HitResponse::from).toList(),
                new Usage(submission.providerCallsConsumed(),
                        run.budget().maxProviderCalls(), run.budget().maxDurationMs()),
                run.createdAt(),
                run.updatedAt(),
                Map.of("run", "/v1/retrieval-runs/" + run.id()));
    }

    public record Usage(int providerCallsConsumed, int providerCallsLimit, long durationLimitMs) {
    }

    public record HitResponse(UUID hitId, String title, String url, String snippet, Instant publishedAt,
                              String language, int rank, List<SourceResponse> sourceProviders,
                              List<String> rankingReasons) {
        static HitResponse from(StandardSearchHit hit) {
            return new HitResponse(hit.id(), hit.title(), hit.url(), hit.snippet(), hit.publishedAt(),
                    hit.language(), hit.rank(), hit.sources().stream()
                    .map(source -> new SourceResponse(source.providerKey(), source.providerVersion(),
                            source.providerRank())).toList(), hit.rankingReasons());
        }
    }

    public record SourceResponse(String provider, String version, int providerRank) {
    }
}
