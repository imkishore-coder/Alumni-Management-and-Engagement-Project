package com.alumni.system.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Used to update a student's profile — by an Admin (any field, any student)
 * or by the student themselves (their own profile, via the student-facing
 * endpoint that reuses this same DTO).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentUpdateRequest {

    @Size(max = 50)
    private String firstName;

    @Size(max = 50)
    private String lastName;

    @Pattern(regexp = "^$|^[0-9+\\-\\s()]{7,20}$", message = "Phone number format is invalid")
    private String phoneNumber;

    private String department;

    private String course;

    @Min(1) @Max(6)
    private Integer currentYear;

    private Integer expectedGraduationYear;

    @DecimalMin("0.0") @DecimalMax("10.0")
    private BigDecimal cgpa;

    /** Comma-separated skills list, e.g. "Java,React,SQL". */
    private String skills;

    @Size(max = 2000)
    private String bio;

    private String linkedinUrl;

    private String githubUrl;
}
