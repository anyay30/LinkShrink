package com.urlshortener.dto;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Payload for partially updating an existing short URL
 * (destination URL, expiration, or active status).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UrlUpdateDTO {

    @Pattern(
            regexp = "^(https?://)[\\w.-]+(\\.[\\w.-]+)+[/#?]?.*$",
            message = "originalUrl must be a valid http/https URL"
    )
    private String originalUrl;

    private LocalDateTime expiresAt;

    private Boolean active;
}
