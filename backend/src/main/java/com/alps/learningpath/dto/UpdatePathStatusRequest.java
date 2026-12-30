package com.alps.learningpath.dto;

import com.alps.learningpath.PathStatus;
import jakarta.validation.constraints.NotNull;

public record UpdatePathStatusRequest(
        @NotNull(message = "Trạng thái lộ trình không được để trống")
        PathStatus status
) {
}

