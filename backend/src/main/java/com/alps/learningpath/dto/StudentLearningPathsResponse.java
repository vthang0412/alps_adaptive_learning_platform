package com.alps.learningpath.dto;

import java.util.List;

public record StudentLearningPathsResponse(
        Long studentId,
        List<LearningPathResponse> learningPaths
) {
}

