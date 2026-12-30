package com.alps.dashboard.dto;

import com.alps.ai.ModelVersionResponse;
import com.alps.ai.dto.AiHealthResponse;
import java.util.List;
import java.util.Map;

public record AdminDashboardResponse(
        long totalUsers,
        Map<String, Long> usersByRole,
        Map<String, Long> usersByStatus,
        long totalStudents,
        long totalAdvisors,
        long totalCourses,
        long totalAcademicRecords,
        long totalPredictions,
        String backendStatus,
        AiHealthResponse aiServiceHealth,
        List<ModelVersionResponse> activeModels
) {
}

