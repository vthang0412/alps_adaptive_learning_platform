package com.alps.prediction;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {
    Page<Prediction> findByStudentIdOrderByPredictedAtDesc(Long studentId, Pageable pageable);
    List<Prediction> findTop10ByStudentIdOrderByPredictedAtDesc(Long studentId);
    Optional<Prediction> findFirstByStudentIdAndPredictionTypeOrderByPredictedAtDesc(Long studentId, PredictionType predictionType);
    long countByStudentId(Long studentId);
}

