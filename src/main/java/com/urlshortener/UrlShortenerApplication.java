package com.urlshortener;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point for the URL Shortener application.
 *
 * A scalable URL shortening service supporting:
 *  - Short link generation via hashing (Base62 + SHA-256)
 *  - O(1) average-time redirection via indexed lookups
 *  - Metadata & click analytics retrieval
 *  - Custom aliases, expiration, and collision-resistant code generation
 */
@SpringBootApplication
@EnableScheduling
public class UrlShortenerApplication {

    public static void main(String[] args) {
        SpringApplication.run(UrlShortenerApplication.class, args);
    }
}
