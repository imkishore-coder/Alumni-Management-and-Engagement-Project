package com.alumni.system.controller;

import com.alumni.system.dto.request.AlumniUpdateRequest;
import com.alumni.system.dto.response.AlumniResponse;
import com.alumni.system.dto.response.ApiResponse;
import com.alumni.system.security.UserPrincipal;
import com.alumni.system.service.AlumniService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Self-service profile endpoints for the currently authenticated alumnus.
 * Mirrors {@link StudentSelfController} exactly — see that class's Javadoc
 * for the authorization rationale (own-record-only via JWT-derived userId,
 * never a client-supplied id).
 */
@RestController
@RequestMapping("/alumni/profile")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ALUMNI')")
public class AlumniSelfController {

    private final AlumniService alumniService;

    @GetMapping
    public ResponseEntity<ApiResponse<AlumniResponse>> getMyProfile(
            @AuthenticationPrincipal UserPrincipal principal) {
        AlumniResponse response = alumniService.getAlumniByUserId(principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved", response));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<AlumniResponse>> updateMyProfile(
            @Valid @RequestBody AlumniUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        AlumniResponse profile = alumniService.getAlumniByUserId(principal.getUserId());
        AlumniResponse response = alumniService.updateAlumni(profile.getAlumniId(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", response));
    }

    @PostMapping("/profile-picture")
    public ResponseEntity<ApiResponse<AlumniResponse>> uploadMyProfilePicture(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserPrincipal principal) {
        AlumniResponse profile = alumniService.getAlumniByUserId(principal.getUserId());
        AlumniResponse response = alumniService.uploadProfilePicture(profile.getAlumniId(), file);
        return ResponseEntity.ok(ApiResponse.success("Profile picture updated", response));
    }
}
