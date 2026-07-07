package com.alumni.system.controller;

import com.alumni.system.dto.request.StudentUpdateRequest;
import com.alumni.system.dto.response.ApiResponse;
import com.alumni.system.dto.response.StudentResponse;
import com.alumni.system.security.UserPrincipal;
import com.alumni.system.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Self-service profile endpoints for the currently authenticated student.
 * <p>
 * This exists separately from {@link AdminStudentController} (which is
 * admin-only end to end) because a student must be able to view and edit
 * their OWN profile — required by the spec ("Edit Profile", "Upload
 * Profile Picture", "Profile Completion Percentage" under Student
 * Features) — but must NOT be able to edit any OTHER student's profile.
 * <p>
 * The student's own {@code studentId} is always resolved server-side from
 * their JWT-derived {@code userId} via {@link StudentService#getStudentByUserId},
 * never accepted as a client-supplied path/body parameter. This is the
 * actual authorization boundary: a student calling these endpoints can only
 * ever act on the row that matches their own authenticated identity.
 */
@RestController
@RequestMapping("/student/profile")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class StudentSelfController {

    private final StudentService studentService;

    @GetMapping
    public ResponseEntity<ApiResponse<StudentResponse>> getMyProfile(
            @AuthenticationPrincipal UserPrincipal principal) {
        StudentResponse response = studentService.getStudentByUserId(principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved", response));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<StudentResponse>> updateMyProfile(
            @Valid @RequestBody StudentUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        StudentResponse profile = studentService.getStudentByUserId(principal.getUserId());
        StudentResponse response = studentService.updateStudent(profile.getStudentId(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", response));
    }

    @PostMapping("/profile-picture")
    public ResponseEntity<ApiResponse<StudentResponse>> uploadMyProfilePicture(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserPrincipal principal) {
        StudentResponse profile = studentService.getStudentByUserId(principal.getUserId());
        StudentResponse response = studentService.uploadProfilePicture(profile.getStudentId(), file);
        return ResponseEntity.ok(ApiResponse.success("Profile picture updated", response));
    }
}
