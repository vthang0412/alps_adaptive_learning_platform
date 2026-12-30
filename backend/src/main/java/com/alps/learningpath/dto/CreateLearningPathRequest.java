package com.alps.learningpath.dto;

import com.alps.learningpath.PriorityLevel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

public record CreateLearningPathRequest(
        @NotBlank(message = "Tên lộ trình không được để trống")
        @Size(max = 255)
        String title,
        String description,
        @Size(max = 200)
        String targetSkillOrCourse,
        String recommendedActivity,
        String recommendationReason,
        PriorityLevel priority,
        LocalDate startDate,
        LocalDate endDate,
        @Valid
        List<CreateLearningGoalRequest> goals
) {
}

