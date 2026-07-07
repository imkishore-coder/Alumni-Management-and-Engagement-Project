package com.alumni.system.service;

import com.alumni.system.dto.response.NotificationResponse;
import com.alumni.system.dto.response.PagedResponse;

public interface NotificationService {

    /**
     * Creates a notification for a user. Intended to be called internally
     * by other services (e.g. ConnectionService, MentorshipService) when a
     * relevant event happens — not exposed directly as a public write
     * endpoint, since notifications are system-generated, not user-authored.
     */
    void createNotification(Long userId, String title, String message, String type,
                             String referenceType, Long referenceId);

    PagedResponse<NotificationResponse> getMyNotifications(Long userId, int page, int size);

    long getUnreadCount(Long userId);

    NotificationResponse markAsRead(Long notificationId, Long userId);

    void markAllAsRead(Long userId);
}
