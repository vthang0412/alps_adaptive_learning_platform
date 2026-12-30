package com.alps.learningpath;

import com.alps.academic.StudentPerformanceService;
import com.alps.academic.dto.StudentPerformanceResponse;
import com.alps.academic.dto.WeakCourseDto;
import com.alps.ai.AiServiceClient;
import com.alps.ai.dto.AiFeaturesDto;
import com.alps.ai.dto.AiRecommendRequest;
import com.alps.ai.dto.AiRecommendResult;
import com.alps.common.exception.AiServiceUnavailableException;
import com.alps.common.exception.ResourceNotFoundException;
import com.alps.learningpath.dto.*;
import com.alps.prediction.Prediction;
import com.alps.prediction.PredictionRepository;
import com.alps.prediction.PredictionType;
import com.alps.prediction.RiskLevel;
import com.alps.prediction.StudentFeatureAggregator;
import com.alps.security.AccessControlService;
import com.alps.student.Student;
import com.alps.student.StudentRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class LearningPathService {

    private final LearningPathRepository learningPathRepository;
    private final LearningGoalRepository learningGoalRepository;
    private final StudentRepository studentRepository;
    private final PredictionRepository predictionRepository;
    private final StudentFeatureAggregator featureAggregator;
    private final StudentPerformanceService studentPerformanceService;
    private final AiServiceClient aiServiceClient;
    private final AccessControlService accessControlService;
    private final TransactionTemplate writeTx;
    private final TransactionTemplate readTx;

    public LearningPathService(
            LearningPathRepository learningPathRepository,
            LearningGoalRepository learningGoalRepository,
            StudentRepository studentRepository,
            PredictionRepository predictionRepository,
            StudentFeatureAggregator featureAggregator,
            StudentPerformanceService studentPerformanceService,
            AiServiceClient aiServiceClient,
            AccessControlService accessControlService,
            PlatformTransactionManager transactionManager
    ) {
        this.learningPathRepository = learningPathRepository;
        this.learningGoalRepository = learningGoalRepository;
        this.studentRepository = studentRepository;
        this.predictionRepository = predictionRepository;
        this.featureAggregator = featureAggregator;
        this.studentPerformanceService = studentPerformanceService;
        this.aiServiceClient = aiServiceClient;
        this.accessControlService = accessControlService;
        this.writeTx = new TransactionTemplate(transactionManager);
        this.readTx = new TransactionTemplate(transactionManager);
        this.readTx.setReadOnly(true);
    }

    @Transactional(readOnly = true)
    public StudentLearningPathsResponse getStudentLearningPaths(Long studentId) {
        accessControlService.assertCanReadStudent(studentId);
        return getStudentLearningPathsUnchecked(studentId);
    }

    @Transactional(readOnly = true)
    public StudentLearningPathsResponse getStudentLearningPathsUnchecked(Long studentId) {
        List<LearningPathResponse> paths = learningPathRepository.findByStudentIdWithGoals(studentId)
                .stream()
                .map(LearningPathResponse::from)
                .toList();
        return new StudentLearningPathsResponse(studentId, paths);
    }

    @Transactional
    public LearningPathResponse createManual(Long studentId, CreateLearningPathRequest req) {
        accessControlService.assertCanManageStudentLearningPath(studentId);
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + studentId));

        LearningPath path = new LearningPath();
        path.setStudent(student);
        path.setTitle(truncate(req.title().trim(), 255));
        path.setDescription(req.description());
        path.setTargetSkillOrCourse(truncate(req.targetSkillOrCourse(), 200));
        path.setRecommendedActivity(req.recommendedActivity());
        path.setRecommendationReason(req.recommendationReason());
        path.setPriority(req.priority() != null ? req.priority() : PriorityLevel.MEDIUM);
        path.setStartDate(req.startDate() != null ? req.startDate() : LocalDate.now());
        path.setEndDate(req.endDate());
        path.setStatus(PathStatus.ACTIVE);
        path.setSource(LearningPathSource.MANUAL);

        if (req.goals() != null) {
            for (CreateLearningGoalRequest gReq : req.goals()) {
                path.addGoal(buildGoal(gReq));
            }
        }
        return LearningPathResponse.from(learningPathRepository.save(path));
    }

    private record RecommendContext(AiRecommendRequest aiRequest, Long latestPredictionId, RiskLevel latestRiskLevel) {}

    public StudentLearningPathsResponse recommendForStudent(Long studentId, int nRecommendations) {
        // Phase 1: short read-only transaction (no HTTP call while holding DB connection)
        RecommendContext ctx = readTx.execute(status -> {
            accessControlService.assertCanReadStudent(studentId);
            if (!studentRepository.existsById(studentId)) {
                throw new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + studentId);
            }
            AiFeaturesDto features = featureAggregator.aggregate(studentId);
            StudentPerformanceResponse perf = studentPerformanceService.buildPerformanceUnchecked(studentId);
            List<String> weakCourses = perf.weakCourses().stream().map(WeakCourseDto::courseCode).toList();
            Prediction latestPred = predictionRepository
                    .findFirstByStudentIdAndPredictionTypeOrderByPredictedAtDescIdDesc(studentId, PredictionType.PREDICTION)
                    .orElse(null);

            AiRecommendRequest aiReq = new AiRecommendRequest(
                    studentId,
                    Math.min(Math.max(1, nRecommendations), 20),
                    features,
                    latestPred != null ? latestPred.getPredictedClass() : null,
                    latestPred != null && latestPred.getRiskLevel() != null ? latestPred.getRiskLevel().name() : null,
                    weakCourses
            );
            return new RecommendContext(
                    aiReq,
                    latestPred != null ? latestPred.getId() : null,
                    latestPred != null ? latestPred.getRiskLevel() : null
            );
        });

        // Phase 2: external HTTP call OUTSIDE any DB transaction
        AiRecommendResult result = aiServiceClient.recommend(ctx.aiRequest());

        // Phase 3: short write transaction to archive previous AI paths and persist new ones
        return writeTx.execute(status -> {
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + studentId));
            Prediction latestPred = ctx.latestPredictionId() != null
                    ? predictionRepository.findById(ctx.latestPredictionId()).orElse(null)
                    : null;

            List<LearningPath> newPaths = buildRecommendedPaths(student, latestPred, ctx.latestRiskLevel(), result);
            if (newPaths.isEmpty()) {
                throw new AiServiceUnavailableException("AI Service không trả về gợi ý lộ trình học tập hợp lệ");
            }

            List<LearningPath> priorAiPaths = learningPathRepository.findByStudentIdAndStatusAndSource(
                    studentId, PathStatus.ACTIVE, LearningPathSource.AI_RECOMMENDED);
            for (LearningPath prior : priorAiPaths) {
                prior.setStatus(PathStatus.ARCHIVED);
                learningPathRepository.save(prior);
            }

            List<LearningPathResponse> savedResponses = new ArrayList<>();
            for (LearningPath lp : newPaths) {
                savedResponses.add(LearningPathResponse.from(learningPathRepository.save(lp)));
            }
            return new StudentLearningPathsResponse(studentId, savedResponses);
        });
    }

    @Transactional
    public LearningPathResponse updatePath(Long pathId, UpdateLearningPathRequest req) {
        LearningPath path = findPathById(pathId);
        accessControlService.assertCanManageStudentLearningPath(path.getStudent().getId());
        path.setTitle(truncate(req.title().trim(), 255));
        path.setDescription(req.description());
        path.setTargetSkillOrCourse(truncate(req.targetSkillOrCourse(), 200));
        path.setRecommendedActivity(req.recommendedActivity());
        path.setRecommendationReason(req.recommendationReason());
        if (req.priority() != null) path.setPriority(req.priority());
        path.setStartDate(req.startDate());
        path.setEndDate(req.endDate());
        return LearningPathResponse.from(learningPathRepository.save(path));
    }

    @Transactional
    public LearningPathResponse updatePathStatus(Long pathId, UpdatePathStatusRequest req) {
        LearningPath path = findPathById(pathId);
        accessControlService.assertCanManageStudentLearningPath(path.getStudent().getId());
        path.setStatus(req.status());
        return LearningPathResponse.from(learningPathRepository.save(path));
    }

    @Transactional
    public LearningGoalResponse addGoal(Long pathId, CreateLearningGoalRequest req) {
        LearningPath path = findPathById(pathId);
        accessControlService.assertCanManageStudentLearningPath(path.getStudent().getId());
        LearningGoal goal = buildGoal(req);
        goal.setLearningPath(path);
        LearningGoal savedGoal = learningGoalRepository.save(goal);
        if (path.getStatus() == PathStatus.COMPLETED) {
            path.setStatus(PathStatus.ACTIVE);
            learningPathRepository.save(path);
        }
        return LearningGoalResponse.from(savedGoal);
    }

    @Transactional
    public GoalStatusUpdateResponse updateGoalStatus(Long goalId, UpdateGoalStatusRequest req) {
        LearningGoal goal = learningGoalRepository.findByIdWithPathAndStudent(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mục tiêu học tập với ID: " + goalId));
        LearningPath path = goal.getLearningPath();
        accessControlService.assertCanUpdateStudentGoal(path.getStudent().getId());

        goal.setStatus(req.status());
        goal.setCompletedAt(req.status() == GoalStatus.COMPLETED ? Instant.now() : null);
        learningGoalRepository.save(goal);

        LearningPath refreshed = learningPathRepository.findById(path.getId()).orElseThrow();
        List<LearningGoal> goals = refreshed.getGoals();
        boolean allCompleted = !goals.isEmpty() && goals.stream().allMatch(g -> g.getStatus() == GoalStatus.COMPLETED);
        if (allCompleted) {
            refreshed.setStatus(PathStatus.COMPLETED);
        } else if (refreshed.getStatus() == PathStatus.COMPLETED) {
            refreshed.setStatus(PathStatus.ACTIVE);
        }
        learningPathRepository.save(refreshed);

        return new GoalStatusUpdateResponse(
                LearningGoalResponse.from(goal),
                refreshed.calculateProgressPercent(),
                refreshed.getStatus().name()
        );
    }

    private List<LearningPath> buildRecommendedPaths(
            Student student,
            Prediction latestPred,
            RiskLevel latestRiskLevel,
            AiRecommendResult result
    ) {
        List<LearningPath> list = new ArrayList<>();
        PriorityLevel defaultPriority = latestRiskLevel == RiskLevel.HIGH ? PriorityLevel.HIGH : PriorityLevel.MEDIUM;

        if (result.learningPaths() != null && !result.learningPaths().isEmpty()) {
            for (AiRecommendResult.RecommendedPathDto dto : result.learningPaths()) {
                LearningPath lp = new LearningPath();
                lp.setStudent(student);
                lp.setPrediction(latestPred);
                lp.setSource(LearningPathSource.AI_RECOMMENDED);
                lp.setTitle(truncate(dto.title() != null ? dto.title() : "Lộ trình học tập đề xuất", 255));
                lp.setDescription(dto.description());
                lp.setTargetSkillOrCourse(truncate(dto.targetSkillOrCourse(), 200));
                lp.setRecommendedActivity(dto.recommendedActivity());
                lp.setRecommendationReason(dto.recommendationReason() != null ? dto.recommendationReason() : result.explanation());
                lp.setPriority(PriorityLevel.parseOrDefault(dto.priority(), defaultPriority));
                lp.setStartDate(dto.startDate() != null ? dto.startDate() : LocalDate.now());
                lp.setEndDate(dto.endDate() != null ? dto.endDate() : LocalDate.now().plusWeeks(8));
                lp.setStatus(PathStatus.ACTIVE);
                if (dto.goals() != null) {
                    for (AiRecommendResult.RecommendedGoalDto gDto : dto.goals()) {
                        LearningGoal g = new LearningGoal();
                        g.setTitle(truncate(gDto.title() != null ? gDto.title() : "Mục tiêu học tập", 255));
                        g.setDescription(gDto.description());
                        g.setTargetSubject(truncate(gDto.targetSubject(), 200));
                        g.setRecommendedActivity(gDto.recommendedActivity());
                        g.setReason(gDto.reason());
                        g.setPriority(PriorityLevel.parseOrDefault(gDto.priority(), defaultPriority));
                        g.setDueDate(gDto.dueDate() != null ? gDto.dueDate() : LocalDate.now().plusWeeks(4));
                        g.setStatus(GoalStatus.PENDING);
                        lp.addGoal(g);
                    }
                }
                list.add(lp);
            }
        } else if (result.recommendedCourses() != null && !result.recommendedCourses().isEmpty()) {
            LearningPath lp = new LearningPath();
            lp.setStudent(student);
            lp.setPrediction(latestPred);
            lp.setSource(LearningPathSource.AI_RECOMMENDED);
            lp.setTitle("Lộ trình học tập đề xuất");
            lp.setDescription("Lộ trình cá nhân hóa được đề xuất từ hệ thống AI dựa trên kết quả học tập hiện tại");
            lp.setTargetSkillOrCourse(truncate(String.join(", ", result.recommendedCourses()), 200));
            lp.setRecommendedActivity("Hoàn thành các môn học và mục tiêu ôn tập được đề xuất");
            lp.setRecommendationReason(result.explanation());
            lp.setPriority(defaultPriority);
            lp.setStartDate(LocalDate.now());
            lp.setEndDate(LocalDate.now().plusWeeks(8));
            lp.setStatus(PathStatus.ACTIVE);

            for (String course : result.recommendedCourses()) {
                LearningGoal g = new LearningGoal();
                g.setTitle(truncate("Cải thiện / Hoàn thành: " + course, 255));
                g.setTargetSubject(truncate(course, 200));
                g.setRecommendedActivity("Ôn tập kiến thức và hoàn thành bài tập môn " + course);
                g.setReason(result.explanation());
                g.setPriority(defaultPriority);
                g.setDueDate(LocalDate.now().plusWeeks(4));
                g.setStatus(GoalStatus.PENDING);
                lp.addGoal(g);
            }
            list.add(lp);
        }
        return list;
    }

    private LearningGoal buildGoal(CreateLearningGoalRequest req) {
        LearningGoal g = new LearningGoal();
        g.setTitle(truncate(req.title().trim(), 255));
        g.setDescription(req.description());
        g.setTargetSubject(truncate(req.targetSubject(), 200));
        g.setRecommendedActivity(req.recommendedActivity());
        g.setReason(req.reason());
        g.setPriority(req.priority() != null ? req.priority() : PriorityLevel.MEDIUM);
        g.setDueDate(req.dueDate());
        g.setStatus(GoalStatus.PENDING);
        return g;
    }

    private static String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }

    private LearningPath findPathById(Long pathId) {
        return learningPathRepository.findById(pathId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lộ trình học tập với ID: " + pathId));
    }
}
