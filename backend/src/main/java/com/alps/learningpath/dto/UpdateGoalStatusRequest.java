package com.alps.learningpath.dto;

import com.alps.learningpath.GoalStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateGoalStatusRequest(
        @NotNull(message = "Trạng thái mục tiêu không được để trống")
        GoalStatus status
) {
}

