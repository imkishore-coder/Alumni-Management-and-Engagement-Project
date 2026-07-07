package com.alumni.system.controller;

import com.alumni.system.dto.response.AlumniDirectoryResponse;
import com.alumni.system.dto.response.AlumniResponse;
import com.alumni.system.dto.response.ApiResponse;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.service.AlumniService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Read-only alumni directory available to ANY authenticated user (Student,
 * Alumni, or Admin) — not to be confused with {@link AdminAlumniController},
 * which is admin-only and includes write operations (create/update/delete).
 * <p>
 * This fills a real gap: the spec requires Students to be able to "Search
 * Alumni" and "View Alumni Profiles" for networking and mentorship
 * discovery, and the Student Dashboard needs "Alumni suggestions" — but
 * without this controller, {@code AlumniService} was only reachable through
 * admin-only or self-only endpoints, leaving no way for a student to browse
 * the alumni directory at all.
 * <p>
 * Mounted at {@code /directory/alumni} rather than {@code /alumni/**} so it
 * doesn't fall under the {@code .requestMatchers("/alumni/**")
 * .hasAnyRole("ALUMNI","ADMIN")} rule in SecurityConfig — that rule is too
 * narrow for an endpoint students also need to call, so this intentionally
 * falls through to the general {@code .anyRequest().authenticated()} rule
 * instead, open to any logged-in role.
 * <p>
 * Responses are deliberately narrowed to {@link AlumniDirectoryResponse},
 * which omits email/phone — see that class's Javadoc for why a browsable
 * directory is a different privacy context than an admin or self view.
 */
@RestController
@RequestMapping("/directory/alumni")
@RequiredArgsConstructor
public class AlumniDirectoryController {

    private final AlumniService alumniService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<AlumniDirectoryResponse>>> searchAlumniDirectory(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Integer graduationYear,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<AlumniResponse> full =
                alumniService.searchAlumni(keyword, department, graduationYear, page, size);
        PagedResponse<AlumniDirectoryResponse> narrowed = narrow(full);
        return ResponseEntity.ok(ApiResponse.success("Alumni directory retrieved", narrowed));
    }

    @GetMapping("/{alumniId}")
    public ResponseEntity<ApiResponse<AlumniDirectoryResponse>> getAlumniProfile(@PathVariable Long alumniId) {
        AlumniResponse full = alumniService.getAlumniById(alumniId);
        return ResponseEntity.ok(ApiResponse.success("Alumni profile retrieved", toDirectoryResponse(full)));
    }

    @GetMapping("/mentors")
    public ResponseEntity<ApiResponse<PagedResponse<AlumniDirectoryResponse>>> getMentors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<AlumniResponse> full = alumniService.getMentors(page, size);
        return ResponseEntity.ok(ApiResponse.success("Mentors retrieved", narrow(full)));
    }

    // ------------------------------------------------------------------

    private PagedResponse<AlumniDirectoryResponse> narrow(PagedResponse<AlumniResponse> full) {
        return PagedResponse.<AlumniDirectoryResponse>builder()
                .content(full.getContent().stream().map(this::toDirectoryResponse).toList())
                .pageNumber(full.getPageNumber())
                .pageSize(full.getPageSize())
                .totalElements(full.getTotalElements())
                .totalPages(full.getTotalPages())
                .last(full.isLast())
                .build();
    }

    private AlumniDirectoryResponse toDirectoryResponse(AlumniResponse a) {
        return AlumniDirectoryResponse.builder()
                .alumniId(a.getAlumniId())
                .userId(a.getUserId())
                .firstName(a.getFirstName())
                .lastName(a.getLastName())
                .profilePictureUrl(a.getProfilePictureUrl())
                .department(a.getDepartment())
                .course(a.getCourse())
                .graduationYear(a.getGraduationYear())
                .currentCompany(a.getCurrentCompany())
                .jobTitle(a.getJobTitle())
                .yearsOfExperience(a.getYearsOfExperience())
                .industry(a.getIndustry())
                .skills(a.getSkills())
                .bio(a.getBio())
                .linkedinUrl(a.getLinkedinUrl())
                .githubUrl(a.getGithubUrl())
                .isMentor(a.isMentor())
                .mentorBio(a.getMentorBio())
                .build();
    }
}
