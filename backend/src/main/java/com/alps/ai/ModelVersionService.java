package com.alps.ai;

import com.alps.audit.AuditService;
import com.alps.common.exception.DuplicateResourceException;
import com.alps.common.exception.ResourceNotFoundException;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ModelVersionService {

    private final ModelVersionRepository modelVersionRepository;
    private final AuditService auditService;

    public ModelVersionService(ModelVersionRepository modelVersionRepository, AuditService auditService) {
        this.modelVersionRepository = modelVersionRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public Page<ModelVersionResponse> list(Pageable pageable) {
        return modelVersionRepository.findAll(pageable).map(ModelVersionResponse::from);
    }

    @Transactional(readOnly = true)
    public List<ModelVersionResponse> getActiveModels() {
        return modelVersionRepository.findByActiveTrueOrderByRegisteredAtDesc().stream()
                .map(ModelVersionResponse::from)
                .toList();
    }

    @Transactional
    public ModelVersionResponse register(ModelVersionRequest req) {
        String name = req.modelName().trim();
        String version = req.version().trim();
        if (modelVersionRepository.existsByModelNameIgnoreCaseAndVersionIgnoreCase(name, version)) {
            throw new DuplicateResourceException("Phiên bản mô hình đã tồn tại: " + name + ":" + version);
        }
        if (req.isActive()) {
            deactivateModelFamily(name);
        }
        ModelVersion mv = new ModelVersion();
        mv.setModelName(name);
        mv.setAlgorithm(req.algorithm().trim());
        mv.setVersion(version);
        mv.setStage(req.stage() != null ? req.stage() : ModelStage.STAGING);
        mv.setMetricsJson(req.metricsJson());
        mv.setActive(req.isActive());
        ModelVersion saved = modelVersionRepository.save(mv);
        ModelVersionResponse resp = ModelVersionResponse.from(saved);
        auditService.log("MODEL_VERSION_REGISTERED", "MODEL_VERSION", String.valueOf(saved.getId()), null, resp);
        return resp;
    }

    @Transactional
    public ModelVersionResponse activate(Long id) {
        ModelVersion mv = modelVersionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiên bản mô hình với ID: " + id));
        deactivateModelFamily(mv.getModelName());
        mv.setActive(true);
        mv.setStage(ModelStage.PRODUCTION);
        ModelVersionResponse resp = ModelVersionResponse.from(modelVersionRepository.save(mv));
        auditService.log("MODEL_VERSION_ACTIVATED", "MODEL_VERSION", String.valueOf(id), null, resp);
        return resp;
    }

    private void deactivateModelFamily(String modelName) {
        for (ModelVersion existing : modelVersionRepository.findByModelNameIgnoreCaseAndActiveTrue(modelName)) {
            existing.setActive(false);
            modelVersionRepository.save(existing);
        }
    }
}

