package com.alps.academic.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record AcademicRecordRequest(
        @NotNull(message = "studentId không được để trống")
        Long studentId,
        @NotNull(message = "courseId không được để trống")
        Long courseId,
        @NotNull(message = "semesterId không được để trống")
        Long semesterId,
        @NotNull(message = "Điểm số không được để trống")
        @DecimalMin(value = "0.00", message = "Điểm số phải từ 0 đến 10")
        @DecimalMax(value = "10.00", message = "Điểm số phải từ 0 đến 10")
        BigDecimal score,
        @DecimalMin(value = "0.00", message = "GPA phải từ 0 đến 4")
        @DecimalMax(value = "4.00", message = "GPA phải từ 0 đến 4")
        BigDecimal gpa,
        @NotNull(message = "Tỷ lệ chuyên cần không được để trống")
        @DecimalMin(value = "0.00", message = "Tỷ lệ chuyên cần phải từ 0 đến 100")
        @DecimalMax(value = "100.00", message = "Tỷ lệ chuyên cần phải từ 0 đến 100")
        BigDecimal attendanceRate,
        @NotNull(message = "Thời gian học không được để trống")
        @DecimalMin(value = "0.00", message = "Thời gian học không được âm")
        BigDecimal studyHours,
        @NotNull(message = "Tỷ lệ hoàn thành bài tập không được để trống")
        @DecimalMin(value = "0.00", message = "Tỷ lệ hoàn thành bài tập phải từ 0 đến 100")
        @DecimalMax(value = "100.00", message = "Tỷ lệ hoàn thành bài tập phải từ 0 đến 100")
        BigDecimal assignmentCompletion
) {
}

