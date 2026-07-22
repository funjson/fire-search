package com.funjson.firesearch.provider;

import java.time.Instant;

public record ProviderRawHit(String title, String url, String snippet, Instant publishedAt,
                             String language, int providerRank, Double providerScore) {
}
