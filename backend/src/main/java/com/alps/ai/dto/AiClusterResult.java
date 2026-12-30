package com.alps.ai.dto;

import java.util.List;

public record AiClusterResult(
        Integer clusterId,
        String clusterLabel,
        String modelVersion,
        List<String> explanations
) {
}

