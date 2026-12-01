package com.apa.assessment.util;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;

import com.apa.assessment.exception.InvalidUrlException;

public final class UrlNormalizer {

    private UrlNormalizer() {
    }

    /**
     * Validates that the input is an absolute http/https URL and returns a canonical form:
     * trimmed, lowercase scheme and host, empty path as "/", fragment dropped.
     */
    public static String normalize(String input) {
        if (input == null || input.isBlank()) {
            throw new InvalidUrlException("URL must not be blank");
        }
        URI uri;
        try {
            uri = new URI(input.trim());
        } catch (URISyntaxException e) {
            throw new InvalidUrlException("URL is not valid");
        }

        String scheme = uri.getScheme() == null ? null : uri.getScheme().toLowerCase(Locale.ROOT);
        if (!"http".equals(scheme) && !"https".equals(scheme)) {
            throw new InvalidUrlException("Only http and https URLs are allowed");
        }
        if (uri.getHost() == null || uri.getHost().isBlank()) {
            throw new InvalidUrlException("URL must contain a host");
        }

        StringBuilder sb = new StringBuilder(scheme).append("://");
        if (uri.getRawUserInfo() != null) {
            sb.append(uri.getRawUserInfo()).append('@');
        }
        sb.append(uri.getHost().toLowerCase(Locale.ROOT));
        if (uri.getPort() != -1) {
            sb.append(':').append(uri.getPort());
        }
        String path = uri.getRawPath();
        sb.append(path == null || path.isEmpty() ? "/" : path);
        if (uri.getRawQuery() != null) {
            sb.append('?').append(uri.getRawQuery());
        }
        return sb.toString();
    }

    public static String host(String normalizedUrl) {
        return URI.create(normalizedUrl).getHost();
    }

    public static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
