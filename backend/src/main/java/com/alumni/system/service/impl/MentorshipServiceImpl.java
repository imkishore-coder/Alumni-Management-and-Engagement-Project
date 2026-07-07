package com.alumni.system.service.impl;

import com.alumni.system.dto.request.MentorshipAnswerRequest;
import com.alumni.system.dto.request.MentorshipQuestionRequest;
import com.alumni.system.dto.request.MentorshipRequestCreate;
import com.alumni.system.dto.response.MentorshipQuestionResponse;
import com.alumni.system.dto.response.MentorshipResponse;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.entity.Mentorship;
import com.alumni.system.entity.MentorshipQuestion;
import com.alumni.system.entity.User;
import com.alumni.system.enums.MentorshipStatus;
import com.alumni.system.exception.DuplicateResourceException;
import com.alumni.system.exception.ResourceNotFoundException;
import com.alumni.system.repository.AlumniRepository;
import com.alumni.system.repository.MentorshipQuestionRepository;
import com.alumni.system.repository.MentorshipRepository;
import com.alumni.system.repository.UserRepository;
import com.alumni.system.service.MentorshipService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class MentorshipServiceImpl implements MentorshipService {

    private final MentorshipRepository mentorshipRepository;
    private final MentorshipQuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final AlumniRepository alumniRepository;

    @Override
    @Transactional
    public MentorshipResponse requestMentorship(Long studentUserId, MentorshipRequestCreate request) {

        User student = userRepository.findById(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", studentUserId));
        User mentor = userRepository.findById(request.getMentorUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getMentorUserId()));

        var alumniProfile = alumniRepository.findByUser_UserId(mentor.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Selected mentor is not a registered alumnus."));

        if (!Boolean.TRUE.equals(alumniProfile.getIsMentor())) {
            throw new IllegalArgumentException(
                    "This alumnus has not opted in as a mentor yet.");
        }

        String topic = request.getTopic() != null ? request.getTopic().trim() : "General Mentorship";

        if (mentorshipRepository.existsByMentor_UserIdAndStudent_UserIdAndTopic(
                mentor.getUserId(), student.getUserId(), topic)) {
            throw new DuplicateResourceException(
                    "You already have a mentorship request with this mentor on this topic.");
        }

        Mentorship mentorship = Mentorship.builder()
                .mentor(mentor)
                .student(student)
                .topic(topic)
                .status(MentorshipStatus.REQUESTED)
                .requestMessage(request.getRequestMessage())
                .build();

        Mentorship saved = mentorshipRepository.save(mentorship);
        log.info("Mentorship requested: student {} -> mentor {} (topic: {})",
                studentUserId, mentor.getUserId(), topic);

        return toResponse(saved);
    }

    @Override
    @Transactional
    public MentorshipResponse respondToRequest(Long mentorshipId, Long mentorUserId, boolean accept) {
        Mentorship mentorship = mentorshipRepository
                .findByMentorshipIdAndMentor_UserId(mentorshipId, mentorUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No pending mentorship request found for you with this id."));

        if (mentorship.getStatus() != MentorshipStatus.REQUESTED) {
            throw new IllegalArgumentException(
                    "This request has already been " + mentorship.getStatus().name().toLowerCase() + ".");
        }

        if (accept) {
            mentorship.setStatus(MentorshipStatus.ACTIVE);
            mentorship.setStartedAt(LocalDateTime.now());
        } else {
            mentorship.setStatus(MentorshipStatus.DECLINED);
        }

        Mentorship saved = mentorshipRepository.save(mentorship);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public MentorshipResponse completeMentorship(Long mentorshipId, Long requestingUserId) {
        Mentorship mentorship = mentorshipRepository.findById(mentorshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Mentorship", "id", mentorshipId));

        boolean isParty = mentorship.getMentor().getUserId().equals(requestingUserId)
                || mentorship.getStudent().getUserId().equals(requestingUserId);
        if (!isParty) {
            throw new AccessDeniedException("You are not a participant in this mentorship.");
        }

        if (mentorship.getStatus() != MentorshipStatus.ACTIVE) {
            throw new IllegalArgumentException("Only an active mentorship can be marked as completed.");
        }

        mentorship.setStatus(MentorshipStatus.COMPLETED);
        mentorship.setEndedAt(LocalDateTime.now());

        Mentorship saved = mentorshipRepository.save(mentorship);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<MentorshipResponse> getMentorshipsAsMentor(Long mentorUserId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        var mentorshipPage = mentorshipRepository.findByMentor_UserId(mentorUserId, pageable);
        return PagedResponse.from(mentorshipPage.map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<MentorshipResponse> getMentorshipsAsStudent(Long studentUserId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        var mentorshipPage = mentorshipRepository.findByStudent_UserId(studentUserId, pageable);
        return PagedResponse.from(mentorshipPage.map(this::toResponse));
    }

    @Override
    @Transactional
    public MentorshipQuestionResponse askQuestion(
            Long mentorshipId, Long studentUserId, MentorshipQuestionRequest request) {

        Mentorship mentorship = mentorshipRepository
                .findByMentorshipIdAndStudent_UserId(mentorshipId, studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No mentorship found for you with this id."));

        if (mentorship.getStatus() != MentorshipStatus.ACTIVE) {
            throw new IllegalArgumentException("You can only ask questions within an active mentorship.");
        }

        MentorshipQuestion question = MentorshipQuestion.builder()
                .mentorship(mentorship)
                .questionText(request.getQuestionText())
                .build();

        MentorshipQuestion saved = questionRepository.save(question);
        return toQuestionResponse(saved);
    }

    @Override
    @Transactional
    public MentorshipQuestionResponse answerQuestion(
            Long questionId, Long mentorUserId, MentorshipAnswerRequest request) {

        MentorshipQuestion question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Mentorship question", "id", questionId));

        if (!question.getMentorship().getMentor().getUserId().equals(mentorUserId)) {
            throw new AccessDeniedException("You are not the mentor for this mentorship.");
        }

        question.setAnswerText(request.getAnswerText());
        question.setAnsweredAt(LocalDateTime.now());

        MentorshipQuestion saved = questionRepository.save(question);
        return toQuestionResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<MentorshipQuestionResponse> getQuestionsForMentorship(Long mentorshipId, int page, int size) {
        if (!mentorshipRepository.existsById(mentorshipId)) {
            throw new ResourceNotFoundException("Mentorship", "id", mentorshipId);
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").ascending());
        var questionPage = questionRepository.findByMentorship_MentorshipId(mentorshipId, pageable);
        return PagedResponse.from(questionPage.map(this::toQuestionResponse));
    }

    // ------------------------------------------------------------------

    private MentorshipResponse toResponse(Mentorship mentorship) {
        User mentor = mentorship.getMentor();
        User student = mentorship.getStudent();

        String mentorCompany = alumniRepository.findByUser_UserId(mentor.getUserId())
                .map(a -> a.getCurrentCompany())
                .orElse(null);

        return MentorshipResponse.builder()
                .mentorshipId(mentorship.getMentorshipId())
                .mentorUserId(mentor.getUserId())
                .mentorName(mentor.getFirstName() + " " + mentor.getLastName())
                .mentorCompany(mentorCompany)
                .studentUserId(student.getUserId())
                .studentName(student.getFirstName() + " " + student.getLastName())
                .topic(mentorship.getTopic())
                .status(mentorship.getStatus().name())
                .requestMessage(mentorship.getRequestMessage())
                .startedAt(mentorship.getStartedAt())
                .endedAt(mentorship.getEndedAt())
                .createdAt(mentorship.getCreatedAt())
                .build();
    }

    private MentorshipQuestionResponse toQuestionResponse(MentorshipQuestion question) {
        return MentorshipQuestionResponse.builder()
                .questionId(question.getQuestionId())
                .mentorshipId(question.getMentorship().getMentorshipId())
                .questionText(question.getQuestionText())
                .answerText(question.getAnswerText())
                .answeredAt(question.getAnsweredAt())
                .createdAt(question.getCreatedAt())
                .build();
    }
}
