package com.alumni.system.controller;

import com.alumni.system.dto.request.JobApplyRequest;
import com.alumni.system.dto.response.ApiResponse;
import com.alumni.system.dto.response.JobApplicationResponse;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.security.UserPrincipal;
import com.alumni.system.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/student/jobs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class StudentJobController {

    private final JobService jobService;

    @PostMapping("/{jobId}/apply")
    public ResponseEntity<ApiResponse<JobApplicationResponse>> applyToJob(
            @PathVariable Long jobId,
            @Valid @RequestBody JobApplyRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        JobApplicationResponse response = jobService.applyToJob(jobId, principal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Application submitted successfully", response));
    }

    @GetMapping("/my-applications")
    public ResponseEntity<ApiResponse<PagedResponse<JobApplicationResponse>>> getMyApplications(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<JobApplicationResponse> response =
                jobService.getMyApplications(principal.getUserId(), page, size);
        return ResponseEntity.ok(ApiResponse.success("Your applications retrieved", response));
    }
}
