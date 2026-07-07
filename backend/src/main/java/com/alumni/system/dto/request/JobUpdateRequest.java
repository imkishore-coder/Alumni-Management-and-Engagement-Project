package com.alumni.system.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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
public class JobUpdateRequest {

    @Size(max = 200)
    private String title;

    @Size(max = 150)
    private String companyName;

    @Pattern(regexp = "FULL_TIME|PART_TIME|INTERNSHIP|CONTRACT|REMOTE", message = "Invalid job type")
    private String jobType;

    private String location;

    @Size(max = 5000)
    private String description;

    private String requirements;

    @DecimalMin("0.0")
    private BigDecimal minExperience;

    private String salaryRange;

    private LocalDate applicationDeadline;

    @Pattern(regexp = "OPEN|CLOSED|EXPIRED", message = "Invalid job status")
    private String status;
}
