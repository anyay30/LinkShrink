package com.urlshortener.service;

/**
 * Generates compact, collision-resistant short codes for URL shortening.
 */
public interface HashGeneratorService {

    /**
     * Generates a unique short code (6-8 characters) for the given original URL.
     * Retries with additional entropy/length on collision until a free code is found.
     *
     * @param originalUrl the URL being shortened, used as hashing input
     * @return a unique, currently-unused short code
     */
    String generateShortCode(String originalUrl);
}
