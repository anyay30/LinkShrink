package com.urlshortener.service.impl;

import com.urlshortener.dto.UrlMetadataDTO;
import com.urlshortener.entity.UrlMapping;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.repository.UrlMappingRepository;
import com.urlshortener.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Default implementation of AnalyticsService, built on top of
 * the UrlMappingRepository's click-count and activity data.
 */
@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final UrlMappingRepository urlMappingRepository;

    @Override
    @Transactional(readOnly = true)
    public Long getClickCount(String shortCode) {
        UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));
        return mapping.getClickCount();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UrlMetadataDTO> getTopLinks(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 100));
        return urlMappingRepository
                .findAll(PageRequest.of(0, safeLimit, Sort.by(Sort.Direction.DESC, "clickCount")))
                .stream()
                .map(this::toMetadataDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getSummary() {
        List<UrlMapping> all = urlMappingRepository.findAll();
        long totalLinks = all.size();
        long activeLinks = all.stream().filter(UrlMapping::getActive).count();
        long totalClicks = all.stream().mapToLong(UrlMapping::getClickCount).sum();

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalLinks", totalLinks);
        summary.put("activeLinks", activeLinks);
        summary.put("inactiveLinks", totalLinks - activeLinks);
        summary.put("totalClicks", totalClicks);
        summary.put("averageClicksPerLink", totalLinks == 0 ? 0 : (double) totalClicks / totalLinks);
        return summary;
    }

    private UrlMetadataDTO toMetadataDTO(UrlMapping mapping) {
        return UrlMetadataDTO.builder()
                .shortCode(mapping.getShortCode())
                .originalUrl(mapping.getOriginalUrl())
                .createdAt(mapping.getCreatedAt())
                .updatedAt(mapping.getUpdatedAt())
                .expiresAt(mapping.getExpiresAt())
                .lastAccessedAt(mapping.getLastAccessedAt())
                .clickCount(mapping.getClickCount())
                .active(mapping.getActive())
                .customAlias(mapping.getCustomAlias())
                .expired(mapping.isExpired())
                .build();
    }
}
