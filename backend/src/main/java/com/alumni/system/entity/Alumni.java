package com.alumni.system.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Year;

/**
 * Maps to the {@code alumni} table. Linked 1:1 to {@link User} via user_id.
 * Created at registration time when the chosen role is ALUMNI.
 */
@Entity
@Table(name = "alumni")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Alumni {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "alumni_id")
    private Long alumniId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "roll_number")
    private String rollNumber;

    @Column(name = "department", nullable = false)
    private String department;

    @Column(name = "course")
    private String course;

    @Column(name = "graduation_year", nullable = false)
    private Year graduationYear;

    @Column(name = "current_company")
    private String currentCompany;

    @Column(name = "job_title")
    private String jobTitle;

    @Column(name = "years_of_experience")
    private BigDecimal yearsOfExperience;

    @Column(name = "industry")
    private String industry;

    @Column(name = "skills", columnDefinition = "TEXT")
    private String skills;

    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Column(name = "linkedin_url")
    private String linkedinUrl;

    @Column(name = "github_url")
    private String githubUrl;

    @Column(name = "is_mentor")
    private Boolean isMentor;

    @Column(name = "mentor_bio", columnDefinition = "TEXT")
    private String mentorBio;

    @Column(name = "is_verified")
    private Boolean isVerified;

    @CreationTimestamp
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (isMentor == null) {
            isMentor = false;
        }
        if (isVerified == null) {
            isVerified = false;
        }
        if (yearsOfExperience == null) {
            yearsOfExperience = BigDecimal.ZERO;
        }
    }
}
