package com.alps.ai.dto;

import com.alps.ai.ModelVersionResponse;
import java.util.List;
import java.util.Map;

public record AiModelInfoResponse(
        Map<String, Object> aiServiceModelInfo,
        List<ModelVersionResponse> registeredActiveModels
) {
}

