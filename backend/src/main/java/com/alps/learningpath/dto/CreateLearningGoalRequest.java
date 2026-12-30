package com.alps.learningpath.dto;

import com.alps.learningpath.PriorityLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateLearningGoalRequest(
        @NotBlank(message = "Tên mục tiêu không được để trống")
        @Size(max = 255)
        String title,
        String description,
        @Size(max = 200)
        String targetSubject,
        String recommendedActivity,
        String reason,
        PriorityLevel priority,
        LocalDate dueDate
) {
}

