package com.alps.learningpath;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.client.RestTemplate;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LearningPathIntegrationTest {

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
    private LearningPathRepository learningPathRepository;

    @Autowired
    @Qualifier("aiRestTemplate")
    private RestTemplate aiRestTemplate;

    private MockRestServiceServer aiServer;
    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        aiServer = MockRestServiceServer.bindTo(aiRestTemplate).build();
        Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
        userRepository.findByUsernameIgnoreCase("lp_admin").orElseGet(() -> {
            User u = new User();
            u.setUsername("lp_admin");
            u.setEmail("lp_admin@alps.edu.vn");
            u.setPasswordHash(passwordEncoder.encode("Admin@123"));
            u.setRole(adminRole);
            u.setStatus(UserStatus.ACTIVE);
            return userRepository.save(u);
        });
        adminToken = login("lp_admin", "Admin@123");
    }

    private String login(String id, String pw) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("identifier", id, "password", pw))))
                .andExpect(status().isOk()).andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("accessToken").asText();
    }

    @Test
    void manualPathGoalCompletionAiRecommendArchivingAndRbacWork() throws Exception {
        long advisorId = createAdvisor("lp_adv", "lp_adv@alps.edu.vn", "ADV_LP1");
        long student1Id = createStudent("lp_sv1", "lp_sv1@alps.edu.vn", "SV_LP1", advisorId);
        long student2Id = createStudent("lp_sv2", "lp_sv2@alps.edu.vn", "SV_LP2", null);

        String sv1Token = login("lp_sv1", "Pass@1234");
        String sv2Token = login("lp_sv2", "Pass@1234");
        String advToken = login("lp_adv", "Pass@1234");

        long courseId = createCourse("DS201", "Cau truc du lieu", 3);
        long semId = createSemester("2026-LP", "HK1 LP", "2026-09-01", "2027-01-15");
        createAcademicRecord(student1Id, courseId, semId, 5.5, 65.0, 5.0, 55.0);

        // Student cannot manually create a learning path -> 403
        mockMvc.perform(post("/api/v1/students/" + student1Id + "/learning-paths")
                        .header("Authorization", "Bearer " + sv1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("title", "Self Path", "priority", "HIGH"))))
                .andExpect(status().isForbidden());

        // Advisor creates manual learning path with 2 goals
        MvcResult manualRes = mockMvc.perform(post("/api/v1/students/" + student1Id + "/learning-paths")
                        .header("Authorization", "Bearer " + advToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Lo trinh tu co van",
                                "description", "On tap cau truc du lieu",
                                "priority", "HIGH",
                                "goals", List.of(
                                        Map.of("title", "On tap danh sach lien ket", "priority", "HIGH"),
                                        Map.of("title", "Lam 10 bai tap cay nhi phan", "priority", "MEDIUM")
                                )
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.goals.length()").value(2))
                .andReturn();
        JsonNode manualJson = objectMapper.readTree(manualRes.getResponse().getContentAsString());
        long manualPathId = manualJson.get("id").asLong();
        long goal1Id = manualJson.get("goals").get(0).get("id").asLong();
        long goal2Id = manualJson.get("goals").get(1).get("id").asLong();

        // Review Focus #2: Peer student2 cannot update student1's goal -> 403
        mockMvc.perform(patch("/api/v1/learning-goals/" + goal1Id + "/status")
                        .header("Authorization", "Bearer " + sv2Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "COMPLETED"))))
                .andExpect(status().isForbidden());

        // Student1 completes goal1 (50%) then goal2 (100% -> parent auto-COMPLETED), then reopens goal2 (ACTIVE)
        mockMvc.perform(patch("/api/v1/learning-goals/" + goal1Id + "/status")
                        .header("Authorization", "Bearer " + sv1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "COMPLETED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pathProgressPercent").value(50.0))
                .andExpect(jsonPath("$.pathStatus").value("ACTIVE"));

        mockMvc.perform(patch("/api/v1/learning-goals/" + goal2Id + "/status")
                        .header("Authorization", "Bearer " + sv1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "COMPLETED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pathProgressPercent").value(100.0))
                .andExpect(jsonPath("$.pathStatus").value("COMPLETED"));

        mockMvc.perform(patch("/api/v1/learning-goals/" + goal2Id + "/status")
                        .header("Authorization", "Bearer " + sv1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "IN_PROGRESS"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pathProgressPercent").value(50.0))
                .andExpect(jsonPath("$.pathStatus").value("ACTIVE"));

        // First run a prediction so AI recommend can link prediction_id
        aiServer.expect(requestTo("http://localhost:18000/predict"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"predictedClass\":\"AVERAGE\",\"riskLevel\":\"HIGH\",\"modelVersion\":\"1.0.0\"}", MediaType.APPLICATION_JSON));
        mockMvc.perform(post("/api/v1/predict")
                        .header("Authorization", "Bearer " + sv1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", student1Id))))
                .andExpect(status().isOk());
        aiServer.verify();

        // AI recommend #1 using prediction.py {recommended_courses, explanation}
        aiServer.reset();
        aiServer.expect(requestTo("http://localhost:18000/recommend"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                        {"recommended_courses": ["DS201 Review", "Study Habits 101"], "explanation": "Low score in DS201"}
                        """, MediaType.APPLICATION_JSON));
        MvcResult rec1 = mockMvc.perform(post("/api/v1/students/" + student1Id + "/learning-paths/recommend")
                        .header("Authorization", "Bearer " + sv1Token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.learningPaths[0].goals.length()").value(2))
                .andReturn();
        long aiPath1Id = objectMapper.readTree(rec1.getResponse().getContentAsString()).get("learningPaths").get(0).get("id").asLong();
        aiServer.verify();

        // Review Focus #5: AI recommend returns 501 -> 503 and DOES NOT archive aiPath1
        aiServer.reset();
        aiServer.expect(requestTo("http://localhost:18000/recommend"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.NOT_IMPLEMENTED));
        mockMvc.perform(post("/api/v1/students/" + student1Id + "/learning-paths/recommend")
                        .header("Authorization", "Bearer " + sv1Token))
                .andExpect(status().isServiceUnavailable());
        aiServer.verify();
        assertThat(learningPathRepository.findById(aiPath1Id).orElseThrow().getStatus()).isEqualTo(PathStatus.ACTIVE);

        // AI recommend #2 -> archives aiPath1, creates new ACTIVE path, leaves manualPath ACTIVE
        aiServer.reset();
        aiServer.expect(requestTo("http://localhost:18000/recommend"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                        {"recommended_courses": ["Algorithms Bootcamp"], "explanation": "Updated plan"}
                        """, MediaType.APPLICATION_JSON));
        mockMvc.perform(post("/api/v1/students/" + student1Id + "/learning-paths/recommend")
                        .header("Authorization", "Bearer " + sv1Token))
                .andExpect(status().isCreated());
        aiServer.verify();

        assertThat(learningPathRepository.findById(aiPath1Id).orElseThrow().getStatus()).isEqualTo(PathStatus.ARCHIVED);
        assertThat(learningPathRepository.findById(manualPathId).orElseThrow().getStatus()).isEqualTo(PathStatus.ACTIVE);

        // GET /students/{id}/learning-paths returns SRS 9.6 structure
        mockMvc.perform(get("/api/v1/students/" + student1Id + "/learning-paths")
                        .header("Authorization", "Bearer " + sv1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(student1Id))
                .andExpect(jsonPath("$.learningPaths.length()").value(3));
    }

    private long createAdvisor(String username, String email, String code) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/advisors")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", username, "email", email, "password", "Pass@1234",
                                "advisorCode", code, "fullName", "Advisor " + code
                        ))))
                .andExpect(status().isCreated()).andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private long createStudent(String username, String email, String code, Long advisorId) throws Exception {
        var body = new java.util.LinkedHashMap<String, Object>();
        body.put("username", username);
        body.put("email", email);
        body.put("password", "Pass@1234");
        body.put("studentCode", code);
        body.put("fullName", "Student " + code);
        body.put("major", "CS");
        body.put("enrollmentYear", 2024);
        if (advisorId != null) body.put("advisorId", advisorId);
        MvcResult res = mockMvc.perform(post("/api/v1/students")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated()).andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private long createCourse(String code, String name, int credits) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/courses")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("courseCode", code, "courseName", name, "credits", credits))))
                .andExpect(status().isCreated()).andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private long createSemester(String code, String name, String start, String end) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/semesters")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("code", code, "name", name, "startDate", start, "endDate", end, "isCurrent", true))))
                .andExpect(status().isCreated()).andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private void createAcademicRecord(long studentId, long courseId, long semId, double score, double att, double hours, double assign) throws Exception {
        mockMvc.perform(post("/api/v1/academic-records")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", studentId, "courseId", courseId, "semesterId", semId,
                                "score", score, "attendanceRate", att, "studyHours", hours, "assignmentCompletion", assign
                        ))))
                .andExpect(status().isCreated());
    }
}

