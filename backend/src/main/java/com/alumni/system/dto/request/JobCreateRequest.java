package com.alumni.system.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobCreateRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200)
    private String title;

    @NotBlank(message = "Company name is required")
    @Size(max = 150)
    private String companyName;

    @NotBlank(message = "Job type is required")
    @Pattern(regexp = "FULL_TIME|PART_TIME|INTERNSHIP|CONTRACT|REMOTE", message = "Invalid job type")
    private String jobType;

    private String location;

    @NotBlank(message = "Description is required")
    @Size(max = 5000)
    private String description;

    private String requirements;

    @DecimalMin("0.0")
    private BigDecimal minExperience;

    private String salaryRange;

    @Future(message = "Application deadline must be in the future")
    private LocalDate applicationDeadline;
}
