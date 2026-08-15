package com.urlshortener.service;

import com.urlshortener.repository.UrlMappingRepository;
import com.urlshortener.service.impl.HashGeneratorServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HashGeneratorServiceTest {

    private UrlMappingRepository urlMappingRepository;
    private HashGeneratorServiceImpl hashGeneratorService;

    @BeforeEach
    void setUp() {
        urlMappingRepository = mock(UrlMappingRepository.class);
        hashGeneratorService = new HashGeneratorServiceImpl(urlMappingRepository);
    }

    @Test
    void generatesCodeWithinExpectedLengthBounds() {
        when(urlMappingRepository.existsByShortCode(org.mockito.ArgumentMatchers.anyString())).thenReturn(false);

        String code = hashGeneratorService.generateShortCode("https://example.com/some/long/path");

        assertNotNull(code);
        assertTrue(code.length() >= 6 && code.length() <= 8,
                "Short code length should be between 6 and 8 characters, was: " + code.length());
        assertTrue(code.matches("^[0-9A-Za-z]+$"), "Short code should be alphanumeric (Base62)");
    }

    @Test
    void generatesUniqueCodesForRepeatedCalls() {
        when(urlMappingRepository.existsByShortCode(org.mockito.ArgumentMatchers.anyString())).thenReturn(false);

        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 500; i++) {
            codes.add(hashGeneratorService.generateShortCode("https://example.com"));
        }

        // With 6-8 char Base62 codes, 500 samples should not collide
        assertEquals(500, codes.size(), "Generated short codes should be unique");
    }

    @Test
    void retriesWithLongerCodeOnRepeatedCollisions() {
        // Simulate every 6-char attempt colliding, forcing escalation to longer codes.
        when(urlMappingRepository.existsByShortCode(org.mockito.ArgumentMatchers.anyString()))
                .thenAnswer(invocation -> {
                    String code = invocation.getArgument(0);
                    return code.length() == 6; // only 6-char codes "collide"
                });

        String code = hashGeneratorService.generateShortCode("https://example.com/retry-test");

        assertTrue(code.length() > 6, "Should escalate past 6 chars when collisions persist");
    }
}
