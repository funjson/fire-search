package com.funjson.firesearch.ranking;

import com.funjson.firesearch.provider.ProviderRawHit;
import com.funjson.firesearch.provider.ProviderSearchResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReciprocalRankFusionTest {
    @Test
    void ranksCrossProviderMatchesAboveSingleSourceCandidates() {
        var first = new ProviderSearchResult("a", "v1", "success", List.of(
                hit("shared", "https://example.com/shared", 2, 0.01),
                hit("only-a", "https://example.com/a", 1, 999.0)), null);
        var second = new ProviderSearchResult("b", "v1", "success", List.of(
                hit("shared", "https://example.com/shared?utm_source=b", 1, 0.01),
                hit("only-b", "https://example.com/b", 2, 999.0)), null);

        var fused = new ReciprocalRankFusion().fuse(UUID.randomUUID(), List.of(first, second));

        assertEquals("https://example.com/shared", fused.getFirst().url());
        assertEquals(2, fused.getFirst().sources().size());
        assertTrue(fused.getFirst().rankingReasons().contains("multi_source_match"));
    }

    private ProviderRawHit hit(String title, String url, int rank, double score) {
        return new ProviderRawHit(title, url, "snippet", null, "en", rank, score);
    }
}
