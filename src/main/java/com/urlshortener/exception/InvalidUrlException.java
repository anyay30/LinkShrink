package com.urlshortener.exception;

/**
 * Thrown when a supplied URL fails validation rules.
 */
public class InvalidUrlException extends RuntimeException {

    public InvalidUrlException(String message) {
        super(message);
    }
}
