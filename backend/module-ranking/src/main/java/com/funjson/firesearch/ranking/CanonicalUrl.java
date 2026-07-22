package com.funjson.firesearch.ranking;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public final class CanonicalUrl {
    private static final Set<String> TRACKING_KEYS = Set.of(
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content",
            "gclid", "fbclid", "ref");

    private CanonicalUrl() {
    }

    public static String from(String rawUrl) {
        try {
            URI input = new URI(rawUrl.strip()).normalize();
            String scheme = input.getScheme() == null ? null : input.getScheme().toLowerCase(Locale.ROOT);
            String host = input.getHost() == null ? null : input.getHost().toLowerCase(Locale.ROOT);
            if (!("http".equals(scheme) || "https".equals(scheme)) || host == null) {
                throw new IllegalArgumentException("Only absolute HTTP(S) URLs are supported");
            }
            int port = input.getPort();
            if (("http".equals(scheme) && port == 80) || ("https".equals(scheme) && port == 443)) {
                port = -1;
            }
            String path = input.getPath();
            if (path == null || path.isBlank()) {
                path = "/";
            } else if (path.length() > 1 && path.endsWith("/")) {
                path = path.substring(0, path.length() - 1);
            }
            String query = canonicalQuery(input.getRawQuery());
            return new URI(scheme, null, host, port, path, query, null).toASCIIString();
        } catch (URISyntaxException failure) {
            throw new IllegalArgumentException("Invalid result URL", failure);
        }
    }

    private static String canonicalQuery(String rawQuery) {
        if (rawQuery == null || rawQuery.isBlank()) {
            return null;
        }
        String normalized = Arrays.stream(rawQuery.split("&"))
                .filter(part -> !part.isBlank())
                .filter(part -> !TRACKING_KEYS.contains(part.split("=", 2)[0].toLowerCase(Locale.ROOT)))
                .sorted()
                .collect(Collectors.joining("&"));
        return normalized.isBlank() ? null : normalized;
    }
}
