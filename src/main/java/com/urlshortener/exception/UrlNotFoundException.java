package com.urlshortener.exception;

/**
 * Thrown when a short code does not resolve to any known URL mapping.
 */
public class UrlNotFoundException extends RuntimeException {

    public UrlNotFoundException(String shortCode) {
        super("No URL mapping found for short code: " + shortCode);
    }
}
