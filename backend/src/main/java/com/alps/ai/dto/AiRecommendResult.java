package com.alps.ai.dto;

import java.time.LocalDate;
import java.util.List;

public record AiRecommendResult(
        List<RecommendedPathDto> learningPaths,
        List<String> recommendedCourses,
        String explanation
) {
    public record RecommendedPathDto(
            String title,
            String description,
            String targetSkillOrCourse,
            String recommendedActivity,
            String recommendationReason,
            String priority,
            LocalDate startDate,
            LocalDate endDate,
            List<RecommendedGoalDto> goals
    ) {
    }

    public record RecommendedGoalDto(
            String title,
            String description,
            String targetSubject,
            String recommendedActivity,
            String reason,
            String priority,
            LocalDate dueDate
    ) {
    }
}

