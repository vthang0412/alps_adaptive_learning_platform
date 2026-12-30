package com.alps.academic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record SemesterRequest(
        @NotBlank(message = "Mã học kỳ không được để trống")
        @Size(max = 50)
        String code,
        @NotBlank(message = "Tên học kỳ không được để trống")
        @Size(max = 100)
        String name,
        @NotNull(message = "Ngày bắt đầu không được để trống")
        LocalDate startDate,
        @NotNull(message = "Ngày kết thúc không được để trống")
        LocalDate endDate,
        boolean isCurrent
) {
}

