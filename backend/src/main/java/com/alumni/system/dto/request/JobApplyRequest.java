package com.alumni.system.dto.request;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobApplyRequest {

    /** Optional — applicant may already have a resume on file from a previous application. */
    private String resumeUrl;

    @Size(max = 3000)
    private String coverLetter;
}
