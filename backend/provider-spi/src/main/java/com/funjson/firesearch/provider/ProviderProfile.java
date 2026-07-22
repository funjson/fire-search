package com.funjson.firesearch.provider;

import java.util.Set;

public record ProviderProfile(String providerKey, String version, Set<String> languages,
                              boolean supportsFreshness, boolean supportsDomainFilter, int maxResults) {
}
