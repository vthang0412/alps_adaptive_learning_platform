package com.alps.academic;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CourseRepository extends JpaRepository<Course, Long> {
    boolean existsByCourseCodeIgnoreCase(String courseCode);

    @Query("""
            SELECT c FROM Course c
            WHERE (:q IS NULL OR :q = '' OR LOWER(c.courseCode) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(c.courseName) LIKE LOWER(CONCAT('%', :q, '%')))
              AND (:department IS NULL OR :department = '' OR LOWER(c.department) = LOWER(:department))
            """)
    Page<Course> search(@Param("q") String q, @Param("department") String department, Pageable pageable);
}

