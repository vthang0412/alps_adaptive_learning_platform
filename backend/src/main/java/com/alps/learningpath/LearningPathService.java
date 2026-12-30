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
import org.springframework.transaction.annotation.Transactional;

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

    public LearningPathService(
            LearningPathRepository learningPathRepository,
            LearningGoalRepository learningGoalRepository,
            StudentRepository studentRepository,
            PredictionRepository predictionRepository,
            StudentFeatureAggregator featureAggregator,
            StudentPerformanceService studentPerformanceService,
            AiServiceClient aiServiceClient,
            AccessControlService accessControlService
    ) {
        this.learningPathRepository = learningPathRepository;
        this.learningGoalRepository = learningGoalRepository;
        this.studentRepository = studentRepository;
        this.predictionRepository = predictionRepository;
        this.featureAggregator = featureAggregator;
        this.studentPerformanceService = studentPerformanceService;
        this.aiServiceClient = aiServiceClient;
        this.accessControlService = accessControlService;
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
        path.setTitle(req.title().trim());
        path.setDescription(req.description());
        path.setTargetSkillOrCourse(req.targetSkillOrCourse());
        path.setRecommendedActivity(req.recommendedActivity());
        path.setRecommendationReason(req.recommendationReason());
        path.setPriority(req.priority() != null ? req.priority() : PriorityLevel.MEDIUM);
        path.setStartDate(req.startDate() != null ? req.startDate() : LocalDate.now());
        path.setEndDate(req.endDate());
        path.setStatus(PathStatus.ACTIVE);

        if (req.goals() != null) {
            for (CreateLearningGoalRequest gReq : req.goals()) {
                path.addGoal(buildGoal(gReq));
            }
        }
        return LearningPathResponse.from(learningPathRepository.save(path));
    }

    @Transactional
    public StudentLearningPathsResponse recommendForStudent(Long studentId, int nRecommendations) {
        accessControlService.assertCanReadStudent(studentId);
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + studentId));

        AiFeaturesDto features = featureAggregator.aggregate(studentId);
        StudentPerformanceResponse perf = studentPerformanceService.buildPerformanceUnchecked(studentId);
        List<String> weakCourses = perf.weakCourses().stream().map(WeakCourseDto::courseCode).toList();
        Prediction latestPred = predictionRepository
                .findFirstByStudentIdAndPredictionTypeOrderByPredictedAtDesc(studentId, PredictionType.PREDICTION)
                .orElse(null);

        AiRecommendRequest aiReq = new AiRecommendRequest(
                studentId,
                Math.min(Math.max(1, nRecommendations), 20),
                features,
                latestPred != null ? latestPred.getPredictedClass() : null,
                latestPred != null && latestPred.getRiskLevel() != null ? latestPred.getRiskLevel().name() : null,
                weakCourses
        );

        // External call BEFORE any DB state mutation (so 503 leaves DB clean)
        AiRecommendResult result = aiServiceClient.recommend(aiReq);

        List<LearningPath> newPaths = buildRecommendedPaths(student, latestPred, result);
        if (newPaths.isEmpty()) {
            throw new AiServiceUnavailableException("AI Service không trả về gợi ý lộ trình học tập hợp lệ");
        }

        // Archive previous ACTIVE AI-generated learning paths while keeping manual paths untouched
        List<LearningPath> priorAiPaths = learningPathRepository.findByStudentIdAndStatusAndPredictionIsNotNull(studentId, PathStatus.ACTIVE);
        for (LearningPath prior : priorAiPaths) {
            prior.setStatus(PathStatus.ARCHIVED);
            learningPathRepository.save(prior);
        }

        List<LearningPathResponse> savedResponses = new ArrayList<>();
        for (LearningPath lp : newPaths) {
            savedResponses.add(LearningPathResponse.from(learningPathRepository.save(lp)));
        }
        return new StudentLearningPathsResponse(studentId, savedResponses);
    }

    @Transactional
    public LearningPathResponse updatePath(Long pathId, UpdateLearningPathRequest req) {
        LearningPath path = findPathById(pathId);
        accessControlService.assertCanManageStudentLearningPath(path.getStudent().getId());
        path.setTitle(req.title().trim());
        path.setDescription(req.description());
        path.setTargetSkillOrCourse(req.targetSkillOrCourse());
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
        path.addGoal(goal);
        if (path.getStatus() == PathStatus.COMPLETED) {
            path.setStatus(PathStatus.ACTIVE);
        }
        learningPathRepository.save(path);
        return LearningGoalResponse.from(goal);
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

        // Reload path goals and synchronize parent status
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

    private List<LearningPath> buildRecommendedPaths(Student student, Prediction latestPred, AiRecommendResult result) {
        List<LearningPath> list = new ArrayList<>();
        PriorityLevel defaultPriority = (latestPred != null && latestPred.getRiskLevel() == RiskLevel.HIGH)
                ? PriorityLevel.HIGH
                : PriorityLevel.MEDIUM;

        if (result.learningPaths() != null && !result.learningPaths().isEmpty()) {
            for (AiRecommendResult.RecommendedPathDto dto : result.learningPaths()) {
                LearningPath lp = new LearningPath();
                lp.setStudent(student);
                lp.setPrediction(latestPred);
                lp.setTitle(dto.title() != null ? dto.title() : "Lộ trình học tập đề xuất");
                lp.setDescription(dto.description());
                lp.setTargetSkillOrCourse(dto.targetSkillOrCourse());
                lp.setRecommendedActivity(dto.recommendedActivity());
                lp.setRecommendationReason(dto.recommendationReason() != null ? dto.recommendationReason() : result.explanation());
                lp.setPriority(PriorityLevel.parseOrDefault(dto.priority(), defaultPriority));
                lp.setStartDate(dto.startDate() != null ? dto.startDate() : LocalDate.now());
                lp.setEndDate(dto.endDate() != null ? dto.endDate() : LocalDate.now().plusWeeks(8));
                lp.setStatus(PathStatus.ACTIVE);
                if (dto.goals() != null) {
                    for (AiRecommendResult.RecommendedGoalDto gDto : dto.goals()) {
                        LearningGoal g = new LearningGoal();
                        g.setTitle(gDto.title() != null ? gDto.title() : "Mục tiêu học tập");
                        g.setDescription(gDto.description());
                        g.setTargetSubject(gDto.targetSubject());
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
            lp.setTitle("Lộ trình học tập đề xuất");
            lp.setDescription("Lộ trình cá nhân hóa được đề xuất từ hệ thống AI dựa trên kết quả học tập hiện tại");
            lp.setTargetSkillOrCourse(String.join(", ", result.recommendedCourses()));
            lp.setRecommendedActivity("Hoàn thành các môn học và mục tiêu ôn tập được đề xuất");
            lp.setRecommendationReason(result.explanation());
            lp.setPriority(defaultPriority);
            lp.setStartDate(LocalDate.now());
            lp.setEndDate(LocalDate.now().plusWeeks(8));
            lp.setStatus(PathStatus.ACTIVE);

            for (String course : result.recommendedCourses()) {
                LearningGoal g = new LearningGoal();
                g.setTitle("Cải thiện / Hoàn thành: " + course);
                g.setTargetSubject(course);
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
        g.setTitle(req.title().trim());
        g.setDescription(req.description());
        g.setTargetSubject(req.targetSubject());
        g.setRecommendedActivity(req.recommendedActivity());
        g.setReason(req.reason());
        g.setPriority(req.priority() != null ? req.priority() : PriorityLevel.MEDIUM);
        g.setDueDate(req.dueDate());
        g.setStatus(GoalStatus.PENDING);
        return g;
    }

    private LearningPath findPathById(Long pathId) {
        return learningPathRepository.findById(pathId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lộ trình học tập với ID: " + pathId));
    }
}

