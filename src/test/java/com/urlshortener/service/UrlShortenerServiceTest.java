package com.urlshortener.service;

import com.urlshortener.dto.UrlRequestDTO;
import com.urlshortener.dto.UrlResponseDTO;
import com.urlshortener.entity.UrlMapping;
import com.urlshortener.exception.DuplicateAliasException;
import com.urlshortener.exception.UrlExpiredException;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.repository.UrlMappingRepository;
import com.urlshortener.service.impl.UrlShortenerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class UrlShortenerServiceTest {

    private UrlMappingRepository urlMappingRepository;
    private HashGeneratorService hashGeneratorService;
    private UrlValidationService urlValidationService;
    private UrlShortenerServiceImpl service;

    @BeforeEach
    void setUp() {
        urlMappingRepository = mock(UrlMappingRepository.class);
        hashGeneratorService = mock(HashGeneratorService.class);
        urlValidationService = mock(UrlValidationService.class);
        service = new UrlShortenerServiceImpl(urlMappingRepository, hashGeneratorService, urlValidationService);
        ReflectionTestUtils.setField(service, "baseUrl", "http://localhost:8080");
    }

    @Test
    void shortenUrl_generatesCodeWhenNoCustomAliasProvided() {
        UrlRequestDTO request = new UrlRequestDTO("https://example.com/page", null, null);
        when(urlValidationService.validateAndNormalize(anyString())).thenReturn("https://example.com/page");
        when(hashGeneratorService.generateShortCode(anyString())).thenReturn("aB3xY9");
        when(urlMappingRepository.save(any(UrlMapping.class))).thenAnswer(inv -> inv.getArgument(0));

        UrlResponseDTO response = service.shortenUrl(request);

        assertEquals("aB3xY9", response.getShortCode());
        assertEquals("http://localhost:8080/aB3xY9", response.getShortUrl());
        verify(hashGeneratorService).generateShortCode("https://example.com/page");
    }

    @Test
    void shortenUrl_throwsWhenCustomAliasAlreadyTaken() {
        UrlRequestDTO request = new UrlRequestDTO("https://example.com/page", "mylink", null);
        when(urlValidationService.validateAndNormalize(anyString())).thenReturn("https://example.com/page");
        when(urlMappingRepository.existsByShortCode("mylink")).thenReturn(true);

        assertThrows(DuplicateAliasException.class, () -> service.shortenUrl(request));
        verify(hashGeneratorService, never()).generateShortCode(anyString());
    }

    @Test
    void resolveOriginalUrl_throwsNotFoundForUnknownCode() {
        when(urlMappingRepository.findByShortCodeAndActiveTrue("missing")).thenReturn(Optional.empty());

        assertThrows(UrlNotFoundException.class, () -> service.resolveOriginalUrl("missing"));
    }

    @Test
    void resolveOriginalUrl_throwsExpiredForPastExpiryDate() {
        UrlMapping expired = UrlMapping.builder()
                .shortCode("oldLnk")
                .originalUrl("https://example.com")
                .expiresAt(LocalDateTime.now().minusDays(1))
                .active(true)
                .clickCount(0L)
                .build();
        when(urlMappingRepository.findByShortCodeAndActiveTrue("oldLnk")).thenReturn(Optional.of(expired));

        assertThrows(UrlExpiredException.class, () -> service.resolveOriginalUrl("oldLnk"));
    }

    @Test
    void resolveOriginalUrl_incrementsClickCountOnSuccess() {
        UrlMapping mapping = UrlMapping.builder()
                .shortCode("go1234")
                .originalUrl("https://example.com/target")
                .active(true)
                .clickCount(3L)
                .build();
        when(urlMappingRepository.findByShortCodeAndActiveTrue("go1234")).thenReturn(Optional.of(mapping));

        String result = service.resolveOriginalUrl("go1234");

        assertEquals("https://example.com/target", result);
        verify(urlMappingRepository).incrementClickCount("go1234");
    }
}
