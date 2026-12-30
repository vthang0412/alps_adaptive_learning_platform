package com.alps.student;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.alps.advisor.AdvisorStudentRepository;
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
class StudentAndAdvisorIntegrationTest {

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

    @Autowired
    private AdvisorStudentRepository advisorStudentRepository;

    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
        userRepository.findByUsernameIgnoreCase("sa_admin").orElseGet(() -> {
            User u = new User();
            u.setUsername("sa_admin");
            u.setEmail("sa_admin@alps.edu.vn");
            u.setPasswordHash(passwordEncoder.encode("Admin@123"));
            u.setRole(adminRole);
            u.setStatus(UserStatus.ACTIVE);
            return userRepository.save(u);
        });
        adminToken = login("sa_admin", "Admin@123");
    }

    private String login(String identifier, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("identifier", identifier, "password", password))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("accessToken").asText();
    }

    @Test
    void userManagementRejectsRoleChangeAndSupportsStatusUpdate() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "sa_u1",
                                "email", "sa_u1@alps.edu.vn",
                                "password", "Pass@1234",
                                "role", "STUDENT"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andReturn();
        long userId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        // Attempt to change role via PUT /users/{id} -> 400
        mockMvc.perform(put("/api/v1/users/" + userId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "sa_u1",
                                "email", "sa_u1_new@alps.edu.vn",
                                "role", "ADMIN"
                        ))))
                .andExpect(status().isBadRequest());

        // Lock status
        mockMvc.perform(patch("/api/v1/users/" + userId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "LOCKED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("LOCKED"));
    }

    @Test
    void studentRbacAndAdvisorReassignmentRevokesOldAdvisorAccess() throws Exception {
        // Create 2 advisors
        long advisorAId = createAdvisor("adv_a", "adv_a@alps.edu.vn", "ADV001", "Co van A");
        long advisorBId = createAdvisor("adv_b", "adv_b@alps.edu.vn", "ADV002", "Co van B");

        // Create 2 students (student1 assigned to advisorA)
        long student1Id = createStudent("sv_1", "sv_1@alps.edu.vn", "SV001", "Sinh vien 1", advisorAId);
        long student2Id = createStudent("sv_2", "sv_2@alps.edu.vn", "SV002", "Sinh vien 2", null);

        String student1Token = login("sv_1", "Pass@1234");
        String advisorAToken = login("adv_a", "Pass@1234");
        String advisorBToken = login("adv_b", "Pass@1234");

        // Auth /me returns studentId / advisorId
        mockMvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + student1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(student1Id));
        mockMvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + advisorAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.advisorId").value(advisorAId));

        // Student1 can read & patch own profile, but gets 403 on Student2 and admin endpoints
        mockMvc.perform(get("/api/v1/students/" + student1Id).header("Authorization", "Bearer " + student1Token))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/v1/students/" + student1Id + "/profile")
                        .header("Authorization", "Bearer " + student1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("fullName", "Sinh vien 1 Updated", "phone", "0901234567"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Sinh vien 1 Updated"));

        mockMvc.perform(get("/api/v1/students/" + student2Id).header("Authorization", "Bearer " + student1Token))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/v1/students/" + student2Id + "/profile")
                        .header("Authorization", "Bearer " + student1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("fullName", "Hacked"))))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/users").header("Authorization", "Bearer " + student1Token))
                .andExpect(status().isForbidden());

        // Advisor A can access Student 1, Advisor B gets 403
        mockMvc.perform(get("/api/v1/advisors/students/" + student1Id).header("Authorization", "Bearer " + advisorAToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/advisors/students/" + student1Id).header("Authorization", "Bearer " + advisorBToken))
                .andExpect(status().isForbidden());

        // Admin calling /advisors/students without advisorId -> 400; with advisorId -> 200
        mockMvc.perform(get("/api/v1/advisors/students").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/advisors/students?advisorId=" + advisorAId).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        // Reassign Student 1 to Advisor B -> deactivates Advisor A assignment and immediately blocks Advisor A
        mockMvc.perform(post("/api/v1/advisors/" + advisorBId + "/assignments")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", student1Id, "notes", "Chuyen co van"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.advisorId").value(advisorBId))
                .andExpect(jsonPath("$.active").value(true));

        assertThat(advisorStudentRepository.countByStudentIdAndActiveTrue(student1Id)).isEqualTo(1L);

        mockMvc.perform(get("/api/v1/advisors/students/" + student1Id).header("Authorization", "Bearer " + advisorBToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/advisors/students/" + student1Id).header("Authorization", "Bearer " + advisorAToken))
                .andExpect(status().isForbidden());

        // Unassign Student 1 from Advisor B
        mockMvc.perform(delete("/api/v1/advisors/" + advisorBId + "/assignments/" + student1Id)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/advisors/students/" + student1Id).header("Authorization", "Bearer " + advisorBToken))
                .andExpect(status().isForbidden());
    }

    private long createAdvisor(String username, String email, String code, String fullName) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/advisors")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", username,
                                "email", email,
                                "password", "Pass@1234",
                                "advisorCode", code,
                                "fullName", fullName,
                                "department", "CNTT"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode node = objectMapper.readTree(res.getResponse().getContentAsString());
        return node.get("id").asLong();
    }

    private long createStudent(String username, String email, String code, String fullName, Long advisorId) throws Exception {
        java.util.Map<String, Object> body = new java.util.LinkedHashMap<>();
        body.put("username", username);
        body.put("email", email);
        body.put("password", "Pass@1234");
        body.put("studentCode", code);
        body.put("fullName", fullName);
        body.put("major", "Khoa hoc may tinh");
        body.put("enrollmentYear", 2023);
        if (advisorId != null) {
            body.put("advisorId", advisorId);
        }
        MvcResult res = mockMvc.perform(post("/api/v1/students")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }
}

