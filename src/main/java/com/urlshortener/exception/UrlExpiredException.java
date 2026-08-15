package com.urlshortener.exception;

/**
 * Thrown when a resolved short URL has passed its expiration timestamp.
 */
public class UrlExpiredException extends RuntimeException {

    public UrlExpiredException(String shortCode) {
        super("The short URL '" + shortCode + "' has expired");
    }
}
