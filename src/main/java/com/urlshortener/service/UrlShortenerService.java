package com.urlshortener.service;

import com.urlshortener.dto.UrlMetadataDTO;
import com.urlshortener.dto.UrlRequestDTO;
import com.urlshortener.dto.UrlResponseDTO;
import com.urlshortener.dto.UrlUpdateDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Core business operations for creating, resolving, and managing short URLs.
 */
public interface UrlShortenerService {

    UrlResponseDTO shortenUrl(UrlRequestDTO request);

    String resolveOriginalUrl(String shortCode);

    UrlMetadataDTO getMetadata(String shortCode);

    Page<UrlResponseDTO> listUrls(Pageable pageable);

    UrlResponseDTO updateUrl(String shortCode, UrlUpdateDTO updateDTO);

    void deleteUrl(String shortCode);
}
