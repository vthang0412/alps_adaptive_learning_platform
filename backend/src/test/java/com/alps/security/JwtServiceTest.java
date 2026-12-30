package com.alps.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.alps.user.Role;
import com.alps.user.RoleName;
import com.alps.user.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;

class JwtServiceTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private User sampleUser() {
        Role role = new Role();
        role.setId(1L);
        role.setName(RoleName.STUDENT);

        User user = new User();
        user.setId(42L);
        user.setUsername("sv001");
        user.setEmail("sv001@alps.edu.vn");
        user.setRole(role);
        return user;
    }

    @Test
    void generatesAndParsesValidToken() {
        JwtProperties props = new JwtProperties();
        props.setSecret("super-secret-jwt-key-at-least-32-characters-long");
        props.setExpiration(60_000L);
        JwtService jwtService = new JwtService(props, objectMapper);

        String token = jwtService.generateToken(sampleUser());
        JwtClaims claims = jwtService.parseAndValidate(token);

        assertThat(claims.subject()).isEqualTo("sv001");
        assertThat(claims.userId()).isEqualTo(42L);
        assertThat(claims.role()).isEqualTo("STUDENT");
        assertThat(claims.jti()).isNotBlank();
        assertThat(claims.expiresAt()).isAfter(claims.issuedAt());
    }

    @Test
    void rejectsTamperedToken() {
        JwtProperties props = new JwtProperties();
        props.setSecret("super-secret-jwt-key-at-least-32-characters-long");
        props.setExpiration(60_000L);
        JwtService jwtService = new JwtService(props, objectMapper);

        String token = jwtService.generateToken(sampleUser());
        String tampered = token.substring(0, token.length() - 2) + (token.endsWith("a") ? "bb" : "aa");

        assertThatThrownBy(() -> jwtService.parseAndValidate(tampered))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void rejectsExpiredToken() {
        JwtProperties props = new JwtProperties();
        props.setSecret("super-secret-jwt-key-at-least-32-characters-long");
        props.setExpiration(-1_000L);
        JwtService jwtService = new JwtService(props, objectMapper);

        String expired = jwtService.generateToken(sampleUser());

        assertThatThrownBy(() -> jwtService.parseAndValidate(expired))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void rejectsSecretShorterThan32Bytes() {
        JwtProperties props = new JwtProperties();
        props.setSecret("too-short");
        props.setExpiration(60_000L);

        assertThatThrownBy(() -> new JwtService(props, objectMapper))
                .isInstanceOf(IllegalStateException.class);
    }
}

