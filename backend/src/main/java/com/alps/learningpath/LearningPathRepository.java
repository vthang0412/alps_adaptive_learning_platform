package com.alps.learningpath;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LearningPathRepository extends JpaRepository<LearningPath, Long> {

    @Query("""
            SELECT DISTINCT lp FROM LearningPath lp
            LEFT JOIN FETCH lp.goals
            WHERE lp.student.id = :studentId
            ORDER BY lp.createdAt DESC
            """)
    List<LearningPath> findByStudentIdWithGoals(@Param("studentId") Long studentId);

    @Query("""
            SELECT DISTINCT lp FROM LearningPath lp
            LEFT JOIN FETCH lp.goals
            WHERE lp.student.id = :studentId AND lp.status = :status
            ORDER BY lp.createdAt DESC
            """)
    List<LearningPath> findByStudentIdAndStatusWithGoals(@Param("studentId") Long studentId, @Param("status") PathStatus status);

    List<LearningPath> findByStudentIdAndStatusAndSource(Long studentId, PathStatus status, LearningPathSource source);
}

