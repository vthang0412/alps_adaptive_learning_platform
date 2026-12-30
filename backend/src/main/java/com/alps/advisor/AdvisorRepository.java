package com.alps.advisor;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AdvisorRepository extends JpaRepository<Advisor, Long> {
    Optional<Advisor> findByUserId(Long userId);
    boolean existsByAdvisorCodeIgnoreCase(String advisorCode);
    boolean existsByUserId(Long userId);

    @Query("""
            SELECT a FROM Advisor a JOIN a.user u
            WHERE (:q IS NULL OR :q = '' OR LOWER(a.fullName) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(a.advisorCode) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%')))
              AND (:department IS NULL OR :department = '' OR LOWER(a.department) = LOWER(:department))
            """)
    Page<Advisor> search(@Param("q") String q, @Param("department") String department, Pageable pageable);
}
