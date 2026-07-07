package com.alumni.system.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Minimal, public-safe representation of a User — intentionally excludes
 * password, tokens, and any other sensitive field.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSummaryResponse {

    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String role;
    private String profilePictureUrl;
    private boolean emailVerified;
}
