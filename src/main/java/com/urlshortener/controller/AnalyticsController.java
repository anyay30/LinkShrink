package com.urlshortener.controller;

import com.urlshortener.dto.UrlMetadataDTO;
import com.urlshortener.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Exposes click analytics and aggregate statistics for shortened URLs.
 */
@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Click counts, top links, and aggregate statistics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @Operation(summary = "Get the click count for a specific short code")
    @GetMapping("/{shortCode}/clicks")
    public ResponseEntity<Map<String, Object>> getClickCount(@PathVariable String shortCode) {
        Long clicks = analyticsService.getClickCount(shortCode);
        return ResponseEntity.ok(Map.of("shortCode", shortCode, "clickCount", clicks));
    }

    @Operation(summary = "Get the top-performing short links by click count")
    @GetMapping("/top")
    public ResponseEntity<List<UrlMetadataDTO>> getTopLinks(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(analyticsService.getTopLinks(limit));
    }

    @Operation(summary = "Get aggregate statistics across all shortened URLs")
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary() {
        return ResponseEntity.ok(analyticsService.getSummary());
    }
}
