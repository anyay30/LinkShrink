package com.urlshortener.config;

import com.urlshortener.repository.UrlMappingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Background housekeeping tasks for the URL shortener.
 * Periodically deactivates links that have passed their expiration timestamp.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AppConfig {

    private final UrlMappingRepository urlMappingRepository;

    @Scheduled(fixedRate = 15 * 60 * 1000) // every 15 minutes
    @Transactional
    public void deactivateExpiredLinks() {
        int updated = urlMappingRepository.deactivateExpiredLinks();
        if (updated > 0) {
            log.info("Deactivated {} expired short link(s)", updated);
        }
    }
}
