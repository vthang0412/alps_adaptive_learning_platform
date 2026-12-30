package com.alps.ai.dto;

import java.math.BigDecimal;
import java.util.List;

public record AiPredictResult(
        String predictedClass,
        String riskLevel,
        BigDecimal confidenceScore,
        String modelVersion,
        List<String> explanations
) {
}

