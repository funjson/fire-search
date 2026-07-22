package com.funjson.firesearch.policy;

import java.util.Objects;
import java.util.UUID;

public record AccessScope(UUID tenantId, UUID projectId, UUID principalId) {
    public AccessScope {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(projectId, "projectId");
        Objects.requireNonNull(principalId, "principalId");
    }
}
