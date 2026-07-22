package com.funjson.firesearch.ranking;

import com.funjson.firesearch.provider.ProviderRawHit;
import com.funjson.firesearch.provider.ProviderSearchResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class SingleProviderCandidateNormalizer {
    public List<StandardSearchHit> normalize(UUID runId, ProviderSearchResult result) {
        Map<String, MutableHit> byUrl = new LinkedHashMap<>();
        result.hits().stream()
                .sorted(Comparator.comparingInt(ProviderRawHit::providerRank))
                .forEach(raw -> {
                    try {
                        String canonical = CanonicalUrl.from(raw.url());
                        byUrl.computeIfAbsent(canonical, ignored -> new MutableHit(raw, canonical))
                                .sources.add(new SearchHitSource(result.providerKey(), result.providerVersion(),
                                        raw.providerRank(), raw.providerScore()));
                    } catch (IllegalArgumentException ignored) {
                        // A malformed provider result is isolated from the standard candidate set.
                    }
                });

        List<StandardSearchHit> normalized = new ArrayList<>();
        int rank = 1;
        for (MutableHit hit : byUrl.values()) {
            List<String> reasons = hit.sources.size() > 1
                    ? List.of("provider_rank", "canonical_url_deduplicated")
                    : List.of("provider_rank");
            normalized.add(new StandardSearchHit(UUID.randomUUID(), runId, hit.raw.title(), hit.url,
                    hit.raw.snippet(), hit.raw.publishedAt(), hit.raw.language(), rank++, hit.sources, reasons));
        }
        return List.copyOf(normalized);
    }

    private static final class MutableHit {
        private final ProviderRawHit raw;
        private final String url;
        private final List<SearchHitSource> sources = new ArrayList<>();

        private MutableHit(ProviderRawHit raw, String url) {
            this.raw = raw;
            this.url = url;
        }
    }
}
