package com.alps.lms.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record LearningActivityRequest(
        @NotNull(message = "studentId không được để trống")
        Long studentId,
        @NotNull @Min(value = 0, message = "loginCount không được âm")
        Integer loginCount,
        @NotNull @Min(value = 0, message = "resourceViews không được âm")
        Integer resourceViews,
        @NotNull @Min(value = 0, message = "quizAttempts không được âm")
        Integer quizAttempts,
        @NotNull @Min(value = 0, message = "activeMinutes không được âm")
        Integer activeMinutes,
        @NotNull(message = "activityDate không được để trống")
        LocalDate activityDate
) {
}

