package com.funjson.firesearch.api.security;

import com.funjson.firesearch.policy.AccessScope;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

@Component
public final class AccessScopeResolver {
    private static final UUID TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID PROJECT_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID PRINCIPAL_ID = UUID.fromString("00000000-0000-0000-0000-000000000003");

    private final byte[] expectedKey;

    public AccessScopeResolver(@Value("${fire-search.security.dev-api-key}") String expectedKey) {
        this.expectedKey = expectedKey.getBytes(StandardCharsets.UTF_8);
    }

    public AccessScope resolve(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new UnauthorizedApiKeyException();
        }
        byte[] supplied = authorizationHeader.substring("Bearer ".length()).getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expectedKey, supplied)) {
            throw new UnauthorizedApiKeyException();
        }
        return new AccessScope(TENANT_ID, PROJECT_ID, PRINCIPAL_ID);
    }
}
