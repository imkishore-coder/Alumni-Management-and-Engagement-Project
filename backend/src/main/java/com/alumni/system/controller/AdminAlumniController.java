package com.alumni.system.controller;

import com.alumni.system.dto.request.AdminCreateAlumniRequest;
import com.alumni.system.dto.request.AlumniUpdateRequest;
import com.alumni.system.dto.response.AlumniResponse;
import com.alumni.system.dto.response.ApiResponse;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.service.AlumniService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/admin/alumni")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminAlumniController {

    private final AlumniService alumniService;

    @PostMapping
    public ResponseEntity<ApiResponse<AlumniResponse>> createAlumni(
            @Valid @RequestBody AdminCreateAlumniRequest request) {
        AlumniResponse response = alumniService.createAlumni(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Alumni created successfully", response));
    }

    @GetMapping("/{alumniId}")
    public ResponseEntity<ApiResponse<AlumniResponse>> getAlumni(@PathVariable Long alumniId) {
        AlumniResponse response = alumniService.getAlumniById(alumniId);
        return ResponseEntity.ok(ApiResponse.success("Alumni retrieved", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<AlumniResponse>>> searchAlumni(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Integer graduationYear,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<AlumniResponse> response =
                alumniService.searchAlumni(keyword, department, graduationYear, page, size);
        return ResponseEntity.ok(ApiResponse.success("Alumni retrieved", response));
    }

    @PutMapping("/{alumniId}")
    public ResponseEntity<ApiResponse<AlumniResponse>> updateAlumni(
            @PathVariable Long alumniId, @Valid @RequestBody AlumniUpdateRequest request) {
        AlumniResponse response = alumniService.updateAlumni(alumniId, request);
        return ResponseEntity.ok(ApiResponse.success("Alumni updated successfully", response));
    }

    @DeleteMapping("/{alumniId}")
    public ResponseEntity<ApiResponse<Void>> deleteAlumni(@PathVariable Long alumniId) {
        alumniService.deleteAlumni(alumniId);
        return ResponseEntity.ok(ApiResponse.success("Alumni deleted successfully"));
    }

    @PatchMapping("/{alumniId}/verify")
    public ResponseEntity<ApiResponse<AlumniResponse>> verifyAlumni(@PathVariable Long alumniId) {
        AlumniResponse response = alumniService.verifyAlumni(alumniId);
        return ResponseEntity.ok(ApiResponse.success("Alumni verified successfully", response));
    }

    @PostMapping("/{alumniId}/profile-picture")
    public ResponseEntity<ApiResponse<AlumniResponse>> uploadProfilePicture(
            @PathVariable Long alumniId, @RequestParam("file") MultipartFile file) {
        AlumniResponse response = alumniService.uploadProfilePicture(alumniId, file);
        return ResponseEntity.ok(ApiResponse.success("Profile picture updated", response));
    }
}
