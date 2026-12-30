package com.alps.dashboard;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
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
class DashboardIntegrationTest {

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
    @Qualifier("aiRestTemplate")
    private RestTemplate aiRestTemplate;

    private MockRestServiceServer aiServer;
    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        aiServer = MockRestServiceServer.bindTo(aiRestTemplate).build();
        Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
        userRepository.findByUsernameIgnoreCase("dash_admin").orElseGet(() -> {
            User u = new User();
            u.setUsername("dash_admin");
            u.setEmail("dash_admin@alps.edu.vn");
            u.setPasswordHash(passwordEncoder.encode("Admin@123"));
            u.setRole(adminRole);
            u.setStatus(UserStatus.ACTIVE);
            return userRepository.save(u);
        });
        adminToken = login("dash_admin", "Admin@123");
    }

    private String login(String id, String pw) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("identifier", id, "password", pw))))
                .andExpect(status().isOk()).andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("accessToken").asText();
    }

    @Test
    void studentAdvisorAndAdminDashboardsPreservePerTypePredictionAndDegradeGracefully() throws Exception {
        long advisorId = createAdvisor("dash_adv", "dash_adv@alps.edu.vn", "ADV_D1");
        long highRiskStudentId = createStudent("dash_sv1", "dash_sv1@alps.edu.vn", "SV_D1", advisorId);
        long lowRiskStudentId = createStudent("dash_sv2", "dash_sv2@alps.edu.vn", "SV_D2", advisorId);

        String sv1Token = login("dash_sv1", "Pass@1234");
        String advToken = login("dash_adv", "Pass@1234");

        long courseId = createCourse("DB301", "He quan tri CSDL", 3);
        long semId = createSemester("2026-D1", "HK1 Dash", "2026-09-01", "2027-01-15");
        createAcademicRecord(highRiskStudentId, courseId, semId, 5.0, 60.0, 4.0, 50.0);
        createAcademicRecord(lowRiskStudentId, courseId, semId, 9.0, 95.0, 14.0, 95.0);

        // Predict HIGH for sv1, then run /cluster on sv1 (Review Focus #4: must keep riskLevel=HIGH!)
        aiServer.expect(requestTo("http://localhost:18000/predict"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"predictedClass\":\"BEGINNER\",\"riskLevel\":\"HIGH\",\"modelVersion\":\"1.0.0\",\"explanations\":[\"Low GPA\"]}", MediaType.APPLICATION_JSON));
        mockMvc.perform(post("/api/v1/predict")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", highRiskStudentId))))
                .andExpect(status().isOk());
        aiServer.verify();

        aiServer.reset();
        aiServer.expect(requestTo("http://localhost:18000/cluster"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"cluster_id\":3,\"cluster_label\":\"Needs Support\"}", MediaType.APPLICATION_JSON));
        mockMvc.perform(post("/api/v1/cluster")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", highRiskStudentId))))
                .andExpect(status().isOk());
        aiServer.verify();

        // Predict LOW for sv2
        aiServer.reset();
        aiServer.expect(requestTo("http://localhost:18000/predict"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"predictedClass\":\"EXCELLENT\",\"riskLevel\":\"LOW\",\"modelVersion\":\"1.0.0\"}", MediaType.APPLICATION_JSON));
        mockMvc.perform(post("/api/v1/predict")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", lowRiskStudentId))))
                .andExpect(status().isOk());
        aiServer.verify();

        // Add learning path for sv1
        mockMvc.perform(post("/api/v1/students/" + highRiskStudentId + "/learning-paths")
                        .header("Authorization", "Bearer " + advToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "On tap DB301",
                                "priority", "HIGH",
                                "goals", List.of(Map.of("title", "SQL Joins", "priority", "HIGH"))
                        ))))
                .andExpect(status().isCreated());

        // 1. Student Dashboard (/students/me/dashboard)
        mockMvc.perform(get("/api/v1/students/me/dashboard")
                        .header("Authorization", "Bearer " + sv1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profile.id").value(highRiskStudentId))
                .andExpect(jsonPath("$.currentGpa").value(2.0))
                .andExpect(jsonPath("$.latestPrediction.riskLevel").value("HIGH"))
                .andExpect(jsonPath("$.latestPrediction.predictedClass").value("BEGINNER"))
                .andExpect(jsonPath("$.latestClustering.clusterId").value(3))
                .andExpect(jsonPath("$.weakCourses.length()").value(1))
                .andExpect(jsonPath("$.activeLearningPaths.length()").value(1));

        // 2. Advisor Dashboard (/advisors/dashboard) + riskLevel filter on /students and /advisors/students
        mockMvc.perform(get("/api/v1/advisors/dashboard")
                        .header("Authorization", "Bearer " + advToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAssignedStudents").value(2))
                .andExpect(jsonPath("$.riskDistribution.HIGH").value(1))
                .andExpect(jsonPath("$.riskDistribution.LOW").value(1))
                .andExpect(jsonPath("$.highRiskStudents.length()").value(1))
                .andExpect(jsonPath("$.highRiskStudents[0].studentId").value(highRiskStudentId));

        // Admin must pass advisorId to /advisors/dashboard (400 if omitted)
        mockMvc.perform(get("/api/v1/advisors/dashboard").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/advisors/dashboard?advisorId=" + advisorId).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAssignedStudents").value(2));

        // Student cannot access /advisors/dashboard or /admin/dashboard -> 403
        mockMvc.perform(get("/api/v1/advisors/dashboard").header("Authorization", "Bearer " + sv1Token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/dashboard").header("Authorization", "Bearer " + sv1Token))
                .andExpect(status().isForbidden());

        // Filter /students?riskLevel=HIGH & /advisors/students?riskLevel=HIGH finds sv1 even after /cluster!
        mockMvc.perform(get("/api/v1/students?riskLevel=HIGH&advisorId=" + advisorId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(highRiskStudentId));

        mockMvc.perform(get("/api/v1/advisors/students?riskLevel=HIGH")
                        .header("Authorization", "Bearer " + advToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(highRiskStudentId));

        // 3. Review Focus #5: Admin Dashboard returns 200 with aiService.status == DOWN when AI service fails
        aiServer.reset();
        aiServer.expect(requestTo("http://localhost:18000/health"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.backendStatus").value("UP"))
                .andExpect(jsonPath("$.aiServiceHealth.status").value("DOWN"))
                .andExpect(jsonPath("$.totalStudents").isNumber())
                .andExpect(jsonPath("$.totalAdvisors").isNumber())
                .andExpect(jsonPath("$.totalUsers").isNumber());
        aiServer.verify();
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
        MvcResult res = mockMvc.perform(post("/api/v1/students")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", username, "email", email, "password", "Pass@1234",
                                "studentCode", code, "fullName", "Student " + code,
                                "major", "CS", "enrollmentYear", 2024, "advisorId", advisorId
                        ))))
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

