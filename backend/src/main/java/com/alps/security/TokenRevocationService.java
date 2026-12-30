package com.alps.security;

import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TokenRevocationService {

    private final RevokedTokenRepository revokedTokenRepository;

    public TokenRevocationService(RevokedTokenRepository revokedTokenRepository) {
        this.revokedTokenRepository = revokedTokenRepository;
    }

    @Transactional
    public void revoke(String jti, Long userId, Instant expiresAt) {
        if (!revokedTokenRepository.existsByJti(jti)) {
            RevokedToken token = new RevokedToken();
            token.setJti(jti);
            token.setUserId(userId);
            token.setExpiresAt(expiresAt);
            revokedTokenRepository.save(token);
        }
        revokedTokenRepository.deleteByExpiresAtBefore(Instant.now());
    }

    @Transactional(readOnly = true)
    public boolean isRevoked(String jti) {
        return revokedTokenRepository.existsByJti(jti);
    }
}

