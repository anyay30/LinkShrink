package com.urlshortener.exception;

/**
 * Thrown when the hash generator cannot produce a collision-free
 * short code after the configured number of retries.
 */
public class HashGenerationException extends RuntimeException {

    public HashGenerationException(String message) {
        super(message);
    }
}
