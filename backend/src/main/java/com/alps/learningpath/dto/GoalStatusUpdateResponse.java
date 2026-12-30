package com.alps.learningpath.dto;

public record GoalStatusUpdateResponse(
        LearningGoalResponse goal,
        double pathProgressPercent,
        String pathStatus
) {
}

