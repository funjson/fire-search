package com.funjson.firesearch.provider.fake;

import com.funjson.firesearch.provider.ProviderProfile;
import com.funjson.firesearch.provider.ProviderRawHit;
import com.funjson.firesearch.provider.ProviderSearchCommand;
import com.funjson.firesearch.provider.ProviderSearchResult;
import com.funjson.firesearch.provider.SearchProvider;

import java.time.Instant;
import java.util.List;
import java.util.Set;

public final class SecondaryFakeSearchProvider implements SearchProvider {
    private static final ProviderProfile PROFILE = new ProviderProfile(
            "fake-search-secondary", "v1", Set.of("zh", "en"), true, true, 10);

    @Override
    public ProviderProfile profile() {
        return PROFILE;
    }

    @Override
    public ProviderSearchResult search(ProviderSearchCommand command) {
        return new ProviderSearchResult(PROFILE.providerKey(), PROFILE.version(), "success", List.of(
                new ProviderRawHit("Evidence-first Web Search",
                        "https://example.com/research/evidence-first?utm_medium=secondary",
                        "The shared result from the secondary provider.",
                        Instant.parse("2026-07-02T00:00:00Z"), "en", 1, 42.0),
                new ProviderRawHit("Multi-provider Retrieval",
                        "https://example.org/research/multi-provider",
                        "A secondary-only result for query: " + command.query(),
                        Instant.parse("2026-07-03T00:00:00Z"), "en", 2, 0.01)
        ), null);
    }
}
