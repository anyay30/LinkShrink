package com.urlshortener.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Request payload for creating a shortened URL.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UrlRequestDTO {

    @NotBlank(message = "originalUrl must not be blank")
    @Pattern(
            regexp = "^(https?://)[\\w.-]+(\\.[\\w.-]+)+[/#?]?.*$",
            message = "originalUrl must be a valid http/https URL"
    )
    private String originalUrl;

    /** Optional custom alias (6-20 alphanumeric chars). If absent, one is generated via hashing. */
    @Pattern(regexp = "^[a-zA-Z0-9_-]{4,20}$", message = "customAlias must be 4-20 alphanumeric characters")
    private String customAlias;

    /** Optional expiration timestamp; null means the link never expires. */
    @Future(message = "expiresAt must be in the future")
    private LocalDateTime expiresAt;
}
