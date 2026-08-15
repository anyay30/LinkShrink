package com.urlshortener.controller;

import com.urlshortener.dto.UrlRequestDTO;
import com.urlshortener.dto.UrlResponseDTO;
import com.urlshortener.dto.UrlUpdateDTO;
import com.urlshortener.service.UrlShortenerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing CRUD-style operations for short URLs:
 * creation, listing, updating, and deletion.
 */
@RestController
@RequestMapping("/api/v1/urls")
@RequiredArgsConstructor
@Tag(name = "URL Shortener", description = "Create, list, update, and delete shortened URLs")
public class UrlShortenerController {

    private final UrlShortenerService urlShortenerService;

    @Operation(summary = "Create a new shortened URL")
    @PostMapping("/shorten")
    public ResponseEntity<UrlResponseDTO> shortenUrl(@Valid @RequestBody UrlRequestDTO request) {
        UrlResponseDTO response = urlShortenerService.shortenUrl(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "List all active shortened URLs (paginated)")
    @GetMapping
    public ResponseEntity<Page<UrlResponseDTO>> listUrls(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(urlShortenerService.listUrls(pageable));
    }

    @Operation(summary = "Update the destination URL, expiration, or active status of a short link")
    @PutMapping("/{shortCode}")
    public ResponseEntity<UrlResponseDTO> updateUrl(
            @PathVariable String shortCode,
            @Valid @RequestBody UrlUpdateDTO updateDTO) {
        return ResponseEntity.ok(urlShortenerService.updateUrl(shortCode, updateDTO));
    }

    @Operation(summary = "Delete a shortened URL")
    @DeleteMapping("/{shortCode}")
    public ResponseEntity<Void> deleteUrl(@PathVariable String shortCode) {
        urlShortenerService.deleteUrl(shortCode);
        return ResponseEntity.noContent().build();
    }
}
