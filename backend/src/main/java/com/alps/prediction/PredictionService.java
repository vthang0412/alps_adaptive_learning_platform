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
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class PredictionService {

    private final PredictionRepository predictionRepository;
    private final StudentRepository studentRepository;
    private final ModelVersionRepository modelVersionRepository;
    private final StudentFeatureAggregator featureAggregator;
    private final AiServiceClient aiServiceClient;
    private final AccessControlService accessControlService;
    private final ObjectMapper objectMapper;
    private final TransactionTemplate readTx;
    private final TransactionTemplate writeTx;

    public PredictionService(
            PredictionRepository predictionRepository,
            StudentRepository studentRepository,
            ModelVersionRepository modelVersionRepository,
            StudentFeatureAggregator featureAggregator,
            AiServiceClient aiServiceClient,
            AccessControlService accessControlService,
            ObjectMapper objectMapper,
            PlatformTransactionManager transactionManager
    ) {
        this.predictionRepository = predictionRepository;
        this.studentRepository = studentRepository;
        this.modelVersionRepository = modelVersionRepository;
        this.featureAggregator = featureAggregator;
        this.aiServiceClient = aiServiceClient;
        this.accessControlService = accessControlService;
        this.objectMapper = objectMapper;
        this.readTx = new TransactionTemplate(transactionManager);
        this.readTx.setReadOnly(true);
        this.writeTx = new TransactionTemplate(transactionManager);
    }

    public PredictionResponse predict(PredictionRequest req) {
        AiFeaturesDto features = authorizeAndResolveFeatures(req);
        AiPredictResult result = aiServiceClient.predict(req.studentId(), features);
        return persistPrediction(
                req.studentId(),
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
    }

    public PredictionResponse classify(PredictionRequest req) {
        AiFeaturesDto features = authorizeAndResolveFeatures(req);
        AiClassifyResult result = aiServiceClient.classify(req.studentId(), features);
        return persistPrediction(
                req.studentId(),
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
    }

    public PredictionResponse cluster(PredictionRequest req) {
        AiFeaturesDto features = authorizeAndResolveFeatures(req);
        AiClusterResult result = aiServiceClient.cluster(req.studentId(), features);
        return persistPrediction(
                req.studentId(),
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
    }

    @Transactional(readOnly = true)
    public Page<PredictionResponse> getStudentPredictions(Long studentId, Pageable pageable) {
        accessControlService.assertCanReadStudent(studentId);
        return predictionRepository.findByStudentIdOrderByPredictedAtDescIdDesc(studentId, pageable)
                .map(p -> PredictionResponse.from(p, objectMapper));
    }

    private AiFeaturesDto authorizeAndResolveFeatures(PredictionRequest req) {
        return readTx.execute(status -> {
            accessControlService.assertCanReadStudent(req.studentId());
            if (accessControlService.isStudent() && req.features() != null) {
                throw new ForbiddenAccessException("Sinh viên chỉ có thể chạy dự đoán từ dữ liệu học tập thực tế trên hệ thống");
            }
            if (!studentRepository.existsById(req.studentId())) {
                throw new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + req.studentId());
            }
            return req.features() != null ? req.features() : featureAggregator.aggregate(req.studentId());
        });
    }

    private PredictionResponse persistPrediction(
            Long studentId,
            PredictionType type,
            String predictedClass,
            RiskLevel riskLevel,
            Integer clusterId,
            String clusterLabel,
            BigDecimal confidenceScore,
            String reportedModelVersion,
            AiFeaturesDto features,
            List<String> explanations
    ) {
        return writeTx.execute(status -> {
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + studentId));
            ModelVersion matchedModel;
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
            Prediction saved = predictionRepository.save(prediction);
            return PredictionResponse.from(saved, objectMapper);
        });
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return null;
        }
    }
}
