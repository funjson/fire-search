package com.funjson.firesearch.provider;

import java.util.List;

public record ProviderSearchResult(String providerKey, String providerVersion, String status,
                                   List<ProviderRawHit> hits, String errorCode) {
    public ProviderSearchResult {
        hits = hits == null ? List.of() : List.copyOf(hits);
    }
}
