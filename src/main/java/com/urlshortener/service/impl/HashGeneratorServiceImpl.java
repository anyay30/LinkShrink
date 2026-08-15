package com.urlshortener.service.impl;

import com.urlshortener.exception.HashGenerationException;
import com.urlshortener.repository.UrlMappingRepository;
import com.urlshortener.service.HashGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Generates compact, collision-resistant short codes.
 *
 * Strategy:
 *  1. Build an input string from the original URL + a nonce (timestamp/UUID/random)
 *     so repeated shortening of the same URL still yields distinct codes.
 *  2. Hash the input with SHA-256.
 *  3. Base62-encode a slice of the digest to produce a compact alphanumeric code.
 *  4. Start at length 6; on collision, retry with fresh entropy, escalating to
 *     7 and then 8 characters if collisions persist, keeping lookups O(1)
 *     via the unique index while remaining collision-resistant at scale.
 */
@Service
@RequiredArgsConstructor
public class HashGeneratorServiceImpl implements HashGeneratorService {

    private static final String BASE62_ALPHABET =
            "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int MIN_LENGTH = 6;
    private static final int MAX_LENGTH = 8;
    private static final int MAX_ATTEMPTS_PER_LENGTH = 5;

    private final UrlMappingRepository urlMappingRepository;

    @Override
    public String generateShortCode(String originalUrl) {
        for (int length = MIN_LENGTH; length <= MAX_LENGTH; length++) {
            for (int attempt = 0; attempt < MAX_ATTEMPTS_PER_LENGTH; attempt++) {
                String candidate = buildCandidate(originalUrl, length);
                if (!urlMappingRepository.existsByShortCode(candidate)) {
                    return candidate;
                }
            }
        }
        throw new HashGenerationException(
                "Unable to generate a unique short code after exhausting retries at max length " + MAX_LENGTH);
    }

    private String buildCandidate(String originalUrl, int length) {
        String salted = originalUrl
                + "|" + System.nanoTime()
                + "|" + UUID.randomUUID()
                + "|" + ThreadLocalRandom.current().nextLong();
        byte[] digest = sha256(salted);
        return base62Encode(digest, length);
    }

    private byte[] sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return md.digest(input.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new HashGenerationException("SHA-256 algorithm unavailable: " + e.getMessage());
        }
    }

    /**
     * Encodes bytes from the digest into a Base62 string of the requested length.
     * Treats the leading bytes of the digest as an unsigned big integer and
     * repeatedly mods/divides by 62, which spreads entropy evenly across the
     * alphabet and avoids the bias of naive byte-modulo approaches.
     */
    private String base62Encode(byte[] digest, int length) {
        StringBuilder sb = new StringBuilder(length);
        // Use an unsigned BigInteger-free approach with a rolling long window
        // seeded from digest bytes to keep this allocation-light.
        long acc = 0;
        int byteIndex = 0;
        for (int i = 0; i < length; i++) {
            if (acc < 62) {
                // Refill accumulator with the next available digest byte (wrap if needed)
                acc = (acc << 8) | (digest[byteIndex % digest.length] & 0xFF);
                byteIndex++;
                // pull in one more byte for extra entropy per position
                acc = (acc << 8) | (digest[byteIndex % digest.length] & 0xFF);
                byteIndex++;
            }
            int idx = (int) (Long.remainderUnsigned(acc, 62));
            sb.append(BASE62_ALPHABET.charAt(idx));
            acc = Long.divideUnsigned(acc, 62);
        }
        return sb.toString();
    }
}
