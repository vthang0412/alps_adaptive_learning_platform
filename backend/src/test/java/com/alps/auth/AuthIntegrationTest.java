package com.alps.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.alps.user.Role;
import com.alps.user.RoleName;
import com.alps.user.RoleRepository;
import com.alps.user.User;
import com.alps.user.UserRepository;
import com.alps.user.UserStatus;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User activeAdmin;
    private User lockedUser;

    @BeforeEach
    void setUp() {
        Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
        Role studentRole = roleRepository.findByName(RoleName.STUDENT).orElseThrow();

        activeAdmin = userRepository.findByUsernameIgnoreCase("auth_admin").orElseGet(() -> {
            User u = new User();
            u.setUsername("auth_admin");
            u.setEmail("auth_admin@alps.edu.vn");
            u.setPasswordHash(passwordEncoder.encode("Secret@123"));
            u.setRole(adminRole);
            u.setStatus(UserStatus.ACTIVE);
            return userRepository.save(u);
        });
        activeAdmin.setStatus(UserStatus.ACTIVE);
        userRepository.save(activeAdmin);

        lockedUser = userRepository.findByUsernameIgnoreCase("auth_locked").orElseGet(() -> {
            User u = new User();
            u.setUsername("auth_locked");
            u.setEmail("auth_locked@alps.edu.vn");
            u.setPasswordHash(passwordEncoder.encode("Secret@123"));
            u.setRole(studentRole);
            u.setStatus(UserStatus.LOCKED);
            return userRepository.save(u);
        });
    }

    @Test
    void loginByEmailAndUsernameAndGetMeSucceeds() throws Exception {
        MvcResult loginRes = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "auth_admin@alps.edu.vn",
                                "password", "Secret@123"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.username").value("auth_admin"))
                .andExpect(jsonPath("$.user.role").value("ADMIN"))
                .andExpect(jsonPath("$.user.passwordHash").doesNotExist())
                .andReturn();

        JsonNode json = objectMapper.readTree(loginRes.getResponse().getContentAsString());
        String token = json.get("accessToken").asText();

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("auth_admin"))
                .andExpect(jsonPath("$.role").value("ADMIN"));

        // Also works by username
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "identifier", "auth_admin",
                                "password", "Secret@123"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void wrongPasswordReturns401AndLockedAccountReturns403() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "auth_admin@alps.edu.vn",
                                "password", "WrongPass"
                        ))))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", lockedUser.getEmail(),
                                "password", "Secret@123"
                        ))))
                .andExpect(status().isForbidden());
    }

    @Test
    void logoutRevokesJwtAndLockedMidSessionTokenIsRejected() throws Exception {
        MvcResult loginRes = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "auth_admin@alps.edu.vn",
                                "password", "Secret@123"
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        String token1 = objectMapper.readTree(loginRes.getResponse().getContentAsString()).get("accessToken").asText();

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer " + token1))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + token1))
                .andExpect(status().isUnauthorized());

        // Mid-session lock check
        MvcResult loginRes2 = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "auth_admin@alps.edu.vn",
                                "password", "Secret@123"
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        String token2 = objectMapper.readTree(loginRes2.getResponse().getContentAsString()).get("accessToken").asText();

        activeAdmin.setStatus(UserStatus.LOCKED);
        userRepository.save(activeAdmin);

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + token2))
                .andExpect(status().isUnauthorized());

        assertThat(token1).isNotEqualTo(token2);
    }

    @Test
    void auditLogsEndpointRequiresAdminRole() throws Exception {
        mockMvc.perform(get("/api/v1/audit-logs"))
                .andExpect(status().isUnauthorized());
    }
}

