package com.funjson.firesearch.entry.application;

import java.time.Instant;
import java.util.UUID;

public record ProviderInvocationRecord(UUID id, UUID runId, UUID derivedQueryId,
                                       String providerKey, String providerVersion, String status,
                                       Instant startedAt, Instant endedAt, int resultCount,
                                       String errorCode) {
}
