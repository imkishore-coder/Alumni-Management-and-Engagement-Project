package com.alumni.system.repository;

import com.alumni.system.entity.Job;
import com.alumni.system.enums.JobStatus;
import com.alumni.system.enums.JobType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JobRepository extends JpaRepository<Job, Long> {

    long countByStatus(JobStatus status);

    @Query("SELECT j FROM Job j WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           " LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           " LOWER(j.companyName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:status IS NULL OR j.status = :status) " +
           "AND (:jobType IS NULL OR j.jobType = :jobType)")
    Page<Job> searchJobs(
            @Param("keyword") String keyword,
            @Param("status") JobStatus status,
            @Param("jobType") JobType jobType,
            Pageable pageable);

    Page<Job> findByPostedBy_UserId(Long userId, Pageable pageable);
}

