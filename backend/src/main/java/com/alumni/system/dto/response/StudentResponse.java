package com.alumni.system.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentResponse {

    private Long studentId;
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String profilePictureUrl;

    @JsonProperty("isActive")
    private boolean isActive;

    private boolean emailVerified;

    private String rollNumber;
    private String department;
    private String course;
    private Integer currentYear;
    private Integer expectedGraduationYear;
    private BigDecimal cgpa;
    private String skills;
    private String bio;
    private String linkedinUrl;
    private String githubUrl;
    private Integer profileCompletionPct;

    private LocalDateTime createdAt;
}
