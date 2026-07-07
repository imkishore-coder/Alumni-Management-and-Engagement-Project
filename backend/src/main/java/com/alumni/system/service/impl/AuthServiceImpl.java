package com.alumni.system.service.impl;

import com.alumni.system.dto.request.*;
import com.alumni.system.dto.response.ApiResponse;
import com.alumni.system.dto.response.AuthResponse;
import com.alumni.system.dto.response.UserSummaryResponse;
import com.alumni.system.entity.Alumni;
import com.alumni.system.entity.Role;
import com.alumni.system.entity.Student;
import com.alumni.system.entity.User;
import com.alumni.system.enums.RoleName;
import com.alumni.system.exception.AuthenticationFailedException;
import com.alumni.system.exception.DuplicateResourceException;
import com.alumni.system.exception.InvalidTokenException;
import com.alumni.system.exception.ResourceNotFoundException;
import com.alumni.system.repository.AlumniRepository;
import com.alumni.system.repository.RoleRepository;
import com.alumni.system.repository.StudentRepository;
import com.alumni.system.repository.UserRepository;
import com.alumni.system.security.UserPrincipal;
import com.alumni.system.security.jwt.JwtUtil;
import com.alumni.system.service.AuthService;
import com.alumni.system.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private static final int RESET_TOKEN_VALID_MINUTES = 30;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final AlumniRepository alumniRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;

    @Override
    @Transactional
    public ApiResponse<Void> register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "An account with email '" + request.getEmail() + "' already exists.");
        }

        RoleName roleName;
        try {
            roleName = RoleName.valueOf(request.getRole().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Role must be either STUDENT or ALUMNI.");
        }
        if (roleName == RoleName.ADMIN) {
            // Defense in depth: also blocked by @Pattern on the DTO, but a
            // service-layer guard means this rule survives even if the DTO
            // validation is ever loosened.
            throw new IllegalArgumentException("Self-registration as ADMIN is not permitted.");
        }

        Role role = roleRepository.findByRoleName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", roleName));

        String verificationToken = UUID.randomUUID().toString();

        User user = User.builder()
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .role(role)
                .isActive(true)
                .isEmailVerified(false)
                .verificationToken(verificationToken)
                .build();

        User savedUser = userRepository.save(user);

        if (roleName == RoleName.STUDENT) {
            validateStudentFields(request);
            Student student = Student.builder()
                    .user(savedUser)
                    .department(request.getDepartment())
                    .course(request.getCourse())
                    .currentYear(request.getCurrentYear())
                    .expectedGraduationYear(Year.of(request.getExpectedGraduationYear()))
                    .profileCompletionPct(calculateInitialCompletion(request))
                    .build();
            studentRepository.save(student);
        } else {
            validateAlumniFields(request);
            Alumni alumni = Alumni.builder()
                    .user(savedUser)
                    .department(request.getDepartment())
                    .course(request.getCourse())
                    .graduationYear(Year.of(request.getGraduationYear()))
                    .currentCompany(request.getCurrentCompany())
                    .jobTitle(request.getJobTitle())
                    .yearsOfExperience(BigDecimal.ZERO)
                    .isMentor(false)
                    .isVerified(false)
                    .build();
            alumniRepository.save(alumni);
        }

        // Email verification is optional per spec — failure to send must
        // never fail the registration transaction itself.
        emailService.sendVerificationEmail(savedUser.getEmail(), savedUser.getFirstName(), verificationToken);

        log.info("New {} account registered: {}", roleName, savedUser.getEmail());

        return ApiResponse.success(
                "Registration successful. Please check your email to verify your account.");
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new AuthenticationFailedException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AuthenticationFailedException("Invalid email or password");
        }

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new AuthenticationFailedException(
                    "This account has been deactivated. Please contact the administrator.");
        }

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        UserPrincipal principal = new UserPrincipal(user);
        String accessToken = jwtUtil.generateAccessToken(principal);
        String refreshToken = jwtUtil.generateRefreshToken(principal);

        return buildAuthResponse(user, accessToken, refreshToken);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse refreshToken(RefreshTokenRequest request) {

        String token = request.getRefreshToken();

        if (!jwtUtil.validateToken(token)) {
            throw new InvalidTokenException("Refresh token is invalid or has expired. Please log in again.");
        }

        Long userId = jwtUtil.getUserIdFromToken(token);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new AuthenticationFailedException("This account has been deactivated.");
        }

        UserPrincipal principal = new UserPrincipal(user);
        String newAccessToken = jwtUtil.generateAccessToken(principal);
        String newRefreshToken = jwtUtil.generateRefreshToken(principal);

        return buildAuthResponse(user, newAccessToken, newRefreshToken);
    }

    @Override
    @Transactional
    public ApiResponse<Void> verifyEmail(String token) {

        if (!StringUtils.hasText(token)) {
            throw new InvalidTokenException("Verification token is missing.");
        }

        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new InvalidTokenException("Invalid or already-used verification link."));

        user.setIsEmailVerified(true);
        user.setVerificationToken(null);
        userRepository.save(user);

        emailService.sendWelcomeEmail(user.getEmail(), user.getFirstName());

        return ApiResponse.success("Email verified successfully. You can now log in.");
    }

    @Override
    @Transactional
    public ApiResponse<Void> forgotPassword(ForgotPasswordRequest request) {

        // Deliberately return the same success message whether or not the
        // email exists, so this endpoint cannot be used to enumerate which
        // email addresses are registered in the system.
        userRepository.findByEmailIgnoreCase(request.getEmail().trim()).ifPresent(user -> {
            String resetToken = UUID.randomUUID().toString();
            user.setResetToken(resetToken);
            user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(RESET_TOKEN_VALID_MINUTES));
            userRepository.save(user);
            emailService.sendPasswordResetEmail(user.getEmail(), user.getFirstName(), resetToken);
        });

        return ApiResponse.success(
                "If an account exists for that email, a password reset link has been sent.");
    }

    @Override
    @Transactional
    public ApiResponse<Void> resetPassword(ResetPasswordRequest request) {

        User user = userRepository.findByResetToken(request.getToken())
                .orElseThrow(() -> new InvalidTokenException("Invalid or already-used reset link."));

        if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new InvalidTokenException("This reset link has expired. Please request a new one.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);

        log.info("Password reset completed for user: {}", user.getEmail());

        return ApiResponse.success("Password has been reset successfully. Please log in with your new password.");
    }

    // ------------------------------------------------------------------
    // Private helpers
    // ------------------------------------------------------------------

    private AuthResponse buildAuthResponse(User user, String accessToken, String refreshToken) {
        UserSummaryResponse summary = UserSummaryResponse.builder()
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole().getRoleName().name())
                .profilePictureUrl(user.getProfilePictureUrl())
                .emailVerified(Boolean.TRUE.equals(user.getIsEmailVerified()))
                .build();

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .user(summary)
                .build();
    }

    private void validateStudentFields(RegisterRequest request) {
        if (request.getCurrentYear() == null) {
            throw new IllegalArgumentException("Current year is required for student registration.");
        }
        if (request.getExpectedGraduationYear() == null) {
            throw new IllegalArgumentException("Expected graduation year is required for student registration.");
        }
    }

    private void validateAlumniFields(RegisterRequest request) {
        if (request.getGraduationYear() == null) {
            throw new IllegalArgumentException("Graduation year is required for alumni registration.");
        }
    }

    private int calculateInitialCompletion(RegisterRequest request) {
        // Base fields (name, email, department, course, year) are already
        // provided at registration — this seeds a non-zero starting point so
        // the student dashboard's "profile completion" widget doesn't show
        // a discouraging 0% immediately after signup.
        int score = 40;
        if (StringUtils.hasText(request.getCourse())) score += 10;
        return score;
    }
}
