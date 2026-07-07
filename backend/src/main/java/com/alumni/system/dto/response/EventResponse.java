package com.alumni.system.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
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
public class EventResponse {

    private Long eventId;
    private String title;
    private String description;
    private String eventType;
    private String venue;

    @JsonProperty("isOnline")
    private boolean isOnline;

    private String meetingLink;
    private LocalDateTime startDatetime;
    private LocalDateTime endDatetime;
    private Integer maxAttendees;
    private String bannerImageUrl;
    private String status;

    private long registeredCount;

    @JsonProperty("isFull")
    private boolean isFull;

    private String createdByName;
    private LocalDateTime createdAt;

    /** Populated only when returning events in the context of "my registrations". */
    private String myAttendanceStatus;
}
