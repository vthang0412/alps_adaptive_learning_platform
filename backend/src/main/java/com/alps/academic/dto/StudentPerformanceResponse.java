package com.alps.academic.dto;

import java.math.BigDecimal;
import java.util.List;

public record StudentPerformanceResponse(
        Long studentId,
        String studentCode,
        String fullName,
        BigDecimal cumulativeGpa,
        BigDecimal averageScore,
        BigDecimal averageAttendanceRate,
        BigDecimal averageStudyHours,
        BigDecimal averageAssignmentCompletion,
        int totalCredits,
        List<SemesterPerformanceDto> semesterTrends,
        List<WeakCourseDto> weakCourses,
        List<AcademicRecordResponse> records
) {
}

