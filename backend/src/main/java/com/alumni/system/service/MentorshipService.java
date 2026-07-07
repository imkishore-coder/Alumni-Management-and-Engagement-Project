package com.alumni.system.service;

import com.alumni.system.dto.request.MentorshipAnswerRequest;
import com.alumni.system.dto.request.MentorshipQuestionRequest;
import com.alumni.system.dto.request.MentorshipRequestCreate;
import com.alumni.system.dto.response.MentorshipQuestionResponse;
import com.alumni.system.dto.response.MentorshipResponse;
import com.alumni.system.dto.response.PagedResponse;

public interface MentorshipService {

    MentorshipResponse requestMentorship(Long studentUserId, MentorshipRequestCreate request);

    MentorshipResponse respondToRequest(Long mentorshipId, Long mentorUserId, boolean accept);

    MentorshipResponse completeMentorship(Long mentorshipId, Long requestingUserId);

    PagedResponse<MentorshipResponse> getMentorshipsAsMentor(Long mentorUserId, int page, int size);

    PagedResponse<MentorshipResponse> getMentorshipsAsStudent(Long studentUserId, int page, int size);

    MentorshipQuestionResponse askQuestion(Long mentorshipId, Long studentUserId, MentorshipQuestionRequest request);

    MentorshipQuestionResponse answerQuestion(Long questionId, Long mentorUserId, MentorshipAnswerRequest request);

    PagedResponse<MentorshipQuestionResponse> getQuestionsForMentorship(Long mentorshipId, int page, int size);
}
