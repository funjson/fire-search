package com.funjson.firesearch.provider;

import java.time.Instant;
import java.util.UUID;

public record ProviderSearchCommand(UUID runId, UUID derivedQueryId, String query,
                                    int maxResults, Instant deadline) {
}
