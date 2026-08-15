package com.urlshortener.service;

import com.urlshortener.exception.InvalidUrlException;
import org.springframework.stereotype.Service;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.regex.Pattern;

/**
 * Validates and normalizes URLs before they are persisted or shortened.
 * Kept as a standalone service so validation rules can evolve
 * (e.g. blocklists, SSRF protections) without touching business logic.
 */
@Service
public class UrlValidationService {

    private static final Pattern SCHEME_PATTERN = Pattern.compile("^https?://.+", Pattern.CASE_INSENSITIVE);
    private static final int MAX_URL_LENGTH = 2048;

    /**
     * Validates a raw URL string, throwing InvalidUrlException on any failure.
     *
     * @param rawUrl the URL supplied by the client
     * @return the trimmed, validated URL
     */
    public String validateAndNormalize(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new InvalidUrlException("URL must not be empty");
        }

        String trimmed = rawUrl.trim();

        if (trimmed.length() > MAX_URL_LENGTH) {
            throw new InvalidUrlException("URL exceeds maximum length of " + MAX_URL_LENGTH + " characters");
        }

        if (!SCHEME_PATTERN.matcher(trimmed).matches()) {
            throw new InvalidUrlException("URL must start with http:// or https://");
        }

        try {
            URL url = URI.create(trimmed).toURL();
            if (url.getHost() == null || url.getHost().isBlank()) {
                throw new InvalidUrlException("URL must contain a valid host");
            }
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new InvalidUrlException("Malformed URL: " + e.getMessage());
        }

        return trimmed;
    }

    public boolean isValidAliasFormat(String alias) {
        return alias != null && alias.matches("^[a-zA-Z0-9_-]{4,20}$");
    }
}
