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
public class AnnouncementResponse {

    private Long announcementId;
    private String title;
    private String content;
    private String targetAudience;
    private String priority;
    private String postedByName;

    @JsonProperty("isActive")
    private boolean isActive;

    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
}
