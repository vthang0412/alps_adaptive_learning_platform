package com.alps.ai;

import com.alps.ai.dto.AiHealthResponse;
import com.alps.ai.dto.AiModelInfoResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai")
@Tag(name = "AI Service Proxy", description = "AI Service health and active model information")
public class AiProxyController {

    private final AiServiceClient aiServiceClient;
    private final ModelVersionService modelVersionService;

    public AiProxyController(AiServiceClient aiServiceClient, ModelVersionService modelVersionService) {
        this.aiServiceClient = aiServiceClient;
        this.modelVersionService = modelVersionService;
    }

    @GetMapping("/health")
    public AiHealthResponse health() {
        return aiServiceClient.checkHealth();
    }

    @GetMapping("/model-info")
    public AiModelInfoResponse modelInfo() {
        return new AiModelInfoResponse(
                aiServiceClient.getModelInfo(),
                modelVersionService.getActiveModels()
        );
    }
}

