package com.alps.academic.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CourseRequest(
        @NotBlank(message = "Mã môn học không được để trống")
        @Size(max = 50)
        String courseCode,
        @NotBlank(message = "Tên môn học không được để trống")
        @Size(max = 200)
        String courseName,
        @NotNull(message = "Số tín chỉ không được để trống")
        @Min(1)
        @Max(20)
        Integer credits,
        @Size(max = 150)
        String department,
        String description
) {
}

