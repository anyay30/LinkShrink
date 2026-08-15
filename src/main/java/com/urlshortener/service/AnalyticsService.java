package com.urlshortener.service;

import com.urlshortener.dto.UrlMetadataDTO;

import java.util.List;
import java.util.Map;

/**
 * Provides aggregated analytics over shortened URLs
 * (click counts, top-performing links, activity summaries).
 */
public interface AnalyticsService {

    Long getClickCount(String shortCode);

    List<UrlMetadataDTO> getTopLinks(int limit);

    Map<String, Object> getSummary();
}
