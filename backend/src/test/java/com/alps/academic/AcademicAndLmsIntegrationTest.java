package com.alps.academic;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
class AcademicAndLmsIntegrationTest {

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

    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
        userRepository.findByUsernameIgnoreCase("acad_admin").orElseGet(() -> {
            User u = new User();
            u.setUsername("acad_admin");
            u.setEmail("acad_admin@alps.edu.vn");
            u.setPasswordHash(passwordEncoder.encode("Admin@123"));
            u.setRole(adminRole);
            u.setStatus(UserStatus.ACTIVE);
            return userRepository.save(u);
        });
        adminToken = login("acad_admin", "Admin@123");
    }

    private String login(String id, String pw) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("identifier", id, "password", pw))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("accessToken").asText();
    }

    @Test
    void academicRecordsValidationGpaComputationLmsAndRbacWorkEndToEnd() throws Exception {
        long advisorId = createAdvisor("acad_adv", "acad_adv@alps.edu.vn", "ADV_AC1");
        long student1Id = createStudent("acad_sv1", "acad_sv1@alps.edu.vn", "SV_AC1", advisorId);
        long student2Id = createStudent("acad_sv2", "acad_sv2@alps.edu.vn", "SV_AC2", null);

        String student1Token = login("acad_sv1", "Pass@1234");
        String advisorToken = login("acad_adv", "Pass@1234");

        // Create courses & semester
        long c1Id = createCourse("CS101", "Nhap mon Lap trinh", 3);
        long c2Id = createCourse("MATH201", "Xac suat Thong ke", 4);
        long semId = createSemester("2026-1", "Hoc ky 1 2026-2027", "2026-09-01", "2027-01-15", true);

        // Out-of-range score -> 400 with fieldErrors
        mockMvc.perform(post("/api/v1/academic-records")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", student1Id,
                                "courseId", c1Id,
                                "semesterId", semId,
                                "score", 12.0,
                                "attendanceRate", 120.0,
                                "studyHours", 10.0,
                                "assignmentCompletion", 90.0
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.score").exists())
                .andExpect(jsonPath("$.fieldErrors.attendanceRate").exists());

        // Create 2 valid records: c1 (3 credits, score 8.5 -> gpa 3.40), c2 (4 credits, score 5.0 -> gpa 2.00, weak course!)
        // Weighted GPA = (3.40*3 + 2.00*4)/7 = (10.2 + 8.0)/7 = 2.60
        MvcResult rec1 = mockMvc.perform(post("/api/v1/academic-records")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", student1Id,
                                "courseId", c1Id,
                                "semesterId", semId,
                                "score", 8.5,
                                "attendanceRate", 90.0,
                                "studyHours", 12.0,
                                "assignmentCompletion", 85.0
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.gpa").value(3.4))
                .andReturn();
        long rec1Id = objectMapper.readTree(rec1.getResponse().getContentAsString()).get("id").asLong();

        // Duplicate (student, course, semester) -> 409
        mockMvc.perform(post("/api/v1/academic-records")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", student1Id,
                                "courseId", c1Id,
                                "semesterId", semId,
                                "score", 8.0,
                                "attendanceRate", 80.0,
                                "studyHours", 8.0,
                                "assignmentCompletion", 80.0
                        ))))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/academic-records")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", student1Id,
                                "courseId", c2Id,
                                "semesterId", semId,
                                "score", 5.0,
                                "attendanceRate", 60.0,
                                "studyHours", 4.0,
                                "assignmentCompletion", 55.0
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.gpa").value(2.0));

        // Student1 reads own performance -> cumulativeGpa=2.6, 1 weak course MATH201
        mockMvc.perform(get("/api/v1/students/" + student1Id + "/performance")
                        .header("Authorization", "Bearer " + student1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cumulativeGpa").value(2.6))
                .andExpect(jsonPath("$.weakCourses.length()").value(1))
                .andExpect(jsonPath("$.weakCourses[0].courseCode").value("MATH201"));

        // RBAC: Student1 cannot read student2's records or write records; Advisor reads student1 but not student2
        mockMvc.perform(get("/api/v1/academic-records?studentId=" + student2Id)
                        .header("Authorization", "Bearer " + student1Token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/academic-records?studentId=" + student1Id)
                        .header("Authorization", "Bearer " + advisorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));
        mockMvc.perform(get("/api/v1/academic-records?studentId=" + student2Id)
                        .header("Authorization", "Bearer " + advisorToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/academic-records")
                        .header("Authorization", "Bearer " + student1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", student1Id, "courseId", c1Id, "semesterId", semId,
                                "score", 9.0, "attendanceRate", 90.0, "studyHours", 10.0, "assignmentCompletion", 90.0
                        ))))
                .andExpect(status().isForbidden());

        // LMS activity CRUD & Student read
        MvcResult actRes = mockMvc.perform(post("/api/v1/learning-activities")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", student1Id,
                                "loginCount", 5,
                                "resourceViews", 12,
                                "quizAttempts", 3,
                                "activeMinutes", 95,
                                "activityDate", "2026-12-28"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        long actId = objectMapper.readTree(actRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/v1/students/" + student1Id + "/activities")
                        .header("Authorization", "Bearer " + student1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        // Update & delete record + audit logs check
        mockMvc.perform(put("/api/v1/academic-records/" + rec1Id)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", student1Id,
                                "courseId", c1Id,
                                "semesterId", semId,
                                "score", 9.0,
                                "attendanceRate", 95.0,
                                "studyHours", 14.0,
                                "assignmentCompletion", 90.0
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gpa").value(3.6));

        mockMvc.perform(delete("/api/v1/learning-activities/" + actId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        long adminUserId = userRepository.findByUsernameIgnoreCase("acad_admin").orElseThrow().getId();
        mockMvc.perform(get("/api/v1/audit-logs?entityType=ACADEMIC_RECORD&actorUserId=" + adminUserId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3));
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
        body.put("major", "CNTT");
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
                        .content(objectMapper.writeValueAsString(Map.of(
                                "courseCode", code, "courseName", name, "credits", credits, "department", "CNTT"
                        ))))
                .andExpect(status().isCreated()).andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private long createSemester(String code, String name, String start, String end, boolean isCurrent) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/semesters")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "code", code, "name", name, "startDate", start, "endDate", end, "isCurrent", isCurrent
                        ))))
                .andExpect(status().isCreated()).andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }
}

