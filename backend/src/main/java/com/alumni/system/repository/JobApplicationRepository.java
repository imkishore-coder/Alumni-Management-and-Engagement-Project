package com.alumni.system.repository;

import com.alumni.system.entity.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    boolean existsByJob_JobIdAndStudent_UserId(Long jobId, Long studentUserId);

    Optional<JobApplication> findByJob_JobIdAndStudent_UserId(Long jobId, Long studentUserId);

    Page<JobApplication> findByJob_JobId(Long jobId, Pageable pageable);

    List<JobApplication> findByJob_JobId(Long jobId);

    Page<JobApplication> findByStudent_UserId(Long studentUserId, Pageable pageable);

    long countByJob_JobId(Long jobId);
}
