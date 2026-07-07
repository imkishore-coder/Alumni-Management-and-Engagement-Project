package com.alumni.system.controller;

import com.alumni.system.dto.request.AnnouncementCreateRequest;
import com.alumni.system.dto.request.AnnouncementUpdateRequest;
import com.alumni.system.dto.response.AnnouncementResponse;
import com.alumni.system.dto.response.ApiResponse;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.security.UserPrincipal;
import com.alumni.system.service.AnnouncementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/announcements")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminAnnouncementController {

    private final AnnouncementService announcementService;

    @PostMapping
    public ResponseEntity<ApiResponse<AnnouncementResponse>> createAnnouncement(
            @Valid @RequestBody AnnouncementCreateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        AnnouncementResponse response = announcementService.createAnnouncement(request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Announcement posted successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<AnnouncementResponse>>> getAllAnnouncements(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<AnnouncementResponse> response = announcementService.getAllAnnouncements(page, size);
        return ResponseEntity.ok(ApiResponse.success("Announcements retrieved", response));
    }

    @PutMapping("/{announcementId}")
    public ResponseEntity<ApiResponse<AnnouncementResponse>> updateAnnouncement(
            @PathVariable Long announcementId, @Valid @RequestBody AnnouncementUpdateRequest request) {
        AnnouncementResponse response = announcementService.updateAnnouncement(announcementId, request);
        return ResponseEntity.ok(ApiResponse.success("Announcement updated successfully", response));
    }

    @DeleteMapping("/{announcementId}")
    public ResponseEntity<ApiResponse<Void>> deleteAnnouncement(@PathVariable Long announcementId) {
        announcementService.deleteAnnouncement(announcementId);
        return ResponseEntity.ok(ApiResponse.success("Announcement deleted successfully"));
    }
}
