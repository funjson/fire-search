package com.funjson.firesearch.policy;

import java.util.Objects;

public record EffectivePolicy(
        String versionId,
        boolean externalAccessAllowed,
        long maxDurationMs,
        int maxProviderCalls,
        String decisionReason
) {
    public EffectivePolicy {
        Objects.requireNonNull(versionId, "versionId");
        Objects.requireNonNull(decisionReason, "decisionReason");
        if (maxDurationMs < 0 || maxProviderCalls < 0) {
            throw new IllegalArgumentException("Policy limits cannot be negative");
        }
    }

    public static EffectivePolicy standard() {
        return new EffectivePolicy("standard-v1", true, 10_000, 10, "policy_allowed");
    }

    public static EffectivePolicy denyExternal() {
        return new EffectivePolicy("deny-external-v1", false, 0, 0, "external_access_denied");
    }
}
