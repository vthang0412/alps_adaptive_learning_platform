package com.alps.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ModelVersionRequest(
        @NotBlank(message = "Tên mô hình không được để trống")
        @Size(max = 100)
        String modelName,
        @NotBlank(message = "Thuật toán không được để trống")
        @Size(max = 100)
        String algorithm,
        @NotBlank(message = "Phiên bản không được để trống")
        @Size(max = 50)
        String version,
        ModelStage stage,
        String metricsJson,
        boolean isActive
) {
}

