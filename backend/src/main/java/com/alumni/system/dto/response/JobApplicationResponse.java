package com.alumni.system.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobApplicationResponse {

    private Long applicationId;
    private Long jobId;
    private String jobTitle;
    private String companyName;

    private Long studentUserId;
    private String studentName;
    private String studentEmail;

    private String resumeUrl;
    private String coverLetter;
    private String status;

    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;
}
