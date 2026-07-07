package com.alumni.system.controller;

import com.alumni.system.dto.response.AnnouncementResponse;
import com.alumni.system.dto.response.ApiResponse;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.security.UserPrincipal;
import com.alumni.system.service.AnnouncementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Read-only announcement feed for any authenticated user, automatically
 * filtered to announcements visible to their own role plus ALL-audience
 * announcements.
 */
@RestController
@RequestMapping("/announcements")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<AnnouncementResponse>>> getVisibleAnnouncements(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<AnnouncementResponse> response =
                announcementService.getVisibleAnnouncements(principal.getRoleName(), page, size);
        return ResponseEntity.ok(ApiResponse.success("Announcements retrieved", response));
    }
}
