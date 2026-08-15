package com.urlshortener.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Detailed metadata for a short URL, including analytics fields.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UrlMetadataDTO {

    private String shortCode;
    private String originalUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime expiresAt;
    private LocalDateTime lastAccessedAt;
    private Long clickCount;
    private Boolean active;
    private Boolean customAlias;
    private Boolean expired;
}
