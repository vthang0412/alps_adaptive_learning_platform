-- Seed default system roles (idempotent)
INSERT INTO roles (name, description)
SELECT 'ADMIN', 'System Administrator'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ADMIN');

INSERT INTO roles (name, description)
SELECT 'STUDENT', 'Student'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'STUDENT');

INSERT INTO roles (name, description)
SELECT 'ADVISOR', 'Academic Advisor'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ADVISOR');

