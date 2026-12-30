package com.alps.learningpath.dto;

import com.alps.learningpath.LearningPath;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record LearningPathResponse(
        Long id,
        Long studentId,
        Long predictionId,
        String title,
        String description,
        String targetSkillOrCourse,
        String recommendedActivity,
        String recommendationReason,
        String priority,
        LocalDate startDate,
        LocalDate endDate,
        String status,
        double progressPercent,
        List<LearningGoalResponse> goals,
        Instant createdAt,
        Instant updatedAt
) {
    public static LearningPathResponse from(LearningPath lp) {
        return new LearningPathResponse(
                lp.getId(),
                lp.getStudent().getId(),
                lp.getPrediction() != null ? lp.getPrediction().getId() : null,
                lp.getTitle(),
                lp.getDescription(),
                lp.getTargetSkillOrCourse(),
                lp.getRecommendedActivity(),
                lp.getRecommendationReason(),
                lp.getPriority().name(),
                lp.getStartDate(),
                lp.getEndDate(),
                lp.getStatus().name(),
                lp.calculateProgressPercent(),
                lp.getGoals().stream().map(LearningGoalResponse::from).toList(),
                lp.getCreatedAt(),
                lp.getUpdatedAt()
        );
    }
}

