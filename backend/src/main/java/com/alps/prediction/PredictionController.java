package com.alps.prediction;

import com.alps.prediction.dto.PredictionRequest;
import com.alps.prediction.dto.PredictionResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Predictions", description = "Student performance prediction, classification, and clustering via AI Service")
public class PredictionController {

    private final PredictionService predictionService;

    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @PostMapping("/predict")
    public PredictionResponse predict(@Valid @RequestBody PredictionRequest request) {
        return predictionService.predict(request);
    }

    @PostMapping("/classify")
    public PredictionResponse classify(@Valid @RequestBody PredictionRequest request) {
        return predictionService.classify(request);
    }

    @PostMapping("/cluster")
    public PredictionResponse cluster(@Valid @RequestBody PredictionRequest request) {
        return predictionService.cluster(request);
    }
}

