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
public class EventRegistrationResponse {

    private Long registrationId;
    private Long eventId;
    private String eventTitle;
    private Long userId;
    private String userFullName;
    private String userEmail;
    private String userRole;
    private LocalDateTime registrationDate;
    private String attendanceStatus;
    private LocalDateTime checkedInAt;
}
