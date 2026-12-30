package com.alps.ai.dto;

import java.util.Map;

public record AiHealthResponse(
        String status,
        String service,
        String detail,
        Map<String, Object> raw
) {
}

