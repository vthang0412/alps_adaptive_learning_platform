package com.alps.dashboard.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public record AdvisorDashboardResponse(
        Long advisorId,
        String advisorCode,
        String advisorName,
        long totalAssignedStudents,
        Map<String, Long> classificationDistribution,
        Map<String, Long> riskDistribution,
        List<HighRiskStudentSummary> highRiskStudents,
        List<CohortSemesterTrend> semesterTrends
) {
    public record HighRiskStudentSummary(
            Long studentId,
            String studentCode,
            String fullName,
            String major,
            BigDecimal cumulativeGpa,
            String predictedClass,
            String riskLevel,
            Instant predictedAt
    ) {
    }

    public record CohortSemesterTrend(
            String semesterCode,
            String semesterName,
            BigDecimal averageGpa,
            long studentCount
    ) {
    }
}

