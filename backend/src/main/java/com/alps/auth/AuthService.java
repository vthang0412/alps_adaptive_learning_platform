package com.alps.auth;

import com.alps.audit.AuditService;
import com.alps.auth.dto.LoginRequest;
import com.alps.auth.dto.LoginResponse;
import com.alps.auth.dto.UserProfileResponse;
import com.alps.common.exception.AccountInactiveException;
import com.alps.common.exception.ResourceNotFoundException;
import com.alps.security.CustomUserDetails;
import com.alps.security.JwtClaims;
import com.alps.security.JwtService;
import com.alps.security.TokenRevocationService;
import com.alps.user.User;
import com.alps.user.UserRepository;
import com.alps.user.UserStatus;
import java.time.Instant;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenRevocationService tokenRevocationService;
    private final AuditService auditService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            TokenRevocationService tokenRevocationService,
            AuditService auditService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tokenRevocationService = tokenRevocationService;
        this.auditService = auditService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        String identifier = request.resolveIdentifier();
        if (identifier == null) {
            throw new IllegalArgumentException("Email hoặc tên đăng nhập không được để trống");
        }

        User user = userRepository.findByUsernameIgnoreCase(identifier)
                .or(() -> userRepository.findByEmailIgnoreCase(identifier))
                .orElseThrow(() -> new BadCredentialsException("Thông tin đăng nhập không chính xác"));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new AccountInactiveException("Tài khoản hiện đang bị khóa hoặc chưa kích hoạt");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Thông tin đăng nhập không chính xác");
        }

        user.setLastLoginAt(Instant.now());
        userRepository.save(user);

        String token = jwtService.generateToken(user);
        auditService.log("USER_LOGIN", "USER", String.valueOf(user.getId()), null, user.getUsername());
        return new LoginResponse(token, "Bearer", jwtService.getExpirationMs(), toProfile(user, null, null));
    }

    @Transactional
    public void logout() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getCredentials() instanceof String token && auth.getPrincipal() instanceof CustomUserDetails details) {
            JwtClaims claims = jwtService.parseAndValidate(token);
            tokenRevocationService.revoke(claims.jti(), details.getUserId(), claims.expiresAt());
            auditService.log("USER_LOGOUT", "USER", String.valueOf(details.getUserId()), null, details.getUsername());
        }
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUserProfile() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails details)) {
            throw new BadCredentialsException("Chưa đăng nhập");
        }
        User user = userRepository.findById(details.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));
        return toProfile(user, null, null);
    }

    protected UserProfileResponse toProfile(User user, Long studentId, Long advisorId) {
        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().getName().name(),
                user.getStatus().name(),
                studentId,
                advisorId,
                user.getLastLoginAt()
        );
    }
}

