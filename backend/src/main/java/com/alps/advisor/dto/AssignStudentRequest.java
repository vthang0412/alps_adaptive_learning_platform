package com.alps.advisor.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AssignStudentRequest(
        @NotNull(message = "studentId không được để trống")
        Long studentId,
        @Size(max = 500)
        String notes
) {
}

