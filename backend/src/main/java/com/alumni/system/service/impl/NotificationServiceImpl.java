package com.alumni.system.service.impl;

import com.alumni.system.dto.response.NotificationResponse;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.entity.Notification;
import com.alumni.system.entity.User;
import com.alumni.system.enums.NotificationType;
import com.alumni.system.exception.ResourceNotFoundException;
import com.alumni.system.repository.NotificationRepository;
import com.alumni.system.repository.UserRepository;
import com.alumni.system.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void createNotification(Long userId, String title, String message, String type,
                                    String referenceType, Long referenceId) {

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            // Notification creation is a side-effect of other actions (e.g.
            // a connection request) — a missing user here should not abort
            // the primary operation that triggered it, so we log and return
            // rather than throw.
            log.warn("Skipped notification creation: no user found with id {}", userId);
            return;
        }

        NotificationType typeEnum;
        try {
            typeEnum = NotificationType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException | NullPointerException ex) {
            typeEnum = NotificationType.INFO;
        }

        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(typeEnum)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .isRead(false)
                .build();

        notificationRepository.save(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<NotificationResponse> getMyNotifications(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        var notificationPage = notificationRepository.findByUser_UserIdOrderByCreatedAtDesc(userId, pageable);
        return PagedResponse.from(notificationPage.map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUser_UserIdAndIsReadFalse(userId);
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository
                .findByNotificationIdAndUser_UserId(notificationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));

        notification.setIsRead(true);
        Notification saved = notificationRepository.save(notification);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        int updated = notificationRepository.markAllAsReadForUser(userId);
        log.debug("Marked {} notifications as read for user {}", updated, userId);
    }

    // ------------------------------------------------------------------

    private NotificationResponse toResponse(Notification notification) {
        return NotificationResponse.builder()
                .notificationId(notification.getNotificationId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType().name())
                .referenceType(notification.getReferenceType())
                .referenceId(notification.getReferenceId())
                .isRead(Boolean.TRUE.equals(notification.getIsRead()))
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
