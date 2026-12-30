package com.alps.student;

import com.alps.prediction.RiskLevel;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserId(Long userId);
    boolean existsByStudentCodeIgnoreCase(String studentCode);
    boolean existsByUserId(Long userId);
    List<Student> findByCurrentAdvisorId(Long advisorId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Student s WHERE s.id = :id")
    Optional<Student> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            SELECT s FROM Student s JOIN s.user u
            WHERE (:q IS NULL OR :q = '' OR LOWER(s.fullName) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%')))
              AND (:major IS NULL OR :major = '' OR LOWER(s.major) = LOWER(:major))
              AND (:enrollmentYear IS NULL OR s.enrollmentYear = :enrollmentYear)
              AND (:advisorId IS NULL OR s.currentAdvisor.id = :advisorId)
              AND (:riskLevel IS NULL OR EXISTS (
                   SELECT p FROM Prediction p
                   WHERE p.student.id = s.id
                     AND p.predictionType = com.alps.prediction.PredictionType.PREDICTION
                     AND p.riskLevel = :riskLevel
                     AND p.id = (
                         SELECT MAX(p2.id) FROM Prediction p2
                         WHERE p2.student.id = s.id
                           AND p2.predictionType = com.alps.prediction.PredictionType.PREDICTION
                           AND p2.predictedAt = (
                               SELECT MAX(p3.predictedAt) FROM Prediction p3
                               WHERE p3.student.id = s.id
                                 AND p3.predictionType = com.alps.prediction.PredictionType.PREDICTION
                           )
                     )
              ))
              AND (:predictedClass IS NULL OR :predictedClass = '' OR EXISTS (
                   SELECT pc FROM Prediction pc
                   WHERE pc.student.id = s.id
                     AND pc.predictedClass IS NOT NULL
                     AND LOWER(pc.predictedClass) = LOWER(:predictedClass)
                     AND pc.id = (
                         SELECT MAX(pc2.id) FROM Prediction pc2
                         WHERE pc2.student.id = s.id
                           AND pc2.predictedClass IS NOT NULL
                           AND pc2.predictedAt = (
                               SELECT MAX(pc3.predictedAt) FROM Prediction pc3
                               WHERE pc3.student.id = s.id
                                 AND pc3.predictedClass IS NOT NULL
                           )
                     )
              ))
            """)
    Page<Student> search(
            @Param("q") String q,
            @Param("major") String major,
            @Param("enrollmentYear") Integer enrollmentYear,
            @Param("advisorId") Long advisorId,
            @Param("riskLevel") RiskLevel riskLevel,
            @Param("predictedClass") String predictedClass,
            Pageable pageable
    );
}
