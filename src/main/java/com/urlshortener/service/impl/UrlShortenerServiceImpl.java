package com.urlshortener.service.impl;

import com.urlshortener.dto.UrlMetadataDTO;
import com.urlshortener.dto.UrlRequestDTO;
import com.urlshortener.dto.UrlResponseDTO;
import com.urlshortener.dto.UrlUpdateDTO;
import com.urlshortener.entity.UrlMapping;
import com.urlshortener.exception.DuplicateAliasException;
import com.urlshortener.exception.UrlExpiredException;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.repository.UrlMappingRepository;
import com.urlshortener.service.HashGeneratorService;
import com.urlshortener.service.UrlShortenerService;
import com.urlshortener.service.UrlValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Default implementation of UrlShortenerService.
 * Orchestrates validation, hash generation, and persistence,
 * keeping controllers thin and business rules centralized here.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UrlShortenerServiceImpl implements UrlShortenerService {

    private final UrlMappingRepository urlMappingRepository;
    private final HashGeneratorService hashGeneratorService;
    private final UrlValidationService urlValidationService;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Override
    @Transactional
    public UrlResponseDTO shortenUrl(UrlRequestDTO request) {
        String normalizedUrl = urlValidationService.validateAndNormalize(request.getOriginalUrl());

        String shortCode;
        boolean isCustom = false;

        if (request.getCustomAlias() != null && !request.getCustomAlias().isBlank()) {
            shortCode = request.getCustomAlias().trim();
            if (urlMappingRepository.existsByShortCode(shortCode)) {
                throw new DuplicateAliasException(shortCode);
            }
            isCustom = true;
        } else {
            shortCode = hashGeneratorService.generateShortCode(normalizedUrl);
        }

        UrlMapping mapping = UrlMapping.builder()
                .originalUrl(normalizedUrl)
                .shortCode(shortCode)
                .expiresAt(request.getExpiresAt())
                .clickCount(0L)
                .active(true)
                .customAlias(isCustom)
                .build();

        UrlMapping saved = urlMappingRepository.save(mapping);
        log.info("Created short URL [{}] -> [{}]", saved.getShortCode(), saved.getOriginalUrl());

        return toResponseDTO(saved);
    }

    @Override
    @Transactional
    public String resolveOriginalUrl(String shortCode) {
        UrlMapping mapping = urlMappingRepository.findByShortCodeAndActiveTrue(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));

        if (mapping.isExpired()) {
            throw new UrlExpiredException(shortCode);
        }

        urlMappingRepository.incrementClickCount(shortCode);
        return mapping.getOriginalUrl();
    }

    @Override
    @Transactional(readOnly = true)
    public UrlMetadataDTO getMetadata(String shortCode) {
        UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));
        return toMetadataDTO(mapping);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UrlResponseDTO> listUrls(Pageable pageable) {
        return urlMappingRepository.findAllByActiveTrue(pageable)
                .map(this::toResponseDTO);
    }

    @Override
    @Transactional
    public UrlResponseDTO updateUrl(String shortCode, UrlUpdateDTO updateDTO) {
        UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));

        if (updateDTO.getOriginalUrl() != null && !updateDTO.getOriginalUrl().isBlank()) {
            mapping.setOriginalUrl(urlValidationService.validateAndNormalize(updateDTO.getOriginalUrl()));
        }
        if (updateDTO.getExpiresAt() != null) {
            mapping.setExpiresAt(updateDTO.getExpiresAt());
        }
        if (updateDTO.getActive() != null) {
            mapping.setActive(updateDTO.getActive());
        }

        UrlMapping updated = urlMappingRepository.save(mapping);
        log.info("Updated short URL [{}]", shortCode);
        return toResponseDTO(updated);
    }

    @Override
    @Transactional
    public void deleteUrl(String shortCode) {
        UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));
        urlMappingRepository.delete(mapping);
        log.info("Deleted short URL [{}]", shortCode);
    }

    private UrlResponseDTO toResponseDTO(UrlMapping mapping) {
        return UrlResponseDTO.builder()
                .shortCode(mapping.getShortCode())
                .shortUrl(baseUrl + "/" + mapping.getShortCode())
                .originalUrl(mapping.getOriginalUrl())
                .createdAt(mapping.getCreatedAt())
                .expiresAt(mapping.getExpiresAt())
                .active(mapping.getActive())
                .build();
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
