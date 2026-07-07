package com.alumni.system.service.impl;

import com.alumni.system.dto.request.JobApplyRequest;
import com.alumni.system.dto.request.JobCreateRequest;
import com.alumni.system.dto.request.JobUpdateRequest;
import com.alumni.system.dto.response.JobApplicationResponse;
import com.alumni.system.dto.response.JobResponse;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.entity.Job;
import com.alumni.system.entity.JobApplication;
import com.alumni.system.entity.User;
import com.alumni.system.enums.ApplicationStatus;
import com.alumni.system.enums.JobStatus;
import com.alumni.system.enums.JobType;
import com.alumni.system.exception.DuplicateResourceException;
import com.alumni.system.exception.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import com.alumni.system.repository.JobApplicationRepository;
import com.alumni.system.repository.JobRepository;
import com.alumni.system.repository.UserRepository;
import com.alumni.system.service.JobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public JobResponse createJob(JobCreateRequest request, Long postedByUserId) {
        User poster = userRepository.findById(postedByUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", postedByUserId));

        Job job = Job.builder()
                .title(request.getTitle().trim())
                .companyName(request.getCompanyName().trim())
                .jobType(JobType.valueOf(request.getJobType().toUpperCase()))
                .location(request.getLocation())
                .description(request.getDescription())
                .requirements(request.getRequirements())
                .minExperience(request.getMinExperience())
                .salaryRange(request.getSalaryRange())
                .applicationDeadline(request.getApplicationDeadline())
                .postedBy(poster)
                .status(JobStatus.OPEN)
                .build();

        Job saved = jobRepository.save(job);
        log.info("Job posted: '{}' at {} (id={}) by user {}",
                saved.getTitle(), saved.getCompanyName(), saved.getJobId(), postedByUserId);

        return toResponse(saved, null);
    }

    @Override
    @Transactional(readOnly = true)
    public JobResponse getJobById(Long jobId, Long requestingUserId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        return toResponse(job, resolveMyApplicationStatus(jobId, requestingUserId));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<JobResponse> searchJobs(
            String keyword, String status, String jobType, Long requestingUserId, int page, int size) {
        JobStatus statusEnum = parseEnumOrNull(status, JobStatus.class);
        JobType typeEnum = parseEnumOrNull(jobType, JobType.class);

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        var jobPage = jobRepository.searchJobs(keyword, statusEnum, typeEnum, pageable);
        // Per-row lookup, same trade-off documented in EventServiceImpl.searchEvents:
        // page sizes here are small, so reusing the existing single-job lookup
        // logic per row is simpler and safer than maintaining a separate bulk
        // query path. Revisit if this endpoint sees high traffic.
        return PagedResponse.from(jobPage.map(j -> toResponse(j, resolveMyApplicationStatus(j.getJobId(), requestingUserId))));
    }

    @Override
    @Transactional
    public JobResponse updateJob(Long jobId, JobUpdateRequest request, Long requestingUserId, boolean isAdmin) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        enforceJobOwnership(job, requestingUserId, isAdmin);

        if (request.getTitle() != null) job.setTitle(request.getTitle().trim());
        if (request.getCompanyName() != null) job.setCompanyName(request.getCompanyName().trim());
        if (request.getJobType() != null) job.setJobType(JobType.valueOf(request.getJobType().toUpperCase()));
        if (request.getLocation() != null) job.setLocation(request.getLocation());
        if (request.getDescription() != null) job.setDescription(request.getDescription());
        if (request.getRequirements() != null) job.setRequirements(request.getRequirements());
        if (request.getMinExperience() != null) job.setMinExperience(request.getMinExperience());
        if (request.getSalaryRange() != null) job.setSalaryRange(request.getSalaryRange());
        if (request.getApplicationDeadline() != null) job.setApplicationDeadline(request.getApplicationDeadline());
        if (request.getStatus() != null) job.setStatus(JobStatus.valueOf(request.getStatus().toUpperCase()));

        Job saved = jobRepository.save(job);
        return toResponse(saved, null);
    }

    @Override
    @Transactional
    public void deleteJob(Long jobId, Long requestingUserId, boolean isAdmin) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        enforceJobOwnership(job, requestingUserId, isAdmin);

        // Explicit child-before-parent deletion — consistent with the fix
        // applied earlier in this project for Student/Alumni/Event deletes;
        // we do not rely solely on the DB's ON DELETE CASCADE.
        var applications = applicationRepository.findByJob_JobId(jobId);
        applicationRepository.deleteAll(applications);

        jobRepository.delete(job);
        log.info("Deleted job '{}' (id={}) and {} associated applications",
                job.getTitle(), jobId, applications.size());
    }

    @Override
    @Transactional
    public JobApplicationResponse applyToJob(Long jobId, Long studentUserId, JobApplyRequest request) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));
        User student = userRepository.findById(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", studentUserId));

        if (applicationRepository.existsByJob_JobIdAndStudent_UserId(jobId, studentUserId)) {
            throw new DuplicateResourceException("You have already applied to this job.");
        }

        if (job.getStatus() != JobStatus.OPEN) {
            throw new IllegalArgumentException(
                    "This job is no longer accepting applications (status: " + job.getStatus() + ").");
        }

        if (job.getApplicationDeadline() != null && job.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("The application deadline for this job has passed.");
        }

        JobApplication application = JobApplication.builder()
                .job(job)
                .student(student)
                .resumeUrl(request.getResumeUrl())
                .coverLetter(request.getCoverLetter())
                .status(ApplicationStatus.APPLIED)
                .build();

        JobApplication saved = applicationRepository.save(application);
        return toApplicationResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<JobApplicationResponse> getApplicantsForJob(
            Long jobId, Long requestingUserId, boolean isAdmin, int page, int size) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        enforceJobOwnership(job, requestingUserId, isAdmin);

        Pageable pageable = PageRequest.of(page, size, Sort.by("appliedAt").descending());
        var appPage = applicationRepository.findByJob_JobId(jobId, pageable);
        return PagedResponse.from(appPage.map(this::toApplicationResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<JobApplicationResponse> getMyApplications(Long studentUserId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("appliedAt").descending());
        var appPage = applicationRepository.findByStudent_UserId(studentUserId, pageable);
        return PagedResponse.from(appPage.map(this::toApplicationResponse));
    }

    @Override
    @Transactional
    public JobApplicationResponse updateApplicationStatus(Long applicationId, String status) {
        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Job application", "id", applicationId));

        ApplicationStatus statusEnum;
        try {
            statusEnum = ApplicationStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid application status. Must be one of: APPLIED, UNDER_REVIEW, SHORTLISTED, REJECTED, SELECTED.");
        }

        application.setStatus(statusEnum);
        JobApplication saved = applicationRepository.save(application);
        return toApplicationResponse(saved);
    }

    // ------------------------------------------------------------------

    private <E extends Enum<E>> E parseEnumOrNull(String value, Class<E> enumType) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(enumType, value.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid value '" + value + "' for " + enumType.getSimpleName() + ".");
        }
    }

    /**
     * Looks up the requesting user's own application status for one job, or
     * null if they haven't applied (or requestingUserId is null). Shared by
     * getJobById and searchJobs so the lookup logic lives in one place.
     */
    private String resolveMyApplicationStatus(Long jobId, Long requestingUserId) {
        if (requestingUserId == null) {
            return null;
        }
        return applicationRepository.findByJob_JobIdAndStudent_UserId(jobId, requestingUserId)
                .map(a -> a.getStatus().name())
                .orElse(null);
    }

    /**
     * Enforces that only an admin OR the alumnus who originally posted a
     * job may update it, delete it, or view its applicants. Without this
     * check, the role-level @PreAuthorize("hasAnyRole('ADMIN','ALUMNI')") on
     * the controller would let ANY alumnus manage or view applicant data for
     * a job posted by a DIFFERENT alumnus — which is both an unintended
     * write capability and, for getApplicantsForJob specifically, a real
     * exposure of other applicants' personal data (names, emails, resumes,
     * cover letters) to someone with no legitimate reason to see it.
     */
    private void enforceJobOwnership(Job job, Long requestingUserId, boolean isAdmin) {
        if (isAdmin) {
            return;
        }
        if (job.getPostedBy() == null || !job.getPostedBy().getUserId().equals(requestingUserId)) {
            throw new AccessDeniedException("You can only manage jobs you posted yourself.");
        }
    }

    private JobResponse toResponse(Job job, String myApplicationStatus) {
        long applicantCount = applicationRepository.countByJob_JobId(job.getJobId());

        return JobResponse.builder()
                .jobId(job.getJobId())
                .title(job.getTitle())
                .companyName(job.getCompanyName())
                .jobType(job.getJobType() != null ? job.getJobType().name() : null)
                .location(job.getLocation())
                .description(job.getDescription())
                .requirements(job.getRequirements())
                .minExperience(job.getMinExperience())
                .salaryRange(job.getSalaryRange())
                .applicationDeadline(job.getApplicationDeadline())
                .status(job.getStatus() != null ? job.getStatus().name() : null)
                .postedByUserId(job.getPostedBy() != null ? job.getPostedBy().getUserId() : null)
                .postedByName(
                        job.getPostedBy() != null
                                ? job.getPostedBy().getFirstName() + " " + job.getPostedBy().getLastName()
                                : null)
                .applicantCount(applicantCount)
                .myApplicationStatus(myApplicationStatus)
                .createdAt(job.getCreatedAt())
                .build();
    }

    private JobApplicationResponse toApplicationResponse(JobApplication application) {
        Job job = application.getJob();
        User student = application.getStudent();
        return JobApplicationResponse.builder()
                .applicationId(application.getApplicationId())
                .jobId(job.getJobId())
                .jobTitle(job.getTitle())
                .companyName(job.getCompanyName())
                .studentUserId(student.getUserId())
                .studentName(student.getFirstName() + " " + student.getLastName())
                .studentEmail(student.getEmail())
                .resumeUrl(application.getResumeUrl())
                .coverLetter(application.getCoverLetter())
                .status(application.getStatus().name())
                .appliedAt(application.getAppliedAt())
                .updatedAt(application.getUpdatedAt())
                .build();
    }
}
