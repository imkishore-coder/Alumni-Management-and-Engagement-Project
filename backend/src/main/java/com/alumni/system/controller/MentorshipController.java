package com.alumni.system.controller;

import com.alumni.system.dto.request.MentorshipAnswerRequest;
import com.alumni.system.dto.request.MentorshipQuestionRequest;
import com.alumni.system.dto.request.MentorshipRequestCreate;
import com.alumni.system.dto.response.*;
import com.alumni.system.security.UserPrincipal;
import com.alumni.system.service.MentorshipService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/mentorship")
@RequiredArgsConstructor
public class MentorshipController {

    private final MentorshipService mentorshipService;

    @PostMapping("/request")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<MentorshipResponse>> requestMentorship(
            @Valid @RequestBody MentorshipRequestCreate request,
            @AuthenticationPrincipal UserPrincipal principal) {
        MentorshipResponse response = mentorshipService.requestMentorship(principal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Mentorship request sent successfully", response));
    }

    @PatchMapping("/{mentorshipId}/respond")
    @PreAuthorize("hasRole('ALUMNI')")
    public ResponseEntity<ApiResponse<MentorshipResponse>> respondToRequest(
            @PathVariable Long mentorshipId,
            @RequestParam boolean accept,
            @AuthenticationPrincipal UserPrincipal principal) {
        MentorshipResponse response = mentorshipService.respondToRequest(mentorshipId, principal.getUserId(), accept);
        String message = accept ? "Mentorship request accepted" : "Mentorship request declined";
        return ResponseEntity.ok(ApiResponse.success(message, response));
    }

    @PatchMapping("/{mentorshipId}/complete")
    public ResponseEntity<ApiResponse<MentorshipResponse>> completeMentorship(
            @PathVariable Long mentorshipId, @AuthenticationPrincipal UserPrincipal principal) {
        MentorshipResponse response = mentorshipService.completeMentorship(mentorshipId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Mentorship marked as completed", response));
    }

    @GetMapping("/as-mentor")
    @PreAuthorize("hasRole('ALUMNI')")
    public ResponseEntity<ApiResponse<PagedResponse<MentorshipResponse>>> getMentorshipsAsMentor(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<MentorshipResponse> response =
                mentorshipService.getMentorshipsAsMentor(principal.getUserId(), page, size);
        return ResponseEntity.ok(ApiResponse.success("Your mentee relationships retrieved", response));
    }

    @GetMapping("/as-student")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<PagedResponse<MentorshipResponse>>> getMentorshipsAsStudent(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<MentorshipResponse> response =
                mentorshipService.getMentorshipsAsStudent(principal.getUserId(), page, size);
        return ResponseEntity.ok(ApiResponse.success("Your mentorships retrieved", response));
    }

    @PostMapping("/{mentorshipId}/questions")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<MentorshipQuestionResponse>> askQuestion(
            @PathVariable Long mentorshipId,
            @Valid @RequestBody MentorshipQuestionRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        MentorshipQuestionResponse response =
                mentorshipService.askQuestion(mentorshipId, principal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Question submitted", response));
    }

    @PatchMapping("/questions/{questionId}/answer")
    @PreAuthorize("hasRole('ALUMNI')")
    public ResponseEntity<ApiResponse<MentorshipQuestionResponse>> answerQuestion(
            @PathVariable Long questionId,
            @Valid @RequestBody MentorshipAnswerRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        MentorshipQuestionResponse response =
                mentorshipService.answerQuestion(questionId, principal.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.success("Answer submitted", response));
    }

    @GetMapping("/{mentorshipId}/questions")
    public ResponseEntity<ApiResponse<PagedResponse<MentorshipQuestionResponse>>> getQuestions(
            @PathVariable Long mentorshipId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PagedResponse<MentorshipQuestionResponse> response =
                mentorshipService.getQuestionsForMentorship(mentorshipId, page, size);
        return ResponseEntity.ok(ApiResponse.success("Questions retrieved", response));
    }
}
