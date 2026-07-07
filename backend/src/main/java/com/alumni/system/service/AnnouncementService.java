package com.alumni.system.service;

import com.alumni.system.dto.request.AnnouncementCreateRequest;
import com.alumni.system.dto.request.AnnouncementUpdateRequest;
import com.alumni.system.dto.response.AnnouncementResponse;
import com.alumni.system.dto.response.PagedResponse;

public interface AnnouncementService {

    AnnouncementResponse createAnnouncement(AnnouncementCreateRequest request, Long postedByUserId);

    AnnouncementResponse updateAnnouncement(Long announcementId, AnnouncementUpdateRequest request);

    void deleteAnnouncement(Long announcementId);

    PagedResponse<AnnouncementResponse> getAllAnnouncements(int page, int size);

    /** Returns only active, non-expired announcements visible to the given role (ALL + role-specific). */
    PagedResponse<AnnouncementResponse> getVisibleAnnouncements(String roleName, int page, int size);
}
