package com.alumni.system.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MentorshipRequestCreate {

    @NotNull(message = "Mentor (alumni) user id is required")
    private Long mentorUserId;

    @Size(max = 200)
    private String topic;

    @Size(max = 2000)
    private String requestMessage;
}
