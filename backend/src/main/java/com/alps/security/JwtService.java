package com.alps.security;

import com.alps.user.User;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);
    private static final String HMAC_ALG = "HmacSHA256";
    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder URL_DECODER = Base64.getUrlDecoder();

    private final byte[] secretBytes;
    private final long expirationMs;
    private final ObjectMapper objectMapper;

    public JwtService(JwtProperties properties, ObjectMapper objectMapper) {
        if (properties.getSecret() == null || properties.getSecret().getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT secret must be configured with at least 32 bytes");
        }
        if (properties.getSecret().startsWith("CHANGE_ME_")) {
            log.warn("SECURITY WARNING: JWT_SECRET is using a placeholder value (CHANGE_ME_*). Replace it with a strong random secret in non-development environments.");
        }
        this.secretBytes = properties.getSecret().getBytes(StandardCharsets.UTF_8);
        this.expirationMs = properties.getExpiration();
        this.objectMapper = objectMapper;
    }

    public String generateToken(User user) {
        Instant now = Instant.now();
        Instant exp = now.plusMillis(expirationMs);

        Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", user.getUsername());
        payload.put("uid", user.getId());
        payload.put("role", user.getRole().getName().name());
        payload.put("jti", UUID.randomUUID().toString());
        payload.put("iat", now.getEpochSecond());
        payload.put("exp", exp.getEpochSecond());

        try {
            String encodedHeader = URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(header));
            String encodedPayload = URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(payload));
            String signingInput = encodedHeader + "." + encodedPayload;
            String signature = URL_ENCODER.encodeToString(sign(signingInput));
            return signingInput + "." + signature;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate JWT", e);
        }
    }

    public JwtClaims parseAndValidate(String token) {
        if (token == null || token.isBlank()) {
            throw new BadCredentialsException("Token xác thực không hợp lệ");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new BadCredentialsException("Định dạng JWT không hợp lệ");
        }

        String signingInput = parts[0] + "." + parts[1];
        byte[] expectedSig = sign(signingInput);
        byte[] actualSig;
        try {
            actualSig = URL_DECODER.decode(parts[2]);
        } catch (IllegalArgumentException e) {
            throw new BadCredentialsException("Chữ ký JWT không hợp lệ");
        }
        if (!MessageDigest.isEqual(expectedSig, actualSig)) {
            throw new BadCredentialsException("Chữ ký JWT không hợp lệ");
        }

        try {
            Map<String, Object> header = objectMapper.readValue(URL_DECODER.decode(parts[0]), new TypeReference<>() {});
            if (!"HS256".equals(header.get("alg"))) {
                throw new BadCredentialsException("Thuật toán JWT không được hỗ trợ");
            }
            Map<String, Object> payload = objectMapper.readValue(URL_DECODER.decode(parts[1]), new TypeReference<>() {});
            String subject = extractRequiredString(payload, "sub");
            long uid = extractRequiredLong(payload, "uid");
            String role = extractRequiredString(payload, "role");
            String jti = extractRequiredString(payload, "jti");
            long iat = extractRequiredLong(payload, "iat");
            long exp = extractRequiredLong(payload, "exp");

            Instant issuedAt = Instant.ofEpochSecond(iat);
            Instant expiresAt = Instant.ofEpochSecond(exp);
            if (!Instant.now().isBefore(expiresAt)) {
                throw new BadCredentialsException("JWT đã hết hạn");
            }

            return new JwtClaims(subject, uid, role, jti, issuedAt, expiresAt);
        } catch (BadCredentialsException e) {
            throw e;
        } catch (Exception e) {
            throw new BadCredentialsException("Không thể giải mã JWT", e);
        }
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    private String extractRequiredString(Map<String, Object> payload, String key) {
        Object val = payload.get(key);
        if (!(val instanceof String s) || s.isBlank()) {
            throw new BadCredentialsException("JWT thiếu thông tin bắt buộc: " + key);
        }
        return s;
    }

    private long extractRequiredLong(Map<String, Object> payload, String key) {
        Object val = payload.get(key);
        if (val instanceof Integer i) {
            return i.longValue();
        }
        if (val instanceof Long l) {
            return l;
        }
        throw new BadCredentialsException("JWT chứa giá trị số không hợp lệ: " + key);
    }

    private byte[] sign(String signingInput) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALG);
            mac.init(new SecretKeySpec(secretBytes, HMAC_ALG));
            return mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("HMAC-SHA256 signing failed", e);
        }
    }
}
