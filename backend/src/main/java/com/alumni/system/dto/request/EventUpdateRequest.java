package com.alumni.system.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * All fields optional — only non-null fields are applied. Date-range
 * consistency (end >= start) is re-validated in the service layer against
 * the merged result, since partial updates make a DTO-level cross-field
 * check unreliable (e.g. updating only endDatetime without resending
 * startDatetime).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventUpdateRequest {

    @Size(max = 200)
    private String title;

    @Size(max = 5000)
    private String description;

    @Pattern(regexp = "WEBINAR|REUNION|WORKSHOP|NETWORKING|SEMINAR|OTHER", message = "Invalid event type")
    private String eventType;

    private String venue;

    private Boolean isOnline;

    private String meetingLink;

    private LocalDateTime startDatetime;

    private LocalDateTime endDatetime;

    @Positive(message = "Max attendees must be a positive number")
    private Integer maxAttendees;

    private String bannerImageUrl;

    @Pattern(regexp = "UPCOMING|ONGOING|COMPLETED|CANCELLED", message = "Invalid event status")
    private String status;
}
