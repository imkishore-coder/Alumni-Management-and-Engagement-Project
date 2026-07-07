package com.alumni.system.service.impl;

import com.alumni.system.dto.request.AdminCreateStudentRequest;
import com.alumni.system.dto.request.StudentUpdateRequest;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.dto.response.StudentResponse;
import com.alumni.system.entity.Role;
import com.alumni.system.entity.Student;
import com.alumni.system.entity.User;
import com.alumni.system.enums.RoleName;
import com.alumni.system.exception.DuplicateResourceException;
import com.alumni.system.exception.ResourceNotFoundException;
import com.alumni.system.repository.RoleRepository;
import com.alumni.system.repository.StudentRepository;
import com.alumni.system.repository.UserRepository;
import com.alumni.system.service.FileStorageService;
import com.alumni.system.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.Year;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public StudentResponse createStudent(AdminCreateStudentRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "An account with email '" + request.getEmail() + "' already exists.");
        }
        if (studentRepository.existsByRollNumber(request.getRollNumber())) {
            throw new DuplicateResourceException(
                    "A student with roll number '" + request.getRollNumber() + "' already exists.");
        }

        Role studentRole = roleRepository.findByRoleName(RoleName.STUDENT)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", RoleName.STUDENT));

        // Admin-created accounts are pre-verified — the admin is vouching
        // for the identity, so there's no need to make them click an email link.
        User user = User.builder()
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .role(studentRole)
                .isActive(true)
                .isEmailVerified(true)
                .build();
        User savedUser = userRepository.save(user);

        Student student = Student.builder()
                .user(savedUser)
                .rollNumber(request.getRollNumber())
                .department(request.getDepartment())
                .course(request.getCourse())
                .currentYear(request.getCurrentYear())
                .expectedGraduationYear(Year.of(request.getExpectedGraduationYear()))
                .profileCompletionPct(40)
                .build();
        Student savedStudent = studentRepository.save(student);

        log.info("Admin created student account: {} ({})", savedUser.getEmail(), request.getRollNumber());

        return toResponse(savedStudent);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));
        return toResponse(student);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentByUserId(Long userId) {
        Student student = studentRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile", "userId", userId));
        return toResponse(student);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<StudentResponse> searchStudents(String keyword, String department, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("studentId").descending());
        var studentPage = studentRepository.searchStudents(keyword, department, pageable);
        return PagedResponse.from(studentPage.map(this::toResponse));
    }

    @Override
    @Transactional
    public StudentResponse updateStudent(Long studentId, StudentUpdateRequest request) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        User user = student.getUser();

        if (StringUtils.hasText(request.getFirstName())) {
            user.setFirstName(request.getFirstName().trim());
        }
        if (StringUtils.hasText(request.getLastName())) {
            user.setLastName(request.getLastName().trim());
        }
        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }
        userRepository.save(user);

        if (StringUtils.hasText(request.getDepartment())) {
            student.setDepartment(request.getDepartment());
        }
        if (request.getCourse() != null) {
            student.setCourse(request.getCourse());
        }
        if (request.getCurrentYear() != null) {
            student.setCurrentYear(request.getCurrentYear());
        }
        if (request.getExpectedGraduationYear() != null) {
            student.setExpectedGraduationYear(Year.of(request.getExpectedGraduationYear()));
        }
        if (request.getCgpa() != null) {
            student.setCgpa(request.getCgpa());
        }
        if (request.getSkills() != null) {
            student.setSkills(request.getSkills());
        }
        if (request.getBio() != null) {
            student.setBio(request.getBio());
        }
        if (request.getLinkedinUrl() != null) {
            student.setLinkedinUrl(request.getLinkedinUrl());
        }
        if (request.getGithubUrl() != null) {
            student.setGithubUrl(request.getGithubUrl());
        }

        student.setProfileCompletionPct(calculateCompletion(student));

        Student saved = studentRepository.save(student);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        Long userId = student.getUser().getUserId();
        String picUrl = student.getUser().getProfilePictureUrl();

        // Explicitly delete the Student row first, then the User row. The
        // database schema also defines ON DELETE CASCADE on students.user_id,
        // so deleting only the User would likely work too — but relying on
        // that here would make correctness depend on the DB vendor's FK
        // behavior rather than on code we control. Deleting both rows
        // explicitly, in dependency order, inside this @Transactional method
        // is correct regardless of how (or whether) the DB enforces cascade.
        studentRepository.delete(student);
        userRepository.deleteById(userId);

        if (StringUtils.hasText(picUrl)) {
            fileStorageService.deleteFile(picUrl);
        }

        log.info("Deleted student account (studentId={}, userId={})", studentId, userId);
    }

    @Override
    @Transactional
    public StudentResponse uploadProfilePicture(Long studentId, MultipartFile file) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        String oldPicUrl = student.getUser().getProfilePictureUrl();

        String newPicUrl = fileStorageService.storeFile(file, "profile-pictures");
        student.getUser().setProfilePictureUrl(newPicUrl);
        userRepository.save(student.getUser());

        if (StringUtils.hasText(oldPicUrl)) {
            fileStorageService.deleteFile(oldPicUrl);
        }

        student.setProfileCompletionPct(calculateCompletion(student));
        Student saved = studentRepository.save(student);

        return toResponse(saved);
    }

    // ------------------------------------------------------------------

    private int calculateCompletion(Student student) {
        int score = 20; // base: name + email always present
        if (StringUtils.hasText(student.getDepartment())) score += 10;
        if (StringUtils.hasText(student.getCourse())) score += 10;
        if (student.getCgpa() != null) score += 10;
        if (StringUtils.hasText(student.getSkills())) score += 15;
        if (StringUtils.hasText(student.getBio())) score += 10;
        if (StringUtils.hasText(student.getUser().getProfilePictureUrl())) score += 15;
        if (StringUtils.hasText(student.getLinkedinUrl()) || StringUtils.hasText(student.getGithubUrl())) score += 10;
        return Math.min(score, 100);
    }

    private StudentResponse toResponse(Student student) {
        User user = student.getUser();
        return StudentResponse.builder()
                .studentId(student.getStudentId())
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .profilePictureUrl(user.getProfilePictureUrl())
                .isActive(Boolean.TRUE.equals(user.getIsActive()))
                .emailVerified(Boolean.TRUE.equals(user.getIsEmailVerified()))
                .rollNumber(student.getRollNumber())
                .department(student.getDepartment())
                .course(student.getCourse())
                .currentYear(student.getCurrentYear())
                .expectedGraduationYear(
                        student.getExpectedGraduationYear() != null
                                ? student.getExpectedGraduationYear().getValue()
                                : null)
                .cgpa(student.getCgpa())
                .skills(student.getSkills())
                .bio(student.getBio())
                .linkedinUrl(student.getLinkedinUrl())
                .githubUrl(student.getGithubUrl())
                .profileCompletionPct(student.getProfileCompletionPct())
                .createdAt(student.getCreatedAt())
                .build();
    }
}
