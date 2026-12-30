package com.alps.prediction;

import com.alps.ai.AiServiceClient;
import com.alps.ai.ModelVersion;
import com.alps.ai.ModelVersionRepository;
import com.alps.ai.dto.AiClassifyResult;
import com.alps.ai.dto.AiClusterResult;
import com.alps.ai.dto.AiFeaturesDto;
import com.alps.ai.dto.AiPredictResult;
import com.alps.common.exception.ForbiddenAccessException;
import com.alps.common.exception.ResourceNotFoundException;
import com.alps.prediction.dto.PredictionRequest;
import com.alps.prediction.dto.PredictionResponse;
import com.alps.security.AccessControlService;
import com.alps.student.Student;
import com.alps.student.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PredictionService {

    private final PredictionRepository predictionRepository;
    private final StudentRepository studentRepository;
    private final ModelVersionRepository modelVersionRepository;
    private final StudentFeatureAggregator featureAggregator;
    private final AiServiceClient aiServiceClient;
    private final AccessControlService accessControlService;
    private final ObjectMapper objectMapper;

    public PredictionService(
            PredictionRepository predictionRepository,
            StudentRepository studentRepository,
            ModelVersionRepository modelVersionRepository,
            StudentFeatureAggregator featureAggregator,
            AiServiceClient aiServiceClient,
            AccessControlService accessControlService,
            ObjectMapper objectMapper
    ) {
        this.predictionRepository = predictionRepository;
        this.studentRepository = studentRepository;
        this.modelVersionRepository = modelVersionRepository;
        this.featureAggregator = featureAggregator;
        this.aiServiceClient = aiServiceClient;
        this.accessControlService = accessControlService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public PredictionResponse predict(PredictionRequest req) {
        Student student = authorizeAndLoadStudent(req);
        AiFeaturesDto features = resolveFeatures(req);

        AiPredictResult result = aiServiceClient.predict(student.getId(), features);
        Prediction saved = persistPrediction(
                student,
                PredictionType.PREDICTION,
                result.predictedClass(),
                RiskLevel.parseNullable(result.riskLevel()),
                null,
                null,
                result.confidenceScore(),
                result.modelVersion(),
                features,
                result.explanations()
        );
        return PredictionResponse.from(saved, objectMapper);
    }

    @Transactional
    public PredictionResponse classify(PredictionRequest req) {
        Student student = authorizeAndLoadStudent(req);
        AiFeaturesDto features = resolveFeatures(req);

        AiClassifyResult result = aiServiceClient.classify(student.getId(), features);
        Prediction saved = persistPrediction(
                student,
                PredictionType.CLASSIFICATION,
                result.predictedClass(),
                null,
                null,
                null,
                result.confidenceScore(),
                result.modelVersion(),
                features,
                result.explanations()
        );
        return PredictionResponse.from(saved, objectMapper);
    }

    @Transactional
    public PredictionResponse cluster(PredictionRequest req) {
        Student student = authorizeAndLoadStudent(req);
        AiFeaturesDto features = resolveFeatures(req);

        AiClusterResult result = aiServiceClient.cluster(student.getId(), features);
        Prediction saved = persistPrediction(
                student,
                PredictionType.CLUSTERING,
                null,
                null,
                result.clusterId(),
                result.clusterLabel(),
                null,
                result.modelVersion(),
                features,
                result.explanations()
        );
        return PredictionResponse.from(saved, objectMapper);
    }

    @Transactional(readOnly = true)
    public Page<PredictionResponse> getStudentPredictions(Long studentId, Pageable pageable) {
        accessControlService.assertCanReadStudent(studentId);
        return predictionRepository.findByStudentIdOrderByPredictedAtDesc(studentId, pageable)
                .map(p -> PredictionResponse.from(p, objectMapper));
    }

    private Student authorizeAndLoadStudent(PredictionRequest req) {
        accessControlService.assertCanReadStudent(req.studentId());
        if (accessControlService.isStudent() && req.features() != null) {
            throw new ForbiddenAccessException("Sinh viên chỉ có thể chạy dự đoán từ dữ liệu học tập thực tế trên hệ thống");
        }
        return studentRepository.findById(req.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + req.studentId()));
    }

    private AiFeaturesDto resolveFeatures(PredictionRequest req) {
        if (req.features() != null) {
            return req.features();
        }
        return featureAggregator.aggregate(req.studentId());
    }

    private Prediction persistPrediction(
            Student student,
            PredictionType type,
            String predictedClass,
            RiskLevel riskLevel,
            Integer clusterId,
            String clusterLabel,
            java.math.BigDecimal confidenceScore,
            String reportedModelVersion,
            AiFeaturesDto features,
            List<String> explanations
    ) {
        ModelVersion matchedModel = null;
        String versionLabel = reportedModelVersion;
        if (versionLabel != null && !versionLabel.isBlank()) {
            matchedModel = modelVersionRepository.findFirstByVersionOrderByRegisteredAtDesc(versionLabel).orElse(null);
        } else {
            matchedModel = modelVersionRepository.findFirstByActiveTrueOrderByRegisteredAtDesc().orElse(null);
            versionLabel = matchedModel != null ? matchedModel.getVersion() : "unreported";
        }

        Prediction prediction = new Prediction();
        prediction.setStudent(student);
        prediction.setModelVersion(matchedModel);
        prediction.setModelVersionLabel(versionLabel);
        prediction.setPredictionType(type);
        prediction.setPredictedClass(predictedClass);
        prediction.setRiskLevel(riskLevel);
        prediction.setClusterId(clusterId);
        prediction.setClusterLabel(clusterLabel);
        prediction.setConfidenceScore(confidenceScore);
        prediction.setInputFeaturesJson(toJson(features.toSnakeCaseMap()));
        prediction.setExplanationsJson(toJson(explanations != null ? explanations : List.of()));
        prediction.setPredictedAt(Instant.now());
        return predictionRepository.save(prediction);
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return null;
        }
    }
}

