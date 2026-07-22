package com.funjson.firesearch.ranking;

import com.funjson.firesearch.provider.ProviderRawHit;
import com.funjson.firesearch.provider.ProviderSearchResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ReciprocalRankFusion {
    private final int rankConstant;

    public ReciprocalRankFusion() {
        this(60);
    }

    public ReciprocalRankFusion(int rankConstant) {
        if (rankConstant < 1) {
            throw new IllegalArgumentException("rankConstant must be positive");
        }
        this.rankConstant = rankConstant;
    }

    public List<StandardSearchHit> fuse(UUID runId, List<ProviderSearchResult> providerResults) {
        Map<String, MutableCandidate> candidates = new LinkedHashMap<>();
        providerResults.stream()
                .filter(result -> "success".equals(result.status()))
                .forEach(result -> result.hits().forEach(raw -> add(candidates, result, raw)));

        List<MutableCandidate> ordered = candidates.values().stream()
                .sorted(Comparator.comparingDouble(MutableCandidate::score).reversed()
                        .thenComparing(candidate -> candidate.url))
                .toList();
        List<StandardSearchHit> hits = new ArrayList<>();
        int rank = 1;
        for (MutableCandidate candidate : ordered) {
            Set<String> providers = new HashSet<>();
            candidate.sources.forEach(source -> providers.add(source.providerKey()));
            List<String> reasons = providers.size() > 1
                    ? List.of("rrf_fusion", "multi_source_match")
                    : List.of("rrf_fusion");
            hits.add(new StandardSearchHit(UUID.randomUUID(), runId, candidate.raw.title(), candidate.url,
                    candidate.raw.snippet(), candidate.raw.publishedAt(), candidate.raw.language(), rank++,
                    candidate.sources, reasons));
        }
        return List.copyOf(hits);
    }

    private void add(Map<String, MutableCandidate> candidates,
                     ProviderSearchResult result, ProviderRawHit raw) {
        try {
            String canonical = CanonicalUrl.from(raw.url());
            MutableCandidate candidate = candidates.computeIfAbsent(canonical,
                    ignored -> new MutableCandidate(raw, canonical));
            Integer previousRank = candidate.bestRankByProvider.get(result.providerKey());
            if (previousRank == null) {
                candidate.bestRankByProvider.put(result.providerKey(), raw.providerRank());
                candidate.score += 1.0 / (rankConstant + raw.providerRank());
            } else if (raw.providerRank() < previousRank) {
                candidate.bestRankByProvider.put(result.providerKey(), raw.providerRank());
                candidate.score -= 1.0 / (rankConstant + previousRank);
                candidate.score += 1.0 / (rankConstant + raw.providerRank());
            }
            candidate.sources.add(new SearchHitSource(result.providerKey(), result.providerVersion(),
                    raw.providerRank(), raw.providerScore()));
        } catch (IllegalArgumentException ignored) {
            // Invalid provider URLs are isolated.
        }
    }

    private static final class MutableCandidate {
        private final ProviderRawHit raw;
        private final String url;
        private final List<SearchHitSource> sources = new ArrayList<>();
        private final Map<String, Integer> bestRankByProvider = new LinkedHashMap<>();
        private double score;

        private MutableCandidate(ProviderRawHit raw, String url) {
            this.raw = raw;
            this.url = url;
        }

        private double score() {
            return score;
        }
    }
}
