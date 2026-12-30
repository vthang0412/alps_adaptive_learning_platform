-- Track whether a learning path was manually created or AI-recommended
ALTER TABLE learning_paths
    ADD COLUMN source VARCHAR(20) NOT NULL DEFAULT 'MANUAL';

ALTER TABLE learning_paths
    ADD CONSTRAINT chk_learning_paths_source CHECK (source IN ('MANUAL', 'AI_RECOMMENDED'));

UPDATE learning_paths SET source = 'AI_RECOMMENDED' WHERE prediction_id IS NOT NULL;

CREATE INDEX idx_learning_paths_student_status_source ON learning_paths (student_id, status, source);

