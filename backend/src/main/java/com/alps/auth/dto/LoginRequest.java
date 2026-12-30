package com.alps.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        String identifier,
        String email,
        String username,
        @NotBlank(message = "Mật khẩu không được để trống")
        String password
) {
    public String resolveIdentifier() {
        if (identifier != null && !identifier.isBlank()) {
            return identifier.trim();
        }
        if (email != null && !email.isBlank()) {
            return email.trim();
        }
        if (username != null && !username.isBlank()) {
            return username.trim();
        }
        return null;
    }
}

