package com.alps.security;

import java.time.Instant;

public record JwtClaims(
        String subject,
        Long userId,
        String role,
        String jti,
        Instant issuedAt,
        Instant expiresAt
) {
}

