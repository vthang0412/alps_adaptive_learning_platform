package com.alps.learningpath.dto;

import com.alps.learningpath.LearningGoal;
import java.time.Instant;
import java.time.LocalDate;

public record LearningGoalResponse(
        Long id,
        Long learningPathId,
        String title,
        String description,
        String targetSubject,
        String recommendedActivity,
        String reason,
        String priority,
        LocalDate dueDate,
        String status,
        Instant completedAt,
        Instant createdAt,
        Instant updatedAt
) {
    public static LearningGoalResponse from(LearningGoal g) {
        return new LearningGoalResponse(
                g.getId(),
                g.getLearningPath().getId(),
                g.getTitle(),
                g.getDescription(),
                g.getTargetSubject(),
                g.getRecommendedActivity(),
                g.getReason(),
                g.getPriority().name(),
                g.getDueDate(),
                g.getStatus().name(),
                g.getCompletedAt(),
                g.getCreatedAt(),
                g.getUpdatedAt()
        );
    }
}

