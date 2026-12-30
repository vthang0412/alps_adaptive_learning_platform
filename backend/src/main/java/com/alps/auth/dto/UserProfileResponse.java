package com.alps.auth.dto;

import java.time.Instant;

public record UserProfileResponse(
        Long id,
        String username,
        String email,
        String role,
        String status,
        Long studentId,
        Long advisorId,
        Instant lastLoginAt
) {
}

