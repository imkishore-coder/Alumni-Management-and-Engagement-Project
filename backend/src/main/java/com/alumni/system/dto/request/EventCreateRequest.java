package com.alumni.system.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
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
public class EventCreateRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200)
    private String title;

    @Size(max = 5000)
    private String description;

    @NotBlank(message = "Event type is required")
    @Pattern(regexp = "WEBINAR|REUNION|WORKSHOP|NETWORKING|SEMINAR|OTHER",
             message = "Invalid event type")
    private String eventType;

    private String venue;

    @JsonProperty("isOnline")
    private boolean isOnline;

    private String meetingLink;

    @NotNull(message = "Start date/time is required")
    private LocalDateTime startDatetime;

    @NotNull(message = "End date/time is required")
    private LocalDateTime endDatetime;

    @Positive(message = "Max attendees must be a positive number")
    private Integer maxAttendees;

    private String bannerImageUrl;

    @AssertTrue(message = "End date/time must not be before start date/time")
    public boolean isDateRangeValid() {
        if (startDatetime == null || endDatetime == null) {
            return true; // let @NotNull handle the missing-value case
        }
        return !endDatetime.isBefore(startDatetime);
    }
}
