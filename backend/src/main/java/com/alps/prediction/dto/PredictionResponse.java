package com.alps.prediction.dto;

import com.alps.prediction.Prediction;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record PredictionResponse(
        Long predictionId,
        Long studentId,
        String predictionType,
        String predictedClass,
        String riskLevel,
        Integer clusterId,
        String clusterLabel,
        BigDecimal confidenceScore,
        String modelVersion,
        List<String> explanations,
        Instant predictedAt
) {
    public static PredictionResponse from(Prediction p, ObjectMapper objectMapper) {
        List<String> explanations = List.of();
        if (p.getExplanationsJson() != null && !p.getExplanationsJson().isBlank()) {
            try {
                explanations = objectMapper.readValue(p.getExplanationsJson(), new TypeReference<>() {});
            } catch (Exception ignored) {
                explanations = List.of(p.getExplanationsJson());
            }
        }
        return new PredictionResponse(
                p.getId(),
                p.getStudent().getId(),
                p.getPredictionType().name(),
                p.getPredictedClass(),
                p.getRiskLevel() != null ? p.getRiskLevel().name() : null,
                p.getClusterId(),
                p.getClusterLabel(),
                p.getConfidenceScore(),
                p.getModelVersionLabel(),
                explanations,
                p.getPredictedAt()
        );
    }
}

