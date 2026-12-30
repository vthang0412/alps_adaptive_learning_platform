package com.alps.prediction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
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
class PredictionIntegrationTest {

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
    private PredictionRepository predictionRepository;

    @Autowired
    @Qualifier("aiRestTemplate")
    private RestTemplate aiRestTemplate;

    private MockRestServiceServer aiServer;
    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        aiServer = MockRestServiceServer.bindTo(aiRestTemplate).build();
        Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
        userRepository.findByUsernameIgnoreCase("pred_admin").orElseGet(() -> {
            User u = new User();
            u.setUsername("pred_admin");
            u.setEmail("pred_admin@alps.edu.vn");
            u.setPasswordHash(passwordEncoder.encode("Admin@123"));
            u.setRole(adminRole);
            u.setStatus(UserStatus.ACTIVE);
            return userRepository.save(u);
        });
        adminToken = login("pred_admin", "Admin@123");
    }

    private String login(String id, String pw) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("identifier", id, "password", pw))))
                .andExpect(status().isOk()).andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("accessToken").asText();
    }

    @Test
    void predictClassifyClusterPersistPerTypeAndDegradeGracefullyOn501() throws Exception {
        long studentWithRecords = createStudent("pred_sv1", "pred_sv1@alps.edu.vn", "SV_P1");
        long studentNoRecords = createStudent("pred_sv2", "pred_sv2@alps.edu.vn", "SV_P2");
        String sv1Token = login("pred_sv1", "Pass@1234");
        String sv2Token = login("pred_sv2", "Pass@1234");

        long courseId = createCourse("AI101", "Machine Learning", 3);
        long semId = createSemester("2026-P1", "HK1 2026", "2026-09-01", "2027-01-15");
        createAcademicRecord(studentWithRecords, courseId, semId, 6.0, 65.0, 5.0, 60.0);

        // 1. Register an active model version
        mockMvc.perform(post("/api/v1/model-versions")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "modelName", "alps-xgboost",
                                "algorithm", "XGBoost",
                                "version", "1.0.0",
                                "stage", "PRODUCTION",
                                "isActive", true
                        ))))
                .andExpect(status().isCreated());

        // 2. Review Focus #2: STUDENT passing custom features -> 403 Forbidden
        mockMvc.perform(post("/api/v1/predict")
                        .header("Authorization", "Bearer " + sv1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", studentWithRecords,
                                "features", Map.of("gpa", 4.0, "attendanceRate", 100.0, "studyHours", 20.0, "assignmentCompletion", 100.0, "lmsActivity", 50)
                        ))))
                .andExpect(status().isForbidden());
        assertThat(predictionRepository.countByStudentId(studentWithRecords)).isZero();

        // 3. Student with zero academic records -> 422 Unprocessable Entity
        mockMvc.perform(post("/api/v1/predict")
                        .header("Authorization", "Bearer " + sv2Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", studentNoRecords))))
                .andExpect(status().isUnprocessableEntity());

        // 4. Review Focus #5: AI Service returns 501 -> 503 Service Unavailable and ZERO rows persisted
        aiServer.expect(requestTo("http://localhost:18000/predict"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.NOT_IMPLEMENTED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"detail\":\"Not Implemented\"}"));

        mockMvc.perform(post("/api/v1/predict")
                        .header("Authorization", "Bearer " + sv1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", studentWithRecords))))
                .andExpect(status().isServiceUnavailable());
        aiServer.verify();
        assertThat(predictionRepository.countByStudentId(studentWithRecords)).isZero();

        // 5. Mocked 200 OK /predict -> persists PREDICTION with riskLevel=HIGH
        aiServer.reset();
        aiServer.expect(requestTo("http://localhost:18000/predict"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                        {
                          "predictedClass": "AVERAGE",
                          "riskLevel": "HIGH",
                          "confidenceScore": 0.87,
                          "modelVersion": "1.0.0",
                          "explanations": ["Attendance rate is below target", "Assignment completion is low"]
                        }
                        """, MediaType.APPLICATION_JSON));

        mockMvc.perform(post("/api/v1/predict")
                        .header("Authorization", "Bearer " + sv1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", studentWithRecords))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.predictedClass").value("AVERAGE"))
                .andExpect(jsonPath("$.riskLevel").value("HIGH"))
                .andExpect(jsonPath("$.modelVersion").value("1.0.0"))
                .andExpect(jsonPath("$.explanations.length()").value(2));
        aiServer.verify();

        // 6. Review Focus #4: Run /cluster (without model_version) -> falls back to active version & preserves latest PREDICTION
        aiServer.reset();
        aiServer.expect(requestTo("http://localhost:18000/cluster"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                        {"cluster_id": 2, "cluster_label": "At-Risk Learners"}
                        """, MediaType.APPLICATION_JSON));

        mockMvc.perform(post("/api/v1/cluster")
                        .header("Authorization", "Bearer " + sv1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", studentWithRecords))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clusterId").value(2))
                .andExpect(jsonPath("$.clusterLabel").value("At-Risk Learners"))
                .andExpect(jsonPath("$.modelVersion").value("1.0.0"));
        aiServer.verify();

        var latestPred = predictionRepository.findFirstByStudentIdAndPredictionTypeOrderByPredictedAtDesc(
                studentWithRecords, PredictionType.PREDICTION).orElseThrow();
        assertThat(latestPred.getRiskLevel()).isEqualTo(RiskLevel.HIGH);
        assertThat(latestPred.getPredictedClass()).isEqualTo("AVERAGE");

        var latestCluster = predictionRepository.findFirstByStudentIdAndPredictionTypeOrderByPredictedAtDesc(
                studentWithRecords, PredictionType.CLUSTERING).orElseThrow();
        assertThat(latestCluster.getClusterId()).isEqualTo(2);

        // 7. History endpoint returns both records
        mockMvc.perform(get("/api/v1/students/" + studentWithRecords + "/predictions")
                        .header("Authorization", "Bearer " + sv1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    private long createStudent(String username, String email, String code) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/students")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", username, "email", email, "password", "Pass@1234",
                                "studentCode", code, "fullName", "Student " + code, "major", "AI", "enrollmentYear", 2024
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

