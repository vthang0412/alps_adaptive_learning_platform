package com.alps.ai;

import java.time.Instant;

public record ModelVersionResponse(
        Long id,
        String modelName,
        String algorithm,
        String version,
        String stage,
        String metricsJson,
        boolean isActive,
        Instant registeredAt
) {
    public static ModelVersionResponse from(ModelVersion mv) {
        return new ModelVersionResponse(
                mv.getId(),
                mv.getModelName(),
                mv.getAlgorithm(),
                mv.getVersion(),
                mv.getStage().name(),
                mv.getMetricsJson(),
                mv.isActive(),
                mv.getRegisteredAt()
        );
    }
}

