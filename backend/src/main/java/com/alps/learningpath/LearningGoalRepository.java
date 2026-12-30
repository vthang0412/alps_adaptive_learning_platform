package com.alps.learningpath;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LearningGoalRepository extends JpaRepository<LearningGoal, Long> {

    @Query("""
            SELECT g FROM LearningGoal g
            JOIN FETCH g.learningPath lp
            JOIN FETCH lp.student s
            WHERE g.id = :goalId
            """)
    Optional<LearningGoal> findByIdWithPathAndStudent(@Param("goalId") Long goalId);
}

