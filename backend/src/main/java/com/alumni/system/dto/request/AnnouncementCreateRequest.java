package com.alumni.system.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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
public class AnnouncementCreateRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200)
    private String title;

    @NotBlank(message = "Content is required")
    @Size(max = 5000)
    private String content;

    @Pattern(regexp = "ALL|STUDENTS|ALUMNI|ADMIN", message = "Invalid target audience")
    private String targetAudience;

    @Pattern(regexp = "LOW|NORMAL|HIGH|URGENT", message = "Invalid priority")
    private String priority;

    private LocalDateTime expiresAt;
}
