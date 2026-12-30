package com.alps;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.alps.learningpath.LearningPathRepository;
import com.alps.learningpath.PathStatus;
import com.alps.prediction.Prediction;
import com.alps.prediction.PredictionRepository;
import com.alps.prediction.PredictionType;
import com.alps.prediction.RiskLevel;
import com.alps.student.Student;
import com.alps.student.StudentRepository;
import com.alps.user.Role;
import com.alps.user.RoleName;
import com.alps.user.RoleRepository;
import com.alps.user.User;
import com.alps.user.UserRepository;
import com.alps.user.UserStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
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
class FinalReviewFixesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PredictionRepository predictionRepository;

    @Autowired
    private LearningPathRepository learningPathRepository;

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
        userRepository.findByUsernameIgnoreCase("fix_admin").orElseGet(() -> {
            User u = new User();
            u.setUsername("fix_admin");
            u.setEmail("fix_admin@alps.edu.vn");
            u.setPasswordHash(passwordEncoder.encode("Admin@123"));
            u.setRole(adminRole);
            u.setStatus(UserStatus.ACTIVE);
            return userRepository.save(u);
        });
        adminToken = login("fix_admin", "Admin@123");
    }

    private String login(String id, String pw) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("identifier", id, "password", pw))))
                .andExpect(status().isOk()).andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("accessToken").asText();
    }

    @Test
    void addGoalReturnsPersistedIdAndTimestamps() throws Exception {
        long studentId = createStudent("fix_sv1", "fix_sv1@alps.edu.vn", "SV_FIX1");
        MvcResult pathRes = mockMvc.perform(post("/api/v1/students/" + studentId + "/learning-paths")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("title", "Path Fix", "priority", "HIGH"))))
                .andExpect(status().isCreated()).andReturn();
        long pathId = objectMapper.readTree(pathRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/v1/learning-paths/" + pathId + "/goals")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("title", "New Goal", "priority", "HIGH"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.updatedAt").isNotEmpty());
    }

    @Test
    void aiRecommendWithoutPriorPredictionStillArchivesPreviousAiPathAndBoundsLongStrings() throws Exception {
        long studentId = createStudent("fix_sv2", "fix_sv2@alps.edu.vn", "SV_FIX2");
        long courseId = createCourse("FIX101", "Fix Course", 3);
        long semId = createSemester("2026-FIX", "HK Fix", "2026-09-01", "2027-01-15");
        createAcademicRecord(studentId, courseId, semId);

        List<String> longCourses = IntStream.range(1, 16)
                .mapToObj(i -> "Very Long Course Title Number " + i + " With Extra Description Words")
                .toList();
        String resp1Json = objectMapper.writeValueAsString(Map.of(
                "recommended_courses", longCourses,
                "explanation", "Needs broad review"
        ));

        aiServer.expect(requestTo("http://localhost:18000/recommend"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(resp1Json, MediaType.APPLICATION_JSON));

        MvcResult rec1 = mockMvc.perform(post("/api/v1/students/" + studentId + "/learning-paths/recommend")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isCreated()).andReturn();
        long path1Id = objectMapper.readTree(rec1.getResponse().getContentAsString())
                .get("learningPaths").get(0).get("id").asLong();
        aiServer.verify();

        // Call recommend a second time (still with NO prior Prediction!) -> must archive path1
        aiServer.reset();
        aiServer.expect(requestTo("http://localhost:18000/recommend"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"recommended_courses\":[\"Focused Course\"],\"explanation\":\"Second pass\"}", MediaType.APPLICATION_JSON));
        mockMvc.perform(post("/api/v1/students/" + studentId + "/learning-paths/recommend")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isCreated());
        aiServer.verify();

        assertThat(learningPathRepository.findById(path1Id).orElseThrow().getStatus()).isEqualTo(PathStatus.ARCHIVED);
    }

    @Test
    void lockedAccountWithWrongPasswordReturns401Not403AndErrorsAreSanitized() throws Exception {
        Role studentRole = roleRepository.findByName(RoleName.STUDENT).orElseThrow();
        User locked = new User();
        locked.setUsername("fix_locked");
        locked.setEmail("fix_locked@alps.edu.vn");
        locked.setPasswordHash(passwordEncoder.encode("RealPass@123"));
        locked.setRole(studentRole);
        locked.setStatus(UserStatus.LOCKED);
        userRepository.save(locked);

        // Wrong password on locked account must return 401 (not 403 account-status leak)
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("identifier", "fix_locked", "password", "WrongPass"))))
                .andExpect(status().isUnauthorized());

        // Malformed JSON error must not leak Jackson class/internal details
        MvcResult badJson = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-valid-json"))
                .andExpect(status().isBadRequest())
                .andReturn();
        assertThat(badJson.getResponse().getContentAsString()).doesNotContain("JSON parse error").doesNotContain("com.fasterxml");

        // AI health error must not leak internal URL/host details
        aiServer.expect(requestTo("http://localhost:18000/health"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());
        MvcResult aiHealth = mockMvc.perform(get("/api/v1/ai/health")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DOWN"))
                .andReturn();
        assertThat(aiHealth.getResponse().getContentAsString()).doesNotContain("localhost:18000");
        aiServer.verify();
    }

    @Test
    void sameTimestampPredictionsTieBreakByHighestId() throws Exception {
        long studentId = createStudent("fix_sv3", "fix_sv3@alps.edu.vn", "SV_FIX3");
        Student student = studentRepository.findById(studentId).orElseThrow();

        Instant sameInstant = Instant.parse("2026-12-30T01:00:00Z");
        Prediction older = new Prediction();
        older.setStudent(student);
        older.setModelVersionLabel("1.0.0");
        older.setPredictionType(PredictionType.PREDICTION);
        older.setPredictedClass("BEGINNER");
        older.setRiskLevel(RiskLevel.HIGH);
        older.setPredictedAt(sameInstant);
        predictionRepository.save(older);

        Prediction newer = new Prediction();
        newer.setStudent(student);
        newer.setModelVersionLabel("1.0.0");
        newer.setPredictionType(PredictionType.PREDICTION);
        newer.setPredictedClass("EXCELLENT");
        newer.setRiskLevel(RiskLevel.LOW);
        newer.setPredictedAt(sameInstant);
        predictionRepository.save(newer);

        // Should NOT match riskLevel=HIGH since newer (higher id) is LOW!
        mockMvc.perform(get("/api/v1/students?q=SV_FIX3&riskLevel=HIGH")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));

        mockMvc.perform(get("/api/v1/students?q=SV_FIX3&riskLevel=LOW")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    private long createStudent(String username, String email, String code) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/students")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", username, "email", email, "password", "Pass@1234",
                                "studentCode", code, "fullName", "Student " + code, "major", "CS", "enrollmentYear", 2024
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
                        .content(objectMapper.writeValueAsString(Map.of("code", code, "name", name, "startDate", start, "endDate", end, "isCurrent", false))))
                .andExpect(status().isCreated()).andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private void createAcademicRecord(long studentId, long courseId, long semId) throws Exception {
        mockMvc.perform(post("/api/v1/academic-records")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", studentId, "courseId", courseId, "semesterId", semId,
                                "score", 6.0, "attendanceRate", 70.0, "studyHours", 5.0, "assignmentCompletion", 60.0
                        ))))
                .andExpect(status().isCreated());
    }
}

