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

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlumniUpdateRequest {

    @Size(max = 50)
    private String firstName;

    @Size(max = 50)
    private String lastName;

    @Pattern(regexp = "^$|^[0-9+\\-\\s()]{7,20}$", message = "Phone number format is invalid")
    private String phoneNumber;

    private String department;

    private String course;

    private Integer graduationYear;

    private String currentCompany;

    private String jobTitle;

    @DecimalMin("0.0")
    private BigDecimal yearsOfExperience;

    private String industry;

    /** Comma-separated skills list. */
    private String skills;

    @Size(max = 2000)
    private String bio;

    private String linkedinUrl;

    private String githubUrl;

    private Boolean isMentor;

    @Size(max = 2000)
    private String mentorBio;
}
