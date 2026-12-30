package com.alps.ai.dto;

import java.util.List;

public record AiRecommendRequest(
        Long studentId,
        int nRecommendations,
        AiFeaturesDto features,
        String predictedClass,
        String riskLevel,
        List<String> weakCourses
) {
}

