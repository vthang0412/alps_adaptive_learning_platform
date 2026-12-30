package com.alps.academic;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AcademicRecordRepository extends JpaRepository<AcademicRecord, Long> {
    boolean existsByStudentIdAndCourseIdAndSemesterId(Long studentId, Long courseId, Long semesterId);

    @Query("""
            SELECT ar FROM AcademicRecord ar
            JOIN FETCH ar.course c
            JOIN FETCH ar.semester sem
            WHERE ar.student.id = :studentId
            ORDER BY sem.startDate ASC, c.courseCode ASC
            """)
    List<AcademicRecord> findAllByStudentIdWithDetails(@Param("studentId") Long studentId);

    @Query("""
            SELECT ar FROM AcademicRecord ar
            JOIN FETCH ar.course c
            JOIN FETCH ar.semester sem
            WHERE ar.student.id IN :studentIds
            ORDER BY sem.startDate ASC
            """)
    List<AcademicRecord> findAllByStudentIdInWithDetails(@Param("studentIds") List<Long> studentIds);

    @Query("""
            SELECT ar FROM AcademicRecord ar
            WHERE (:studentId IS NULL OR ar.student.id = :studentId)
              AND (:semesterId IS NULL OR ar.semester.id = :semesterId)
              AND (:courseId IS NULL OR ar.course.id = :courseId)
            """)
    Page<AcademicRecord> search(
            @Param("studentId") Long studentId,
            @Param("semesterId") Long semesterId,
            @Param("courseId") Long courseId,
            Pageable pageable
    );
}

