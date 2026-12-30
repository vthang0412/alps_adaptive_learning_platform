package com.alps.prediction;

import com.alps.ai.ModelVersion;
import com.alps.student.Student;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "predictions")
@Getter
@Setter
@NoArgsConstructor
public class Prediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_version_id")
    private ModelVersion modelVersion;

    @Column(name = "model_version_label", nullable = false, length = 50)
    private String modelVersionLabel;

    @Enumerated(EnumType.STRING)
    @Column(name = "prediction_type", nullable = false, length = 30)
    private PredictionType predictionType;

    @Column(name = "predicted_class", length = 50)
    private String predictedClass;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", length = 20)
    private RiskLevel riskLevel;

    @Column(name = "cluster_id")
    private Integer clusterId;

    @Column(name = "cluster_label", length = 100)
    private String clusterLabel;

    @Column(name = "confidence_score", precision = 5, scale = 4)
    private BigDecimal confidenceScore;

    @Column(name = "input_features_json", columnDefinition = "TEXT")
    private String inputFeaturesJson;

    @Column(name = "explanations_json", columnDefinition = "TEXT")
    private String explanationsJson;

    @Column(name = "predicted_at", nullable = false)
    private Instant predictedAt;

    @PrePersist
    void prePersist() {
        if (predictedAt == null) {
            predictedAt = Instant.now();
        }
    }
}

