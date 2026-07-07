package com.alumni.system.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Public-directory view of an alumni profile, intentionally narrower than
 * {@link AlumniResponse}. Deliberately OMITS direct contact details (email,
 * phone number) — those stay reserved for admin views and the alumnus's own
 * self-view via {@code AlumniSelfController}.
 * <p>
 * Rationale: a networking directory that any logged-in student or alumnus
 * can browse is a fundamentally different privacy context than an admin
 * management screen. Surfacing professional/profile info (company, role,
 * skills, bio, links) supports discovery and connection requests; surfacing
 * raw email/phone to every browsing user does not, and isn't something an
 * alumnus consented to by joining the network.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlumniDirectoryResponse {

    private Long alumniId;
    private Long userId;
    private String firstName;
    private String lastName;
    private String profilePictureUrl;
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
}
