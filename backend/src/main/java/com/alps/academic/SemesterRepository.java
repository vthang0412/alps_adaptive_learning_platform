package com.alps.academic;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SemesterRepository extends JpaRepository<Semester, Long> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<Semester> findFirstByCurrentTrue();
}

