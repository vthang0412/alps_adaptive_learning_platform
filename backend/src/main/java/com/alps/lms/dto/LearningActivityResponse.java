package com.alps.lms.dto;

import com.alps.lms.LearningActivity;
import java.time.Instant;
import java.time.LocalDate;

public record LearningActivityResponse(
        Long id,
        Long studentId,
        String studentCode,
        Integer loginCount,
        Integer resourceViews,
        Integer quizAttempts,
        Integer activeMinutes,
        LocalDate activityDate,
        Instant createdAt,
        Instant updatedAt
) {
    public static LearningActivityResponse from(LearningActivity la) {
        return new LearningActivityResponse(
                la.getId(),
                la.getStudent().getId(),
                la.getStudent().getStudentCode(),
                la.getLoginCount(),
                la.getResourceViews(),
                la.getQuizAttempts(),
                la.getActiveMinutes(),
                la.getActivityDate(),
                la.getCreatedAt(),
                la.getUpdatedAt()
        );
    }
}

