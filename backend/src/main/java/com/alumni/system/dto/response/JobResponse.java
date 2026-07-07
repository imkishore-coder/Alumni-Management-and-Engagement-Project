package com.alumni.system.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobResponse {

    private Long jobId;
    private String title;
    private String companyName;
    private String jobType;
    private String location;
    private String description;
    private String requirements;
    private BigDecimal minExperience;
    private String salaryRange;
    private LocalDate applicationDeadline;
    private String status;

    private Long postedByUserId;
    private String postedByName;

    private long applicantCount;

    /** Populated only when the requesting user has applied — their own application status. */
    private String myApplicationStatus;

    private LocalDateTime createdAt;
}
