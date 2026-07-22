package com.funjson.firesearch.ranking;

import com.funjson.firesearch.provider.ProviderRawHit;
import com.funjson.firesearch.provider.ProviderSearchResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SingleProviderCandidateNormalizerTest {
    @Test
    void canonicalizesAndDeduplicatesTrackingVariantsWithoutUsingRawScoreForRanking() {
        var result = new ProviderSearchResult("fake-search", "v1", "success", List.of(
                new ProviderRawHit("A", "HTTPS://Example.com:443/docs/?utm_source=x&b=2&a=1#part", "one", null, "en", 1, 0.1),
                new ProviderRawHit("A duplicate", "https://example.com/docs?a=1&b=2", "two", null, "en", 2, 999.0)
        ), null);

        var hits = new SingleProviderCandidateNormalizer().normalize(UUID.randomUUID(), result);

        assertEquals(1, hits.size());
        assertEquals("https://example.com/docs?a=1&b=2", hits.getFirst().url());
        assertEquals(2, hits.getFirst().sources().size());
        assertEquals(1, hits.getFirst().rank());
    }
}
