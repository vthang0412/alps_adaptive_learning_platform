package com.alps.prediction.dto;

import com.alps.ai.dto.AiFeaturesDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record PredictionRequest(
        @NotNull(message = "studentId không được để trống")
        Long studentId,
        @Valid
        AiFeaturesDto features
) {
}

