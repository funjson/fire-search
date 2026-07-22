package com.funjson.firesearch.orchestration;

import java.util.UUID;

public record DerivedQuery(UUID id, UUID runId, String text, String textFingerprint,
                           String rewriteType, String purpose, String targetProvider,
                           int roundNo, int ordinal) {
}
