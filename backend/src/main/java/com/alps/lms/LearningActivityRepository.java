package com.alps.lms;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LearningActivityRepository extends JpaRepository<LearningActivity, Long> {
    boolean existsByStudentIdAndActivityDate(Long studentId, LocalDate activityDate);

    List<LearningActivity> findByStudentIdAndActivityDateGreaterThanEqual(Long studentId, LocalDate fromDate);

    List<LearningActivity> findTop10ByStudentIdOrderByActivityDateDesc(Long studentId);

    @Query("""
            SELECT la FROM LearningActivity la
            WHERE (:studentId IS NULL OR la.student.id = :studentId)
              AND (:fromDate IS NULL OR la.activityDate >= :fromDate)
              AND (:toDate IS NULL OR la.activityDate <= :toDate)
            """)
    Page<LearningActivity> search(
            @Param("studentId") Long studentId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            Pageable pageable
    );
}

