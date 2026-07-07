package com.alumni.system.controller;

import com.alumni.system.dto.request.AdminCreateStudentRequest;
import com.alumni.system.dto.request.StudentUpdateRequest;
import com.alumni.system.dto.response.ApiResponse;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.dto.response.StudentResponse;
import com.alumni.system.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Admin-only student management. Authorization is enforced at two layers:
 * the URL pattern rule in SecurityConfig (/admin/** requires ROLE_ADMIN)
 * and the explicit @PreAuthorize here, which is intentionally redundant —
 * if SecurityConfig's URL matcher is ever refactored, these endpoints stay
 * protected on their own.
 */
@RestController
@RequestMapping("/admin/students")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminStudentController {

    private final StudentService studentService;

    @PostMapping
    public ResponseEntity<ApiResponse<StudentResponse>> createStudent(
            @Valid @RequestBody AdminCreateStudentRequest request) {
        StudentResponse response = studentService.createStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Student created successfully", response));
    }

    @GetMapping("/{studentId}")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudent(@PathVariable Long studentId) {
        StudentResponse response = studentService.getStudentById(studentId);
        return ResponseEntity.ok(ApiResponse.success("Student retrieved", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<StudentResponse>>> searchStudents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String department,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<StudentResponse> response = studentService.searchStudents(keyword, department, page, size);
        return ResponseEntity.ok(ApiResponse.success("Students retrieved", response));
    }

    @PutMapping("/{studentId}")
    public ResponseEntity<ApiResponse<StudentResponse>> updateStudent(
            @PathVariable Long studentId, @Valid @RequestBody StudentUpdateRequest request) {
        StudentResponse response = studentService.updateStudent(studentId, request);
        return ResponseEntity.ok(ApiResponse.success("Student updated successfully", response));
    }

    @DeleteMapping("/{studentId}")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable Long studentId) {
        studentService.deleteStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success("Student deleted successfully"));
    }

    @PostMapping("/{studentId}/profile-picture")
    public ResponseEntity<ApiResponse<StudentResponse>> uploadProfilePicture(
            @PathVariable Long studentId, @RequestParam("file") MultipartFile file) {
        StudentResponse response = studentService.uploadProfilePicture(studentId, file);
        return ResponseEntity.ok(ApiResponse.success("Profile picture updated", response));
    }
}
