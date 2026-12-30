package com.alps.ai;

import com.alps.ai.dto.*;
import com.alps.common.exception.AiServiceUnavailableException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
public class AiServiceClient {

    private static final Logger log = LoggerFactory.getLogger(AiServiceClient.class);

    private final RestClient aiRestClient;
    private final ObjectMapper objectMapper;

    public AiServiceClient(@Qualifier("aiRestClient") RestClient aiRestClient, ObjectMapper objectMapper) {
        this.aiRestClient = aiRestClient;
        this.objectMapper = objectMapper;
    }

    public AiHealthResponse checkHealth() {
        try {
            String body = aiRestClient.get()
                    .uri("/health")
                    .retrieve()
                    .body(String.class);
            Map<String, Object> map = body != null && !body.isBlank()
                    ? objectMapper.readValue(body, new TypeReference<>() {})
                    : Map.of();
            String status = String.valueOf(map.getOrDefault("status", "UP"));
            String service = String.valueOf(map.getOrDefault("service", "alps-ai-service"));
            return new AiHealthResponse(status, service, null, map);
        } catch (Exception ex) {
            log.warn("AI Service health probe failed: {}", ex.getMessage());
            return new AiHealthResponse("DOWN", "alps-ai-service", "AI Service không phản hồi", Map.of());
        }
    }

    public Map<String, Object> getModelInfo() {
        String body = executeGet("/model/info", "Không thể lấy thông tin mô hình từ AI Service");
        try {
            return objectMapper.readValue(body, new TypeReference<>() {});
        } catch (Exception e) {
            throw new AiServiceUnavailableException("Phản hồi /model/info từ AI Service không hợp lệ", e);
        }
    }

    public AiPredictResult predict(Long studentId, AiFeaturesDto features) {
        Map<String, Object> payload = Map.of(
                "student_id", studentId,
                "features", features.toSnakeCaseMap()
        );
        JsonNode root = executePostJson("/predict", payload, "AI Service hiện chưa khả dụng hoặc chưa triển khai mô hình dự đoán");
        String predictedClass = firstText(root, "predictedClass", "predicted_class", "prediction", "class_label");
        String riskLevel = firstText(root, "riskLevel", "risk_level");
        BigDecimal confidence = firstDecimal(root, "confidenceScore", "confidence_score", "confidence", "probability");
        String modelVersion = firstText(root, "modelVersion", "model_version");
        List<String> explanations = extractExplanations(root);
        return new AiPredictResult(predictedClass, riskLevel, confidence, modelVersion, explanations);
    }

    public AiClassifyResult classify(Long studentId, AiFeaturesDto features) {
        Map<String, Object> payload = Map.of(
                "student_id", studentId,
                "features", features.toSnakeCaseMap()
        );
        JsonNode root = executePostJson("/classify", payload, "AI Service hiện chưa khả dụng hoặc chưa triển khai mô hình phân loại");
        String predictedClass = firstText(root, "predictedClass", "predicted_class", "class_label", "classLabel");
        BigDecimal confidence = firstDecimal(root, "confidenceScore", "confidence_score", "probability", "confidence");
        String modelVersion = firstText(root, "modelVersion", "model_version");
        List<String> explanations = extractExplanations(root);
        return new AiClassifyResult(predictedClass, confidence, modelVersion, explanations);
    }

    public AiClusterResult cluster(Long studentId, AiFeaturesDto features) {
        Map<String, Object> payload = Map.of(
                "student_id", studentId,
                "features", features.toSnakeCaseMap()
        );
        JsonNode root = executePostJson("/cluster", payload, "AI Service hiện chưa khả dụng hoặc chưa triển khai mô hình phân cụm");
        Integer clusterId = firstInt(root, "clusterId", "cluster_id");
        String clusterLabel = firstText(root, "clusterLabel", "cluster_label");
        String modelVersion = firstText(root, "modelVersion", "model_version");
        List<String> explanations = extractExplanations(root);
        return new AiClusterResult(clusterId, clusterLabel, modelVersion, explanations);
    }

    public AiRecommendResult recommend(AiRecommendRequest request) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("student_id", request.studentId());
        payload.put("n_recommendations", request.nRecommendations());
        if (request.features() != null) {
            payload.put("features", request.features().toSnakeCaseMap());
        }
        if (request.predictedClass() != null) {
            payload.put("predicted_class", request.predictedClass());
        }
        if (request.riskLevel() != null) {
            payload.put("risk_level", request.riskLevel());
        }
        if (request.weakCourses() != null && !request.weakCourses().isEmpty()) {
            payload.put("weak_courses", request.weakCourses());
        }

        JsonNode root = executePostJson("/recommend", payload, "AI Service hiện chưa khả dụng hoặc chưa triển khai gợi ý lộ trình");

        List<AiRecommendResult.RecommendedPathDto> structuredPaths = new ArrayList<>();
        JsonNode pathsNode = root.has("learningPaths") ? root.get("learningPaths") : root.get("learning_paths");
        if (pathsNode != null && pathsNode.isArray()) {
            for (JsonNode p : pathsNode) {
                List<AiRecommendResult.RecommendedGoalDto> goals = new ArrayList<>();
                JsonNode goalsNode = p.get("goals");
                if (goalsNode != null && goalsNode.isArray()) {
                    for (JsonNode g : goalsNode) {
                        goals.add(new AiRecommendResult.RecommendedGoalDto(
                                firstText(g, "title"),
                                firstText(g, "description"),
                                firstText(g, "targetSubject", "target_subject"),
                                firstText(g, "recommendedActivity", "recommended_activity"),
                                firstText(g, "reason"),
                                firstText(g, "priority"),
                                parseDate(firstText(g, "dueDate", "due_date"))
                        ));
                    }
                }
                structuredPaths.add(new AiRecommendResult.RecommendedPathDto(
                        firstText(p, "title"),
                        firstText(p, "description"),
                        firstText(p, "targetSkillOrCourse", "target_skill_or_course"),
                        firstText(p, "recommendedActivity", "recommended_activity"),
                        firstText(p, "recommendationReason", "recommendation_reason", "reason"),
                        firstText(p, "priority"),
                        parseDate(firstText(p, "startDate", "start_date")),
                        parseDate(firstText(p, "endDate", "end_date")),
                        goals
                ));
            }
        }

        List<String> courses = new ArrayList<>();
        JsonNode coursesNode = root.has("recommended_courses") ? root.get("recommended_courses") : root.get("recommendedCourses");
        if (coursesNode != null && coursesNode.isArray()) {
            for (JsonNode c : coursesNode) {
                if (c.isTextual() && !c.asText().isBlank()) {
                    courses.add(c.asText().trim());
                }
            }
        }
        String explanation = firstText(root, "explanation", "recommendationReason", "recommendation_reason");
        return new AiRecommendResult(structuredPaths, courses, explanation);
    }

    private String executeGet(String uri, String errorMessage) {
        try {
            String body = aiRestClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(String.class);
            if (body == null || body.isBlank()) {
                throw new AiServiceUnavailableException(errorMessage);
            }
            return body;
        } catch (RestClientResponseException | ResourceAccessException ex) {
            log.warn("AI Service GET {} failed: {}", uri, ex.getMessage());
            throw new AiServiceUnavailableException(errorMessage, ex);
        }
    }

    private JsonNode executePostJson(String uri, Object payload, String errorMessage) {
        try {
            String body = aiRestClient.post()
                    .uri(uri)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(String.class);
            if (body == null || body.isBlank()) {
                throw new AiServiceUnavailableException(errorMessage);
            }
            return objectMapper.readTree(body);
        } catch (AiServiceUnavailableException ex) {
            throw ex;
        } catch (RestClientResponseException | ResourceAccessException ex) {
            throw new AiServiceUnavailableException(errorMessage, ex);
        } catch (Exception ex) {
            throw new AiServiceUnavailableException("Phản hồi từ AI Service không đúng định dạng JSON", ex);
        }
    }

    private String firstText(JsonNode node, String... keys) {
        for (String key : keys) {
            if (node != null && node.hasNonNull(key)) {
                String text = node.get(key).asText();
                if (!text.isBlank()) {
                    return text.trim();
                }
            }
        }
        return null;
    }

    private Integer firstInt(JsonNode node, String... keys) {
        for (String key : keys) {
            if (node != null && node.hasNonNull(key) && node.get(key).isNumber()) {
                return node.get(key).asInt();
            }
        }
        return null;
    }

    private BigDecimal firstDecimal(JsonNode node, String... keys) {
        for (String key : keys) {
            if (node != null && node.hasNonNull(key) && node.get(key).isNumber()) {
                BigDecimal val = node.get(key).decimalValue().setScale(4, RoundingMode.HALF_UP);
                if (val.compareTo(BigDecimal.ZERO) >= 0 && val.compareTo(BigDecimal.ONE) <= 0) {
                    return val;
                }
            }
        }
        return null;
    }

    private List<String> extractExplanations(JsonNode root) {
        List<String> list = new ArrayList<>();
        if (root == null) return list;
        JsonNode arr = root.has("explanations") ? root.get("explanations") : null;
        if (arr != null && arr.isArray()) {
            for (JsonNode item : arr) {
                if (item.isTextual() && !item.asText().isBlank()) {
                    list.add(item.asText().trim());
                }
            }
        } else if (root.hasNonNull("explanation") && root.get("explanation").isTextual()) {
            String single = root.get("explanation").asText().trim();
            if (!single.isBlank()) {
                list.add(single);
            }
        }
        return list;
    }

    private LocalDate parseDate(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return LocalDate.parse(raw);
        } catch (Exception e) {
            return null;
        }
    }
}

