package com.alps.student;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserId(Long userId);
    boolean existsByStudentCodeIgnoreCase(String studentCode);
    boolean existsByUserId(Long userId);
    List<Student> findByCurrentAdvisorId(Long advisorId);

    @Query("""
            SELECT s FROM Student s JOIN s.user u
            WHERE (:q IS NULL OR :q = '' OR LOWER(s.fullName) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%')))
              AND (:major IS NULL OR :major = '' OR LOWER(s.major) = LOWER(:major))
              AND (:enrollmentYear IS NULL OR s.enrollmentYear = :enrollmentYear)
              AND (:advisorId IS NULL OR s.currentAdvisor.id = :advisorId)
            """)
    Page<Student> search(
            @Param("q") String q,
            @Param("major") String major,
            @Param("enrollmentYear") Integer enrollmentYear,
            @Param("advisorId") Long advisorId,
            Pageable pageable
    );
}

