package com.alps.config;

import com.alps.user.Role;
import com.alps.user.RoleName;
import com.alps.user.RoleRepository;
import com.alps.user.User;
import com.alps.user.UserRepository;
import com.alps.user.UserStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class BootstrapAdminInitializer {

    private static final Logger log = LoggerFactory.getLogger(BootstrapAdminInitializer.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${alps.bootstrap-admin.username:}")
    private String username;

    @Value("${alps.bootstrap-admin.email:}")
    private String email;

    @Value("${alps.bootstrap-admin.password:}")
    private String password;

    public BootstrapAdminInitializer(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void initializeAdminIfConfigured() {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return;
        }
        String resolvedUsername = (username == null || username.isBlank()) ? email.split("@")[0] : username.trim();
        if (userRepository.existsByEmailIgnoreCase(email.trim()) || userRepository.existsByUsernameIgnoreCase(resolvedUsername)) {
            return;
        }
        Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                .orElseThrow(() -> new IllegalStateException("Role ADMIN is missing in database"));

        User admin = new User();
        admin.setUsername(resolvedUsername);
        admin.setEmail(email.trim());
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRole(adminRole);
        admin.setStatus(UserStatus.ACTIVE);
        userRepository.save(admin);
        log.info("Bootstrapped initial ADMIN account: {}", resolvedUsername);
    }
}

