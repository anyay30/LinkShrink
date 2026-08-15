package com.urlshortener.controller;

import com.urlshortener.dto.UrlMetadataDTO;
import com.urlshortener.service.UrlShortenerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes read-only metadata about a short URL:
 * original destination, timestamps, expiration and status.
 */
@RestController
@RequestMapping("/api/v1/urls")
@RequiredArgsConstructor
@Tag(name = "Metadata", description = "Retrieve metadata for a shortened URL")
public class UrlMetadataController {

    private final UrlShortenerService urlShortenerService;

    @Operation(summary = "Get metadata for a shortened URL")
    @GetMapping("/{shortCode}/metadata")
    public ResponseEntity<UrlMetadataDTO> getMetadata(@PathVariable String shortCode) {
        return ResponseEntity.ok(urlShortenerService.getMetadata(shortCode));
    }
}
