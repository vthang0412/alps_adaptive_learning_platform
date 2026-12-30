package com.alps.ai;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModelVersionRepository extends JpaRepository<ModelVersion, Long> {
    boolean existsByModelNameIgnoreCaseAndVersionIgnoreCase(String modelName, String version);
    Optional<ModelVersion> findFirstByVersionOrderByRegisteredAtDesc(String version);
    List<ModelVersion> findByActiveTrueOrderByRegisteredAtDesc();
    Optional<ModelVersion> findFirstByActiveTrueOrderByRegisteredAtDesc();
    List<ModelVersion> findByModelNameIgnoreCaseAndActiveTrue(String modelName);
}

