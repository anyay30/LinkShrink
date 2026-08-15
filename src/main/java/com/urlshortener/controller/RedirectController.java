package com.urlshortener.controller;

import com.urlshortener.service.UrlShortenerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * Handles redirection from a short code to its original destination URL.
 * Lookup is O(1) on average due to the unique index on shortCode,
 * and each successful hit atomically increments the click counter.
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Redirection", description = "Resolve short codes to their original URLs")
public class RedirectController {

    private final UrlShortenerService urlShortenerService;

    @Operation(summary = "Redirect to the original URL for a given short code")
    @GetMapping("/{shortCode:[a-zA-Z0-9_-]{4,20}}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        String originalUrl = urlShortenerService.resolveOriginalUrl(shortCode);
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(originalUrl));
        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }
}
