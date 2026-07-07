package com.alumni.system.service.impl;

import com.alumni.system.dto.request.AdminCreateAlumniRequest;
import com.alumni.system.dto.request.AlumniUpdateRequest;
import com.alumni.system.dto.response.AlumniResponse;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.entity.Alumni;
import com.alumni.system.entity.Role;
import com.alumni.system.entity.User;
import com.alumni.system.enums.RoleName;
import com.alumni.system.exception.DuplicateResourceException;
import com.alumni.system.exception.ResourceNotFoundException;
import com.alumni.system.repository.AlumniRepository;
import com.alumni.system.repository.RoleRepository;
import com.alumni.system.repository.UserRepository;
import com.alumni.system.service.AlumniService;
import com.alumni.system.service.FileStorageService;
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

import java.math.BigDecimal;
import java.time.Year;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlumniServiceImpl implements AlumniService {

    private final AlumniRepository alumniRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public AlumniResponse createAlumni(AdminCreateAlumniRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "An account with email '" + request.getEmail() + "' already exists.");
        }

        Role alumniRole = roleRepository.findByRoleName(RoleName.ALUMNI)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", RoleName.ALUMNI));

        User user = User.builder()
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .role(alumniRole)
                .isActive(true)
                .isEmailVerified(true)
                .build();
        User savedUser = userRepository.save(user);

        Alumni alumni = Alumni.builder()
                .user(savedUser)
                .rollNumber(request.getRollNumber())
                .department(request.getDepartment())
                .course(request.getCourse())
                .graduationYear(Year.of(request.getGraduationYear()))
                .currentCompany(request.getCurrentCompany())
                .jobTitle(request.getJobTitle())
                .yearsOfExperience(BigDecimal.ZERO)
                .isMentor(false)
                .isVerified(true) // admin-created, so already verified
                .build();
        Alumni savedAlumni = alumniRepository.save(alumni);

        log.info("Admin created alumni account: {}", savedUser.getEmail());

        return toResponse(savedAlumni);
    }

    @Override
    @Transactional(readOnly = true)
    public AlumniResponse getAlumniById(Long alumniId) {
        Alumni alumni = alumniRepository.findById(alumniId)
                .orElseThrow(() -> new ResourceNotFoundException("Alumni", "id", alumniId));
        return toResponse(alumni);
    }

    @Override
    @Transactional(readOnly = true)
    public AlumniResponse getAlumniByUserId(Long userId) {
        Alumni alumni = alumniRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Alumni profile", "userId", userId));
        return toResponse(alumni);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AlumniResponse> searchAlumni(
            String keyword, String department, Integer graduationYear, int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("alumniId").descending());
        Year year = graduationYear != null ? Year.of(graduationYear) : null;
        var alumniPage = alumniRepository.searchAlumni(keyword, department, year, pageable);
        return PagedResponse.from(alumniPage.map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AlumniResponse> getMentors(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("alumniId").descending());
        var mentorPage = alumniRepository.findAllMentors(pageable);
        return PagedResponse.from(mentorPage.map(this::toResponse));
    }

    @Override
    @Transactional
    public AlumniResponse updateAlumni(Long alumniId, AlumniUpdateRequest request) {
        Alumni alumni = alumniRepository.findById(alumniId)
                .orElseThrow(() -> new ResourceNotFoundException("Alumni", "id", alumniId));

        User user = alumni.getUser();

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
            alumni.setDepartment(request.getDepartment());
        }
        if (request.getCourse() != null) {
            alumni.setCourse(request.getCourse());
        }
        if (request.getGraduationYear() != null) {
            alumni.setGraduationYear(Year.of(request.getGraduationYear()));
        }
        if (request.getCurrentCompany() != null) {
            alumni.setCurrentCompany(request.getCurrentCompany());
        }
        if (request.getJobTitle() != null) {
            alumni.setJobTitle(request.getJobTitle());
        }
        if (request.getYearsOfExperience() != null) {
            alumni.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getIndustry() != null) {
            alumni.setIndustry(request.getIndustry());
        }
        if (request.getSkills() != null) {
            alumni.setSkills(request.getSkills());
        }
        if (request.getBio() != null) {
            alumni.setBio(request.getBio());
        }
        if (request.getLinkedinUrl() != null) {
            alumni.setLinkedinUrl(request.getLinkedinUrl());
        }
        if (request.getGithubUrl() != null) {
            alumni.setGithubUrl(request.getGithubUrl());
        }
        if (request.getIsMentor() != null) {
            alumni.setIsMentor(request.getIsMentor());
        }
        if (request.getMentorBio() != null) {
            alumni.setMentorBio(request.getMentorBio());
        }

        Alumni saved = alumniRepository.save(alumni);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteAlumni(Long alumniId) {
        Alumni alumni = alumniRepository.findById(alumniId)
                .orElseThrow(() -> new ResourceNotFoundException("Alumni", "id", alumniId));

        Long userId = alumni.getUser().getUserId();
        String picUrl = alumni.getUser().getProfilePictureUrl();

        // See the matching comment in StudentServiceImpl.deleteStudent: we
        // delete the Alumni row explicitly before the User row rather than
        // relying on the database's ON DELETE CASCADE alone, so correctness
        // doesn't depend on DB vendor behavior.
        alumniRepository.delete(alumni);
        userRepository.deleteById(userId);

        if (StringUtils.hasText(picUrl)) {
            fileStorageService.deleteFile(picUrl);
        }

        log.info("Deleted alumni account (alumniId={}, userId={})", alumniId, userId);
    }

    @Override
    @Transactional
    public AlumniResponse uploadProfilePicture(Long alumniId, MultipartFile file) {
        Alumni alumni = alumniRepository.findById(alumniId)
                .orElseThrow(() -> new ResourceNotFoundException("Alumni", "id", alumniId));

        String oldPicUrl = alumni.getUser().getProfilePictureUrl();
        String newPicUrl = fileStorageService.storeFile(file, "profile-pictures");

        alumni.getUser().setProfilePictureUrl(newPicUrl);
        userRepository.save(alumni.getUser());

        if (StringUtils.hasText(oldPicUrl)) {
            fileStorageService.deleteFile(oldPicUrl);
        }

        return toResponse(alumni);
    }

    @Override
    @Transactional
    public AlumniResponse verifyAlumni(Long alumniId) {
        Alumni alumni = alumniRepository.findById(alumniId)
                .orElseThrow(() -> new ResourceNotFoundException("Alumni", "id", alumniId));
        alumni.setIsVerified(true);
        Alumni saved = alumniRepository.save(alumni);
        return toResponse(saved);
    }

    // ------------------------------------------------------------------

    private AlumniResponse toResponse(Alumni alumni) {
        User user = alumni.getUser();
        return AlumniResponse.builder()
                .alumniId(alumni.getAlumniId())
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .profilePictureUrl(user.getProfilePictureUrl())
                .isActive(Boolean.TRUE.equals(user.getIsActive()))
                .emailVerified(Boolean.TRUE.equals(user.getIsEmailVerified()))
                .rollNumber(alumni.getRollNumber())
                .department(alumni.getDepartment())
                .course(alumni.getCourse())
                .graduationYear(
                        alumni.getGraduationYear() != null ? alumni.getGraduationYear().getValue() : null)
                .currentCompany(alumni.getCurrentCompany())
                .jobTitle(alumni.getJobTitle())
                .yearsOfExperience(alumni.getYearsOfExperience())
                .industry(alumni.getIndustry())
                .skills(alumni.getSkills())
                .bio(alumni.getBio())
                .linkedinUrl(alumni.getLinkedinUrl())
                .githubUrl(alumni.getGithubUrl())
                .isMentor(Boolean.TRUE.equals(alumni.getIsMentor()))
                .mentorBio(alumni.getMentorBio())
                .isVerified(Boolean.TRUE.equals(alumni.getIsVerified()))
                .createdAt(alumni.getCreatedAt())
                .build();
    }
}
