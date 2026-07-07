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
public class MentorshipResponse {

    private Long mentorshipId;

    private Long mentorUserId;
    private String mentorName;
    private String mentorCompany;

    private Long studentUserId;
    private String studentName;

    private String topic;
    private String status;
    private String requestMessage;

    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private LocalDateTime createdAt;
}
