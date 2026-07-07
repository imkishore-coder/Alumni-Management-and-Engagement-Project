package com.alumni.system.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Payload for POST /auth/register.
 * <p>
 * {@code role} must be either STUDENT or ALUMNI — registering directly as
 * ADMIN through the public endpoint is intentionally disallowed; admin
 * accounts are seeded directly or created by an existing admin.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name must not exceed 50 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name must not exceed 50 characters")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    @Size(max = 120)
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    @Pattern(
        regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$",
        message = "Password must contain at least one letter and one number"
    )
    private String password;

    @Pattern(regexp = "^$|^[0-9+\\-\\s()]{7,20}$", message = "Phone number format is invalid")
    private String phoneNumber;

    @NotBlank(message = "Role is required")
    @Pattern(regexp = "STUDENT|ALUMNI", message = "Role must be either STUDENT or ALUMNI")
    private String role;

    // --- Role-specific fields, validated conditionally in the service layer ---

    @NotBlank(message = "Department is required")
    private String department;

    private String course;

    /** Required for STUDENT role. */
    private Integer currentYear;

    /** Required for STUDENT role. */
    private Integer expectedGraduationYear;

    /** Required for ALUMNI role. */
    private Integer graduationYear;

    /** Optional for ALUMNI role. */
    private String currentCompany;

    private String jobTitle;
}
