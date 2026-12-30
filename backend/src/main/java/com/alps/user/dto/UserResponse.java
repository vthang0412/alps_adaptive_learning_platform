package com.alps.user.dto;

import com.alps.user.User;
import java.time.Instant;

public record UserResponse(
        Long id,
        String username,
        String email,
        String role,
        String status,
        Instant lastLoginAt,
        Instant createdAt,
        Instant updatedAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().getName().name(),
                user.getStatus().name(),
                user.getLastLoginAt(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}

