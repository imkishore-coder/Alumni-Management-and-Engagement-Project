package com.alumni.system.repository;

import com.alumni.system.entity.Announcement;
import com.alumni.system.enums.AnnouncementAudience;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    long countByIsActiveTrue();

    Page<Announcement> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT a FROM Announcement a WHERE a.isActive = true " +
           "AND (a.expiresAt IS NULL OR a.expiresAt > :now) " +
           "AND (a.targetAudience = 'ALL' OR a.targetAudience = :audience) " +
           "ORDER BY a.createdAt DESC")
    Page<Announcement> findVisibleForAudience(
            @Param("audience") AnnouncementAudience audience,
            @Param("now") LocalDateTime now,
            Pageable pageable);
}

