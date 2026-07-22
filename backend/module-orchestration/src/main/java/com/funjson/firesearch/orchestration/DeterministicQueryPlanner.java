package com.funjson.firesearch.orchestration;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

public final class DeterministicQueryPlanner {
    public DerivedQuery plan(UUID runId, String originalQuery, String queryMode, String targetProvider) {
        return plan(runId, originalQuery, queryMode, targetProvider, 1);
    }

    public DerivedQuery plan(UUID runId, String originalQuery, String queryMode,
                             String targetProvider, int ordinal) {
        String normalized = originalQuery.strip().replaceAll("\\s+", " ");
        String rewriteType = queryMode.toLowerCase(Locale.ROOT).equals("exact") ? "exact" : "normalize";
        String purpose = rewriteType.equals("exact") ? "preserve_caller_query" : "normalize_whitespace";
        return new DerivedQuery(UUID.randomUUID(), runId, normalized, fingerprint(normalized), rewriteType,
                purpose, targetProvider, 1, ordinal);
    }

    private static String fingerprint(String input) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(input.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
