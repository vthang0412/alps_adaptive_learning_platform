package com.alps.advisor;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdvisorStudentRepository extends JpaRepository<AdvisorStudent, Long> {
    boolean existsByAdvisorUserIdAndStudentIdAndActiveTrue(Long advisorUserId, Long studentId);
    List<AdvisorStudent> findByStudentIdAndActiveTrue(Long studentId);
    Optional<AdvisorStudent> findByAdvisorIdAndStudentIdAndActiveTrue(Long advisorId, Long studentId);
    List<AdvisorStudent> findByAdvisorIdAndActiveTrue(Long advisorId);
    long countByStudentIdAndActiveTrue(Long studentId);
    long countByAdvisorIdAndActiveTrue(Long advisorId);
}

