package com.funjson.firesearch.ranking;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record StandardSearchHit(UUID id, UUID runId, String title, String url, String snippet,
                                Instant publishedAt, String language, int rank,
                                List<SearchHitSource> sources, List<String> rankingReasons) {
    public StandardSearchHit {
        sources = List.copyOf(sources);
        rankingReasons = List.copyOf(rankingReasons);
    }
}
