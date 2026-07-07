package com.alumni.system.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.time.Year;
import java.math.BigDecimal;

/**
 * Maps to the {@code students} table. Linked 1:1 to {@link User} via
 * user_id. Created at registration time when the chosen role is STUDENT.
 */
@Entity
@Table(name = "students")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    private Long studentId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "roll_number", unique = true)
    private String rollNumber;

    @Column(name = "department", nullable = false)
    private String department;

    @Column(name = "course")
    private String course;

    @Column(name = "current_year")
    private Integer currentYear;

    @Column(name = "expected_graduation_year")
    private Year expectedGraduationYear;

    @Column(name = "cgpa")
    private BigDecimal cgpa;

    /** Comma-separated skill list, e.g. "Java,Spring Boot,React". */
    @Column(name = "skills", columnDefinition = "TEXT")
    private String skills;

    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Column(name = "linkedin_url")
    private String linkedinUrl;

    @Column(name = "github_url")
    private String githubUrl;

    @Column(name = "profile_completion_pct")
    private Integer profileCompletionPct;

    @CreationTimestamp
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (profileCompletionPct == null) {
            profileCompletionPct = 0;
        }
    }
}
