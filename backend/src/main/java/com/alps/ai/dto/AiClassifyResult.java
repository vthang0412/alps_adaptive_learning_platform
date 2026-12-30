package com.alps.ai.dto;

import java.math.BigDecimal;
import java.util.List;

public record AiClassifyResult(
        String predictedClass,
        BigDecimal confidenceScore,
        String modelVersion,
        List<String> explanations
) {
}

