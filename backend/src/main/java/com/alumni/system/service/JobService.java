package com.alumni.system.service;

import com.alumni.system.dto.request.JobApplyRequest;
import com.alumni.system.dto.request.JobCreateRequest;
import com.alumni.system.dto.request.JobUpdateRequest;
import com.alumni.system.dto.response.JobApplicationResponse;
import com.alumni.system.dto.response.JobResponse;
import com.alumni.system.dto.response.PagedResponse;

public interface JobService {

    JobResponse createJob(JobCreateRequest request, Long postedByUserId);

    JobResponse getJobById(Long jobId, Long requestingUserId);

    PagedResponse<JobResponse> searchJobs(String keyword, String status, String jobType, Long requestingUserId, int page, int size);

    /**
     * Updates a job. If {@code isAdmin} is false, the caller must be the
     * original poster — enforced server-side against {@code requestingUserId},
     * not assumed from the fact that the caller merely holds the ALUMNI role.
     */
    JobResponse updateJob(Long jobId, JobUpdateRequest request, Long requestingUserId, boolean isAdmin);

    /** Same ownership rule as {@link #updateJob} — see that method's Javadoc. */
    void deleteJob(Long jobId, Long requestingUserId, boolean isAdmin);

    JobApplicationResponse applyToJob(Long jobId, Long studentUserId, JobApplyRequest request);

    /**
     * Returns applicants for a job. Same ownership rule as {@link #updateJob}
     * — without it, any alumnus could view another alumnus's applicants'
     * personal data (names, emails, resumes, cover letters), which is a
     * real privacy exposure, not just an inconvenience.
     */
    PagedResponse<JobApplicationResponse> getApplicantsForJob(Long jobId, Long requestingUserId, boolean isAdmin, int page, int size);

    PagedResponse<JobApplicationResponse> getMyApplications(Long studentUserId, int page, int size);

    JobApplicationResponse updateApplicationStatus(Long applicationId, String status);
}
