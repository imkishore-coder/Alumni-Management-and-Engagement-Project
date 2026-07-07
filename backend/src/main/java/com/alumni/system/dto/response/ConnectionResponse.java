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
public class ConnectionResponse {

    private Long connectionId;

    private Long requesterUserId;
    private String requesterName;
    private String requesterRole;

    private Long receiverUserId;
    private String receiverName;
    private String receiverRole;

    private String status;
    private String message;
    private LocalDateTime createdAt;
}
