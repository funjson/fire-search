package com.funjson.firesearch.entry.application;

import java.util.UUID;

public record RunRequestSnapshot(
        UUID runId,
        String query,
        String queryFingerprint,
        String queryMode,
        long maxDurationMs,
        int maxProviderCalls
) {
}
