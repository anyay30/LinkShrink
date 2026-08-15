package com.urlshortener.repository;

import com.urlshortener.entity.UrlMapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for UrlMapping. The unique index on shortCode ensures
 * findByShortCode resolves in O(1) average time (hash/B-tree index lookup).
 */
@Repository
public interface UrlMappingRepository extends JpaRepository<UrlMapping, Long> {

    Optional<UrlMapping> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);

    Optional<UrlMapping> findByShortCodeAndActiveTrue(String shortCode);

    Page<UrlMapping> findAllByActiveTrue(Pageable pageable);

    @Modifying
    @Query("UPDATE UrlMapping u SET u.clickCount = u.clickCount + 1, u.lastAccessedAt = CURRENT_TIMESTAMP WHERE u.shortCode = :shortCode")
    int incrementClickCount(@Param("shortCode") String shortCode);

    @Modifying
    @Query("UPDATE UrlMapping u SET u.active = false WHERE u.expiresAt IS NOT NULL AND u.expiresAt < CURRENT_TIMESTAMP AND u.active = true")
    int deactivateExpiredLinks();
}
