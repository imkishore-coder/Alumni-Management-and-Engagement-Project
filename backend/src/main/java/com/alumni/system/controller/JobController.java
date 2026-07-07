package com.alumni.system.controller;

import com.alumni.system.dto.request.JobCreateRequest;
import com.alumni.system.dto.request.JobUpdateRequest;
import com.alumni.system.dto.response.*;
import com.alumni.system.security.UserPrincipal;
import com.alumni.system.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Job posting management. Both Admin and Alumni can post/manage jobs per
 * the spec ("Alumni Features > Job Posting" and "Admin Features > Job
 * Management"), so this lives outside /admin/** and uses @PreAuthorize
 * directly rather than the URL-pattern role rule.
 */
@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ALUMNI')")
    public ResponseEntity<ApiResponse<JobResponse>> createJob(
            @Valid @RequestBody JobCreateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        JobResponse response = jobService.createJob(request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Job posted successfully", response));
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<ApiResponse<JobResponse>> getJob(
            @PathVariable Long jobId, @AuthenticationPrincipal UserPrincipal principal) {
        JobResponse response = jobService.getJobById(jobId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Job retrieved", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<JobResponse>>> searchJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String jobType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserPrincipal principal) {
        PagedResponse<JobResponse> response =
                jobService.searchJobs(keyword, status, jobType, principal.getUserId(), page, size);
        return ResponseEntity.ok(ApiResponse.success("Jobs retrieved", response));
    }

    @PutMapping("/{jobId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ALUMNI')")
    public ResponseEntity<ApiResponse<JobResponse>> updateJob(
            @PathVariable Long jobId, @Valid @RequestBody JobUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        JobResponse response = jobService.updateJob(
                jobId, request, principal.getUserId(), "ADMIN".equals(principal.getRoleName()));
        return ResponseEntity.ok(ApiResponse.success("Job updated successfully", response));
    }

    @DeleteMapping("/{jobId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ALUMNI')")
    public ResponseEntity<ApiResponse<Void>> deleteJob(
            @PathVariable Long jobId, @AuthenticationPrincipal UserPrincipal principal) {
        jobService.deleteJob(jobId, principal.getUserId(), "ADMIN".equals(principal.getRoleName()));
        return ResponseEntity.ok(ApiResponse.success("Job deleted successfully"));
    }

    @GetMapping("/{jobId}/applicants")
    @PreAuthorize("hasAnyRole('ADMIN', 'ALUMNI')")
    public ResponseEntity<ApiResponse<PagedResponse<JobApplicationResponse>>> getApplicants(
            @PathVariable Long jobId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserPrincipal principal) {
        PagedResponse<JobApplicationResponse> response = jobService.getApplicantsForJob(
                jobId, principal.getUserId(), "ADMIN".equals(principal.getRoleName()), page, size);
        return ResponseEntity.ok(ApiResponse.success("Applicants retrieved", response));
    }

    @PatchMapping("/applications/{applicationId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'ALUMNI')")
    public ResponseEntity<ApiResponse<JobApplicationResponse>> updateApplicationStatus(
            @PathVariable Long applicationId, @RequestParam String status) {
        JobApplicationResponse response = jobService.updateApplicationStatus(applicationId, status);
        return ResponseEntity.ok(ApiResponse.success("Application status updated", response));
    }
}
