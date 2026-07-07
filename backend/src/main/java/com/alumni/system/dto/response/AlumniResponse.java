package com.alumni.system.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * NOTE on the @JsonProperty annotations below: for a primitive boolean field
 * already named with an "is" prefix (e.g. isActive), Lombok generates a
 * getter of the SAME name (isActive()) rather than doubling it. Jackson then
 * derives the JSON property name from that GETTER METHOD NAME by stripping
 * "is" and decapitalizing — producing "active", not "isActive" — regardless
 * of what the underlying field was called. Without the explicit
 * @JsonProperty override below, the JSON key the frontend receives would
 * silently differ from the Java field name, which is the exact "isActive"
 * spelling the frontend pages in this project were written to expect.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlumniResponse {

    private Long alumniId;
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
    private Integer graduationYear;
    private String currentCompany;
    private String jobTitle;
    private BigDecimal yearsOfExperience;
    private String industry;
    private String skills;
    private String bio;
    private String linkedinUrl;
    private String githubUrl;

    @JsonProperty("isMentor")
    private boolean isMentor;

    private String mentorBio;

    @JsonProperty("isVerified")
    private boolean isVerified;

    private LocalDateTime createdAt;
}
