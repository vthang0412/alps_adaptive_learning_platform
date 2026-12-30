package com.alps.dashboard;

import com.alps.academic.AcademicRecord;
import com.alps.academic.AcademicRecordRepository;
import com.alps.academic.CourseRepository;
import com.alps.academic.StudentPerformanceService;
import com.alps.academic.dto.StudentPerformanceResponse;
import com.alps.advisor.Advisor;
import com.alps.advisor.AdvisorRepository;
import com.alps.ai.AiServiceClient;
import com.alps.ai.ModelVersionService;
import com.alps.common.exception.ResourceNotFoundException;
import com.alps.dashboard.dto.AdminDashboardResponse;
import com.alps.dashboard.dto.AdvisorDashboardResponse;
import com.alps.dashboard.dto.StudentDashboardResponse;
import com.alps.learningpath.GoalStatus;
import com.alps.learningpath.LearningGoal;
import com.alps.learningpath.LearningPath;
import com.alps.learningpath.LearningPathRepository;
import com.alps.learningpath.PathStatus;
import com.alps.learningpath.dto.LearningPathResponse;
import com.alps.lms.LearningActivityRepository;
import com.alps.lms.dto.LearningActivityResponse;
import com.alps.prediction.Prediction;
import com.alps.prediction.PredictionRepository;
import com.alps.prediction.PredictionType;
import com.alps.prediction.RiskLevel;
import com.alps.prediction.dto.PredictionResponse;
import com.alps.security.AccessControlService;
import com.alps.student.Student;
import com.alps.student.StudentRepository;
import com.alps.student.dto.StudentResponse;
import com.alps.user.RoleName;
import com.alps.user.UserRepository;
import com.alps.user.UserStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class DashboardService {

    private final StudentRepository studentRepository;
    private final AdvisorRepository advisorRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final AcademicRecordRepository academicRecordRepository;
    private final LearningActivityRepository learningActivityRepository;
    private final PredictionRepository predictionRepository;
    private final LearningPathRepository learningPathRepository;
    private final StudentPerformanceService studentPerformanceService;
    private final ModelVersionService modelVersionService;
    private final AiServiceClient aiServiceClient;
    private final AccessControlService accessControlService;
    private final ObjectMapper objectMapper;
    private final TransactionTemplate readTx;

    public DashboardService(
            StudentRepository studentRepository,
            AdvisorRepository advisorRepository,
            UserRepository userRepository,
            CourseRepository courseRepository,
            AcademicRecordRepository academicRecordRepository,
            LearningActivityRepository learningActivityRepository,
            PredictionRepository predictionRepository,
            LearningPathRepository learningPathRepository,
            StudentPerformanceService studentPerformanceService,
            ModelVersionService modelVersionService,
            AiServiceClient aiServiceClient,
            AccessControlService accessControlService,
            ObjectMapper objectMapper,
            PlatformTransactionManager transactionManager
    ) {
        this.studentRepository = studentRepository;
        this.advisorRepository = advisorRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.academicRecordRepository = academicRecordRepository;
        this.learningActivityRepository = learningActivityRepository;
        this.predictionRepository = predictionRepository;
        this.learningPathRepository = learningPathRepository;
        this.studentPerformanceService = studentPerformanceService;
        this.modelVersionService = modelVersionService;
        this.aiServiceClient = aiServiceClient;
        this.accessControlService = accessControlService;
        this.objectMapper = objectMapper;
        this.readTx = new TransactionTemplate(transactionManager);
        this.readTx.setReadOnly(true);
    }

    @Transactional(readOnly = true)
    public StudentDashboardResponse getMyStudentDashboard() {
        Long studentId = accessControlService.requireCurrentStudentId();
        return getStudentDashboard(studentId);
    }

    @Transactional(readOnly = true)
    public StudentDashboardResponse getStudentDashboard(Long studentId) {
        accessControlService.assertCanReadStudent(studentId);
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + studentId));

        StudentPerformanceResponse perf = studentPerformanceService.buildPerformanceUnchecked(studentId);
        PredictionResponse latestPrediction = predictionRepository
                .findFirstByStudentIdAndPredictionTypeOrderByPredictedAtDescIdDesc(studentId, PredictionType.PREDICTION)
                .map(p -> PredictionResponse.from(p, objectMapper))
                .orElse(null);
        PredictionResponse latestClassification = predictionRepository
                .findFirstByStudentIdAndPredictionTypeOrderByPredictedAtDescIdDesc(studentId, PredictionType.CLASSIFICATION)
                .map(p -> PredictionResponse.from(p, objectMapper))
                .orElse(null);
        PredictionResponse latestClustering = predictionRepository
                .findFirstByStudentIdAndPredictionTypeOrderByPredictedAtDescIdDesc(studentId, PredictionType.CLUSTERING)
                .map(p -> PredictionResponse.from(p, objectMapper))
                .orElse(null);

        List<LearningPath> activePaths = learningPathRepository.findByStudentIdAndStatusWithGoals(studentId, PathStatus.ACTIVE);
        List<LearningPathResponse> activePathResponses = activePaths.stream().map(LearningPathResponse::from).toList();
        double overallProgress = computeOverallGoalProgress(activePaths);

        List<LearningActivityResponse> recentActivities = learningActivityRepository
                .findTop10ByStudentIdOrderByActivityDateDesc(studentId)
                .stream()
                .map(LearningActivityResponse::from)
                .toList();

        List<PredictionResponse> predictionHistory = predictionRepository
                .findTop10ByStudentIdOrderByPredictedAtDescIdDesc(studentId)
                .stream()
                .map(p -> PredictionResponse.from(p, objectMapper))
                .toList();

        return new StudentDashboardResponse(
                StudentResponse.from(student),
                perf.cumulativeGpa(),
                perf.averageAttendanceRate(),
                perf.averageStudyHours(),
                perf.averageAssignmentCompletion(),
                perf.semesterTrends(),
                latestPrediction,
                latestClassification,
                latestClustering,
                perf.weakCourses(),
                activePathResponses,
                overallProgress,
                recentActivities,
                predictionHistory
        );
    }

    @Transactional(readOnly = true)
    public AdvisorDashboardResponse getAdvisorDashboard(Long requestedAdvisorId) {
        Long advisorId = accessControlService.resolveTargetAdvisorId(requestedAdvisorId);
        Advisor advisor = advisorRepository.findById(advisorId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cố vấn với ID: " + advisorId));

        List<Student> students = studentRepository.findByCurrentAdvisorId(advisorId);
        Map<String, Long> classificationDist = new LinkedHashMap<>();
        Map<String, Long> riskDist = new LinkedHashMap<>();
        riskDist.put("LOW", 0L);
        riskDist.put("MEDIUM", 0L);
        riskDist.put("HIGH", 0L);

        List<AdvisorDashboardResponse.HighRiskStudentSummary> highRisk = new ArrayList<>();

        for (Student s : students) {
            Prediction latestPred = predictionRepository
                    .findFirstByStudentIdAndPredictionTypeOrderByPredictedAtDescIdDesc(s.getId(), PredictionType.PREDICTION)
                    .orElse(null);
            Prediction latestClass = predictionRepository
                    .findFirstByStudentIdAndPredictionTypeOrderByPredictedAtDescIdDesc(s.getId(), PredictionType.CLASSIFICATION)
                    .orElse(null);

            String effectiveClass = resolveEffectiveClass(latestPred, latestClass);
            if (effectiveClass != null) {
                classificationDist.merge(effectiveClass, 1L, Long::sum);
            }

            if (latestPred != null && latestPred.getRiskLevel() != null) {
                String riskKey = latestPred.getRiskLevel().name();
                riskDist.merge(riskKey, 1L, Long::sum);
                if (latestPred.getRiskLevel() == RiskLevel.HIGH) {
                    BigDecimal gpa = studentPerformanceService.buildPerformanceUnchecked(s.getId()).cumulativeGpa();
                    highRisk.add(new AdvisorDashboardResponse.HighRiskStudentSummary(
                            s.getId(),
                            s.getStudentCode(),
                            s.getFullName(),
                            s.getMajor(),
                            gpa,
                            effectiveClass,
                            riskKey,
                            latestPred.getPredictedAt()
                    ));
                }
            }
        }

        List<AdvisorDashboardResponse.CohortSemesterTrend> semesterTrends = buildCohortTrends(students);

        return new AdvisorDashboardResponse(
                advisor.getId(),
                advisor.getAdvisorCode(),
                advisor.getFullName(),
                students.size(),
                classificationDist,
                riskDist,
                highRisk,
                semesterTrends
        );
    }

    public AdminDashboardResponse getAdminDashboard() {
        // Run external AI health probe OUTSIDE any DB transaction so HikariCP connections are never held during HTTP I/O
        var aiHealth = aiServiceClient.checkHealth();
        return readTx.execute(status -> {
            Map<String, Long> usersByRole = new LinkedHashMap<>();
            for (RoleName role : RoleName.values()) {
                usersByRole.put(role.name(), userRepository.countByRoleName(role));
            }
            Map<String, Long> usersByStatus = new LinkedHashMap<>();
            for (UserStatus uStatus : UserStatus.values()) {
                usersByStatus.put(uStatus.name(), userRepository.countByStatus(uStatus));
            }

            return new AdminDashboardResponse(
                    userRepository.count(),
                    usersByRole,
                    usersByStatus,
                    studentRepository.count(),
                    advisorRepository.count(),
                    courseRepository.count(),
                    academicRecordRepository.count(),
                    predictionRepository.count(),
                    "UP",
                    aiHealth,
                    modelVersionService.getActiveModels()
            );
        });
    }

    private String resolveEffectiveClass(Prediction latestPred, Prediction latestClass) {
        if (latestClass != null && latestClass.getPredictedClass() != null) {
            if (latestPred == null || latestClass.getPredictedAt().isAfter(latestPred.getPredictedAt())) {
                return latestClass.getPredictedClass();
            }
        }
        return latestPred != null ? latestPred.getPredictedClass() : null;
    }

    private double computeOverallGoalProgress(List<LearningPath> paths) {
        List<LearningGoal> allGoals = paths.stream().flatMap(p -> p.getGoals().stream()).toList();
        if (allGoals.isEmpty()) {
            return 0.0;
        }
        long completed = allGoals.stream().filter(g -> g.getStatus() == GoalStatus.COMPLETED).count();
        return Math.round((completed * 10000.0) / allGoals.size()) / 100.0;
    }

    private List<AdvisorDashboardResponse.CohortSemesterTrend> buildCohortTrends(List<Student> students) {
        if (students.isEmpty()) {
            return List.of();
        }
        List<Long> ids = students.stream().map(Student::getId).toList();
        List<AcademicRecord> records = academicRecordRepository.findAllByStudentIdInWithDetails(ids);
        Map<String, List<AcademicRecord>> bySem = new LinkedHashMap<>();
        for (AcademicRecord ar : records) {
            bySem.computeIfAbsent(ar.getSemester().getCode(), k -> new ArrayList<>()).add(ar);
        }
        return bySem.values().stream()
                .map(list -> {
                    String code = list.get(0).getSemester().getCode();
                    String name = list.get(0).getSemester().getName();
                    BigDecimal avgGpa = StudentPerformanceService.average(list.stream().map(AcademicRecord::getGpa).toList())
                            .setScale(2, RoundingMode.HALF_UP);
                    long distinctStudents = list.stream().map(r -> r.getStudent().getId()).distinct().count();
                    return new AdvisorDashboardResponse.CohortSemesterTrend(code, name, avgGpa, distinctStudents);
                })
                .toList();
    }
}

