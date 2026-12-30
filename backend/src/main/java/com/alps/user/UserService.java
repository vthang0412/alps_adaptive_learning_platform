package com.alps.user;

import com.alps.audit.AuditService;
import com.alps.common.exception.DuplicateResourceException;
import com.alps.common.exception.ResourceNotFoundException;
import com.alps.user.dto.CreateUserRequest;
import com.alps.user.dto.UpdateUserRequest;
import com.alps.user.dto.UpdateUserStatusRequest;
import com.alps.user.dto.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AuditService auditService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> search(RoleName role, UserStatus status, String q, Pageable pageable) {
        return userRepository.search(role, status, q, pageable).map(UserResponse::from);
    }

    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return UserResponse.from(findEntityById(id));
    }

    @Transactional
    public User createUserEntity(String username, String email, String rawPassword, RoleName roleName) {
        if (userRepository.existsByUsernameIgnoreCase(username.trim())) {
            throw new DuplicateResourceException("Tên đăng nhập đã tồn tại: " + username);
        }
        if (userRepository.existsByEmailIgnoreCase(email.trim())) {
            throw new DuplicateResourceException("Email đã tồn tại: " + email);
        }
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vai trò: " + roleName));

        User user = new User();
        user.setUsername(username.trim());
        user.setEmail(email.trim());
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setStatus(UserStatus.ACTIVE);
        User saved = userRepository.save(user);
        auditService.log("USER_CREATED", "USER", String.valueOf(saved.getId()), null, UserResponse.from(saved));
        return saved;
    }

    @Transactional
    public UserResponse create(CreateUserRequest req) {
        return UserResponse.from(createUserEntity(req.username(), req.email(), req.password(), req.role()));
    }

    @Transactional
    public UserResponse update(Long id, UpdateUserRequest req) {
        User user = findEntityById(id);
        if (req.role() != null && req.role() != user.getRole().getName()) {
            throw new IllegalArgumentException("Không được phép thay đổi vai trò của tài khoản đã tạo");
        }
        UserResponse before = UserResponse.from(user);
        String newUsername = req.username().trim();
        String newEmail = req.email().trim();
        if (!user.getUsername().equalsIgnoreCase(newUsername) && userRepository.existsByUsernameIgnoreCase(newUsername)) {
            throw new DuplicateResourceException("Tên đăng nhập đã tồn tại: " + newUsername);
        }
        if (!user.getEmail().equalsIgnoreCase(newEmail) && userRepository.existsByEmailIgnoreCase(newEmail)) {
            throw new DuplicateResourceException("Email đã tồn tại: " + newEmail);
        }
        user.setUsername(newUsername);
        user.setEmail(newEmail);
        UserResponse after = UserResponse.from(userRepository.save(user));
        auditService.log("USER_UPDATED", "USER", String.valueOf(id), before, after);
        return after;
    }

    @Transactional
    public UserResponse updateStatus(Long id, UpdateUserStatusRequest req) {
        User user = findEntityById(id);
        UserStatus oldStatus = user.getStatus();
        user.setStatus(req.status());
        UserResponse after = UserResponse.from(userRepository.save(user));
        auditService.log("USER_STATUS_CHANGED", "USER", String.valueOf(id), oldStatus.name(), req.status().name());
        return after;
    }

    public User findEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản với ID: " + id));
    }
}

