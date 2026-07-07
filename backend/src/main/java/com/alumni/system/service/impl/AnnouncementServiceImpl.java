package com.alumni.system.service.impl;

import com.alumni.system.dto.request.AnnouncementCreateRequest;
import com.alumni.system.dto.request.AnnouncementUpdateRequest;
import com.alumni.system.dto.response.AnnouncementResponse;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.entity.Announcement;
import com.alumni.system.entity.User;
import com.alumni.system.enums.AnnouncementAudience;
import com.alumni.system.enums.AnnouncementPriority;
import com.alumni.system.exception.ResourceNotFoundException;
import com.alumni.system.repository.AnnouncementRepository;
import com.alumni.system.repository.UserRepository;
import com.alumni.system.service.AnnouncementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public AnnouncementResponse createAnnouncement(AnnouncementCreateRequest request, Long postedByUserId) {
        User poster = userRepository.findById(postedByUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", postedByUserId));

        Announcement announcement = Announcement.builder()
                .title(request.getTitle().trim())
                .content(request.getContent())
                .targetAudience(
                        request.getTargetAudience() != null
                                ? AnnouncementAudience.valueOf(request.getTargetAudience().toUpperCase())
                                : AnnouncementAudience.ALL)
                .priority(
                        request.getPriority() != null
                                ? AnnouncementPriority.valueOf(request.getPriority().toUpperCase())
                                : AnnouncementPriority.NORMAL)
                .postedBy(poster)
                .isActive(true)
                .expiresAt(request.getExpiresAt())
                .build();

        Announcement saved = announcementRepository.save(announcement);
        log.info("Announcement created: '{}' (id={}) by user {}", saved.getTitle(), saved.getAnnouncementId(), postedByUserId);

        return toResponse(saved);
    }

    @Override
    @Transactional
    public AnnouncementResponse updateAnnouncement(Long announcementId, AnnouncementUpdateRequest request) {
        Announcement announcement = announcementRepository.findById(announcementId)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement", "id", announcementId));

        if (request.getTitle() != null) announcement.setTitle(request.getTitle().trim());
        if (request.getContent() != null) announcement.setContent(request.getContent());
        if (request.getTargetAudience() != null) {
            announcement.setTargetAudience(AnnouncementAudience.valueOf(request.getTargetAudience().toUpperCase()));
        }
        if (request.getPriority() != null) {
            announcement.setPriority(AnnouncementPriority.valueOf(request.getPriority().toUpperCase()));
        }
        if (request.getIsActive() != null) announcement.setIsActive(request.getIsActive());
        if (request.getExpiresAt() != null) announcement.setExpiresAt(request.getExpiresAt());

        Announcement saved = announcementRepository.save(announcement);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteAnnouncement(Long announcementId) {
        Announcement announcement = announcementRepository.findById(announcementId)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement", "id", announcementId));
        announcementRepository.delete(announcement);
        log.info("Deleted announcement '{}' (id={})", announcement.getTitle(), announcementId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AnnouncementResponse> getAllAnnouncements(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        var announcementPage = announcementRepository.findAllByOrderByCreatedAtDesc(pageable);
        return PagedResponse.from(announcementPage.map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AnnouncementResponse> getVisibleAnnouncements(String roleName, int page, int size) {
        AnnouncementAudience audience = mapRoleToAudience(roleName);
        Pageable pageable = PageRequest.of(page, size); // sort already applied in the @Query
        var announcementPage = announcementRepository.findVisibleForAudience(audience, LocalDateTime.now(), pageable);
        return PagedResponse.from(announcementPage.map(this::toResponse));
    }

    // ------------------------------------------------------------------

    /**
     * Maps a {@link com.alumni.system.enums.RoleName} string to its matching
     * {@link AnnouncementAudience}. These two enums are intentionally NOT
     * the same type — RoleName uses "STUDENT" (singular, describing one
     * user), while AnnouncementAudience uses "STUDENTS" (plural, describing
     * a target group) — so a direct Enum.valueOf() across types would throw.
     */
    private AnnouncementAudience mapRoleToAudience(String roleName) {
        if (roleName == null) {
            throw new IllegalArgumentException("Role name is required to filter visible announcements.");
        }
        return switch (roleName.toUpperCase()) {
            case "STUDENT" -> AnnouncementAudience.STUDENTS;
            case "ALUMNI" -> AnnouncementAudience.ALUMNI;
            case "ADMIN" -> AnnouncementAudience.ADMIN;
            default -> throw new IllegalArgumentException("Unrecognized role: " + roleName);
        };
    }

    private AnnouncementResponse toResponse(Announcement announcement) {
        return AnnouncementResponse.builder()
                .announcementId(announcement.getAnnouncementId())
                .title(announcement.getTitle())
                .content(announcement.getContent())
                .targetAudience(announcement.getTargetAudience() != null ? announcement.getTargetAudience().name() : null)
                .priority(announcement.getPriority() != null ? announcement.getPriority().name() : null)
                .postedByName(
                        announcement.getPostedBy() != null
                                ? announcement.getPostedBy().getFirstName() + " " + announcement.getPostedBy().getLastName()
                                : null)
                .isActive(Boolean.TRUE.equals(announcement.getIsActive()))
                .expiresAt(announcement.getExpiresAt())
                .createdAt(announcement.getCreatedAt())
                .build();
    }
}
