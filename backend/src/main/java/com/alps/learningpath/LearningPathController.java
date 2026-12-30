package com.alps.learningpath;

import com.alps.learningpath.dto.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Learning Paths", description = "Adaptive learning paths, AI recommendations, and goal progress tracking")
public class LearningPathController {

    private final LearningPathService learningPathService;

    public LearningPathController(LearningPathService learningPathService) {
        this.learningPathService = learningPathService;
    }

    @GetMapping("/students/{studentId}/learning-paths")
    public StudentLearningPathsResponse getByStudent(@PathVariable Long studentId) {
        return learningPathService.getStudentLearningPaths(studentId);
    }

    @PostMapping("/students/{studentId}/learning-paths")
    @ResponseStatus(HttpStatus.CREATED)
    public LearningPathResponse createManual(
            @PathVariable Long studentId,
            @Valid @RequestBody CreateLearningPathRequest request
    ) {
        return learningPathService.createManual(studentId, request);
    }

    @PostMapping("/students/{studentId}/learning-paths/recommend")
    @ResponseStatus(HttpStatus.CREATED)
    public StudentLearningPathsResponse recommend(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "5") int nRecommendations
    ) {
        return learningPathService.recommendForStudent(studentId, nRecommendations);
    }

    @PutMapping("/learning-paths/{pathId}")
    public LearningPathResponse updatePath(
            @PathVariable Long pathId,
            @Valid @RequestBody UpdateLearningPathRequest request
    ) {
        return learningPathService.updatePath(pathId, request);
    }

    @PatchMapping("/learning-paths/{pathId}/status")
    public LearningPathResponse updatePathStatus(
            @PathVariable Long pathId,
            @Valid @RequestBody UpdatePathStatusRequest request
    ) {
        return learningPathService.updatePathStatus(pathId, request);
    }

    @PostMapping("/learning-paths/{pathId}/goals")
    @ResponseStatus(HttpStatus.CREATED)
    public LearningGoalResponse addGoal(
            @PathVariable Long pathId,
            @Valid @RequestBody CreateLearningGoalRequest request
    ) {
        return learningPathService.addGoal(pathId, request);
    }

    @PatchMapping("/learning-goals/{goalId}/status")
    public GoalStatusUpdateResponse updateGoalStatus(
            @PathVariable Long goalId,
            @Valid @RequestBody UpdateGoalStatusRequest request
    ) {
        return learningPathService.updateGoalStatus(goalId, request);
    }
}

