package com.alps.academic.dto;

import java.math.BigDecimal;

public record SemesterPerformanceDto(
        Long semesterId,
        String semesterCode,
        String semesterName,
        BigDecimal semesterGpa,
        BigDecimal averageScore,
        BigDecimal averageAttendanceRate,
        BigDecimal averageStudyHours,
        BigDecimal averageAssignmentCompletion,
        int courseCount,
        int totalCredits
) {
}

