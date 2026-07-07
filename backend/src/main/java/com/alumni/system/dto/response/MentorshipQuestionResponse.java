package com.alumni.system.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MentorshipQuestionResponse {

    private Long questionId;
    private Long mentorshipId;
    private String questionText;
    private String answerText;
    private LocalDateTime answeredAt;
    private LocalDateTime createdAt;
}
