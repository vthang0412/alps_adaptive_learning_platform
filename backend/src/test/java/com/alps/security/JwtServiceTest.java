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

    @Test
    void rejectsSignedTokenWithMissingRequiredStringClaims() throws Exception {
        JwtProperties props = new JwtProperties();
        props.setSecret("super-secret-jwt-key-at-least-32-characters-long");
        props.setExpiration(60_000L);
        JwtService jwtService = new JwtService(props, objectMapper);

        // Craft a properly signed HS256 JWT missing 'sub' and 'role'
        var encoder = java.util.Base64.getUrlEncoder().withoutPadding();
        String header = encoder.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        long now = java.time.Instant.now().getEpochSecond();
        String payload = encoder.encodeToString(("{\"uid\":1,\"jti\":\"abc\",\"iat\":" + now + ",\"exp\":" + (now + 60) + "}").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        String signingInput = header + "." + payload;
        javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
        mac.init(new javax.crypto.spec.SecretKeySpec(props.getSecret().getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256"));
        String sig = encoder.encodeToString(mac.doFinal(signingInput.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

        assertThatThrownBy(() -> jwtService.parseAndValidate(signingInput + "." + sig))
                .isInstanceOf(BadCredentialsException.class);
    }
}

