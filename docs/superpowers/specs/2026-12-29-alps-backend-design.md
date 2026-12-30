# ALPS Backend Design Specification

- **Date:** 2026-12-29
- **Status:** Approved (2026-12-30)
- **Source Requirements:** `backend/srs_alps.md` (SRS v1.0)
- **Target Component:** `backend/` (Java 21, Spring Boot 3.2.2, Gradle Kotlin DSL, PostgreSQL 16 + Flyway)

---

## 1. Intent & Why

Build the complete **ALPS Backend** service so the platform fulfills every Backend functional and non-functional requirement in `srs_alps.md` (FR-01 through FR-05, FR-07 through FR-13 Backend orchestration/persistence/dashboards, FR-15 logging/monitoring, NFR-P/S/R/SC/M).

Today, `backend/` is only a Task 01 skeleton containing `/api/v1/health`, `OpenApiConfig`, `GlobalExceptionHandler`, a stub `SecurityConfig`, a stub `UserDetailsServiceImpl`, and a minimal `User` entity, with no Flyway migrations, no JWT authentication, no business modules, and no tests. This design turns it into a complete, tested, production-ready REST API ready for Frontend integration, AI Service integration, Docker deployment, and CI verification.

---

## 2. Goals, Non-Goals, and Anti-Goals

### Goals
- Implement the full 14-table relational schema from SRS Section 8 via Flyway migrations (`V1`, `V2`), plus persistent JWT revocation storage for stateless multi-instance logout.
- Implement JWT authentication (`POST /auth/login`, `POST /auth/logout`, `GET /auth/me`), BCrypt password hashing, account status enforcement, RBAC (`ADMIN`, `STUDENT`, `ADVISOR`), and strict resource-level authorization (students only access their own records; advisors only access assigned students).
- Implement full CRUD, pagination, search, validation, and audit logging for Users, Students, Advisors & Advisor-Student assignments, Courses, Semesters, Academic Records, LMS Learning Activities, Model Versions, Predictions, and Learning Paths & Learning Goals.
- Implement strict HTTP client integration with `ai-service` (`/health`, `/predict`, `/classify`, `/cluster`, `/recommend`, `/model/info`) with configurable timeouts and graceful `503 Service Unavailable` degradation.
- Implement Student, Advisor, and Admin Dashboard aggregation endpoints.
- Document all endpoints with OpenAPI/Swagger (including Bearer JWT auth) and verify all modules with JUnit 5 unit and Spring Boot integration/security tests.

### Non-Goals
- Implementing Python ML training pipelines or FastAPI endpoints inside `ai-service/`.
- Modifying `frontend/`, `rag-service/`, `mlops/`, or Kubernetes manifests (except ensuring Backend stays 100% compatible with existing `docker-compose.yml`, `.env.example`, `frontend/src/services/apiClient.ts`, and `.github/workflows/backend-ci.yml`).
- Adding out-of-scope SRS features (tuition, LMS external sync, AI chatbot, automated academic disciplinary actions).

### Anti-Goals
- **Never fabricate AI predictions:** When `ai-service` is down, times out, or returns `501 Not Implemented`, Backend must return `503 Service Unavailable` with a clear error message and must never persist or return mock/fake predictions (SRS UC-03, FR-13.7, `docs/API_DOCUMENTATION.md`).
- **Never leak credentials or sensitive fields:** Never expose password hashes in API responses and never hardcode production secrets or admin passwords in source code or migrations (NFR-S04, NFR-S08).
- **Never bypass authorization checks:** Every student-scoped or advisor-scoped endpoint must enforce ownership/assignment at the Service layer, not only by URL role rules (NFR-S03, NFR-S10).
- **Never break existing contracts:** Preserve `GET /api/v1/health` (`{"status":"UP","service":"alps-backend"}`), `ddl-auto: validate` in PostgreSQL mode, and `backend-ci.yml` (`./gradlew.bat clean build --no-daemon` and `./gradlew.bat test --no-daemon`).

---

## 3. Constraints & Technical Decisions

- **Runtime & Stack:** Java 21, Spring Boot 3.2.2, Spring Web, Spring Data JPA, Spring Security, Spring Validation, Spring Boot Actuator, Flyway 10.1.0, PostgreSQL 16 driver, Springdoc OpenAPI 2.5.0.
- **Dependencies Update (`backend/build.gradle.kts`):**
  - Add `org.springframework.boot:spring-boot-starter-actuator:3.2.2` so `/actuator/health`, `/actuator/info`, and `/actuator/metrics` work as configured in `application.yml`.
  - Add `com.h2database:h2` as `testImplementation` and `org.springframework.security:spring-security-test` as `testImplementation` so tests run cleanly on `windows-latest` CI without requiring a live PostgreSQL container.
- **JWT Implementation (Builder Call — zero extra dependency):** Implement RFC 7519 HMAC-SHA256 JWT signing and verification in `JwtService` using standard JDK `javax.crypto.Mac` (`HmacSHA256`), `MessageDigest.isEqual` (constant-time check), Base64URL encoding, and Jackson JSON serialization. Claims include `sub` (username), `uid` (userId), `role` (`ADMIN`/`STUDENT`/`ADVISOR`), `jti` (UUID for logout revocation), `iat`, and `exp`. Requires `jwt.secret` of at least 32 bytes.
- **Time & Numeric Conventions:**
  - All timestamps stored in UTC (`TIMESTAMP WITH TIME ZONE` in PostgreSQL / `Instant` in Java).
  - Course `score`: `DECIMAL(4,2)` in `[0.00, 10.00]`; `gpa` (on 4.0 scale per SRS 9.5): `DECIMAL(3,2)` in `[0.00, 4.00]`. When calculating GPA from course scores without an explicit GPA, convert 10-point score to 4.0 scale via weighted average by course credits (`score / 10.0 * 4.0`, rounded to 2 decimals).
  - `attendance_rate` & `assignment_completion`: `DECIMAL(5,2)` in `[0.00, 100.00]`; `study_hours`: `DECIMAL(6,2) >= 0`; `confidence_score`: `DECIMAL(5,4)` in `[0.0000, 1.0000]`.
- **Environment Configuration (`application.yml`):**
  - Preserve `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `JWT_SECRET`, `JWT_EXPIRATION_MS`, `BACKEND_PORT`, `FLYWAY_ENABLED`.
  - Add `alps.ai.base-url: ${AI_SERVICE_URL:http://localhost:8000}` (and `http://ai-service:8000` in `application-docker.yml`), `alps.ai.connect-timeout-ms: 3000`, `alps.ai.read-timeout-ms: 5000`.
  - Add `alps.cors.allowed-origins: ${CORS_ALLOWED_ORIGINS:http://localhost:5173,http://localhost:3000}`.
  - Add optional bootstrap admin config (`alps.bootstrap-admin.email`, `alps.bootstrap-admin.username`, `alps.bootstrap-admin.password`) driven strictly by env vars (`ALPS_BOOTSTRAP_ADMIN_*`); if unset, no default admin credentials are created automatically in prod/docker.

---

## 4. Approaches Considered

### Approach 1: Modular Monolith by Domain + Strict AI Client *(Selected)*
- Organize packages by business domain continuing existing `com.alps.*` layout (`auth`, `user`, `student`, `advisor`, `academic`, `lms`, `ai`, `prediction`, `learningpath`, `dashboard`, `audit`, `security`, `common`, `config`, `health`).
- Flyway migrations create all 14 SRS tables + `revoked_tokens`.
- `RestClient` calls `ai-service` strictly; unavailability or `501` yields `503 Service Unavailable`, never fabricating predictions.
- **Trade-offs:** 100% aligned with SRS and acceptance criteria, clean module boundaries, easy to test via `MockRestServiceServer`; requires `ai-service` implementation for live non-mocked UI predictions.

### Approach 2: Modular Monolith + Optional Local AI Stub Flag *(Rejected)*
- Same as Approach 1 plus a configurable local stub returning synthetic predictions.
- **Why rejected:** User selected Approach 1 to strictly respect SRS UC-03 and `docs/API_DOCUMENTATION.md` ("no endpoint returns fake predictions").

---

## 5. Architecture & Module Layout

```text
com.alps
├── AlpsApplication.java
├── common/
│   ├── ApiError.java                  # Unified error payload (timestamp, status, error, message, path, fieldErrors)
│   ├── PageResponse.java              # Standard paginated response wrapper
│   ├── GlobalExceptionHandler.java    # Maps validation, 400, 401, 403, 404, 409, 422, 503, 500
│   ├── RequestLoggingFilter.java      # Logs method, URI, status, durationMs (FR-15.3)
│   └── exception/                     # ResourceNotFoundException, DuplicateResourceException,
│                                      # BusinessValidationException, ForbiddenAccessException,
│                                      # AiServiceUnavailableException, AccountInactiveException
├── config/
│   ├── OpenApiConfig.java             # Swagger metadata + Bearer JWT SecurityScheme
│   ├── CorsConfig.java                # Configurable CORS (NFR-S09)
│   ├── RestClientConfig.java          # RestClient with connect/read timeouts for AI Service
│   └── BootstrapAdminInitializer.java # Optional env-driven initial ADMIN creation
├── security/
│   ├── SecurityConfig.java            # Stateless filter chain, BCryptPasswordEncoder, @EnableMethodSecurity
│   ├── JwtProperties.java             # Binds jwt.secret, jwt.expiration
│   ├── JwtService.java                # Pure-JDK HMAC-SHA256 JWT issue/parse/validate
│   ├── JwtAuthenticationFilter.java   # Extracts Bearer token, checks revocation & account ACTIVE status
│   ├── RevokedToken.java              # Entity for revoked_tokens table
│   ├── RevokedTokenRepository.java
│   ├── TokenRevocationService.java    # Revokes token by jti + purges expired entries
│   ├── CustomUserDetails.java         # Carries userId, username, email, roleName, status
│   ├── UserDetailsServiceImpl.java    # Loads user by username or email
│   └── AccessControlService.java      # Central ownership & advisor-assignment guard
├── auth/                              # Login, Logout, Current User (/api/v1/auth/*)
├── user/                              # Role, User, UserStatus, Admin user management (/api/v1/users/*)
├── student/                           # Student entity, CRUD, profile update, performance summary
├── advisor/                           # Advisor, AdvisorStudent assignment history & advisor endpoints
├── academic/                          # Course, Semester, AcademicRecord CRUD & GPA computation
├── lms/                               # LearningActivity CRUD & engagement aggregation
├── ai/                                # AiServiceClient, AI DTOs, ModelVersion entity & admin endpoints
├── prediction/                        # Prediction entity, orchestration with AI Service, history
├── learningpath/                      # LearningPath & LearningGoal CRUD, AI recommendation, progress tracking
├── dashboard/                         # Student, Advisor, Admin dashboard aggregation services & controllers
├── audit/                             # AuditLog entity, AuditService, Admin query endpoint
└── health/                            # HealthController (unchanged GET /api/v1/health)
```

---

## 6. Database Schema Design (Flyway)

### Migration Files (`backend/src/main/resources/db/migration/`)
1. `V1__init_schema.sql`: Creates all 14 SRS tables plus `revoked_tokens`.
2. `V2__seed_roles.sql`: Inserts `ADMIN`, `STUDENT`, `ADVISOR` into `roles`.

### Entities & Constraints

| Table | Key Columns | Constraints & Indexes |
|---|---|---|
| `roles` | `id BIGSERIAL PK`, `name VARCHAR(30)`, `description VARCHAR(255)`, `created_at TIMESTAMPTZ` | `UNIQUE(name)`, `CHECK (name IN ('ADMIN','STUDENT','ADVISOR'))` |
| `users` | `id BIGSERIAL PK`, `username VARCHAR(100)`, `email VARCHAR(255)`, `password_hash VARCHAR(255)`, `role_id BIGINT FK->roles`, `status VARCHAR(20)`, `last_login_at TIMESTAMPTZ`, `created_at`, `updated_at` | `UNIQUE(username)`, `UNIQUE(email)`, `CHECK (status IN ('ACTIVE','INACTIVE','LOCKED'))`, index on `role_id`, `status` |
| `revoked_tokens` | `jti VARCHAR(64) PK`, `user_id BIGINT FK->users`, `expires_at TIMESTAMPTZ`, `revoked_at TIMESTAMPTZ` | Index on `expires_at` |
| `advisors` | `id BIGSERIAL PK`, `user_id BIGINT FK->users`, `advisor_code VARCHAR(50)`, `full_name VARCHAR(150)`, `department VARCHAR(150)`, `phone VARCHAR(30)`, `created_at`, `updated_at` | `UNIQUE(user_id)`, `UNIQUE(advisor_code)` |
| `students` | `id BIGSERIAL PK`, `user_id BIGINT FK->users`, `student_code VARCHAR(50)`, `full_name VARCHAR(150)`, `major VARCHAR(150)`, `enrollment_year INT`, `phone VARCHAR(30)`, `current_advisor_id BIGINT NULL FK->advisors`, `created_at`, `updated_at` | `UNIQUE(user_id)`, `UNIQUE(student_code)`, `CHECK (enrollment_year BETWEEN 1990 AND 2100)`, index on `current_advisor_id`, `major`, `enrollment_year` |
| `advisor_students` | `id BIGSERIAL PK`, `advisor_id BIGINT FK->advisors`, `student_id BIGINT FK->students`, `assigned_at TIMESTAMPTZ`, `unassigned_at TIMESTAMPTZ NULL`, `active BOOLEAN NOT NULL DEFAULT TRUE`, `notes VARCHAR(500)` | Index on `(advisor_id, active)`, `(student_id, active)`. Service guarantees at most one `active=TRUE` row per student and keeps `students.current_advisor_id` in sync atomically inside one transaction. |
| `courses` | `id BIGSERIAL PK`, `course_code VARCHAR(50)`, `course_name VARCHAR(200)`, `credits INT`, `department VARCHAR(150)`, `description TEXT`, `created_at`, `updated_at` | `UNIQUE(course_code)`, `CHECK (credits BETWEEN 1 AND 20)` |
| `semesters` | `id BIGSERIAL PK`, `code VARCHAR(50)`, `name VARCHAR(100)`, `start_date DATE`, `end_date DATE`, `is_current BOOLEAN NOT NULL DEFAULT FALSE`, `created_at` | `UNIQUE(code)`, `CHECK (end_date >= start_date)` |
| `academic_records` | `id BIGSERIAL PK`, `student_id BIGINT FK->students`, `course_id BIGINT FK->courses`, `semester_id BIGINT FK->semesters`, `score DECIMAL(4,2)`, `gpa DECIMAL(3,2)`, `attendance_rate DECIMAL(5,2)`, `study_hours DECIMAL(6,2)`, `assignment_completion DECIMAL(5,2)`, `recorded_at TIMESTAMPTZ`, `updated_at TIMESTAMPTZ` | `UNIQUE(student_id, course_id, semester_id)`, `CHECK (score BETWEEN 0 AND 10)`, `CHECK (gpa BETWEEN 0 AND 4)`, `CHECK (attendance_rate BETWEEN 0 AND 100)`, `CHECK (study_hours >= 0)`, `CHECK (assignment_completion BETWEEN 0 AND 100)`, indexes on `student_id`, `semester_id`, `course_id` |
| `learning_activities` | `id BIGSERIAL PK`, `student_id BIGINT FK->students`, `login_count INT`, `resource_views INT`, `quiz_attempts INT`, `active_minutes INT`, `activity_date DATE`, `created_at TIMESTAMPTZ`, `updated_at TIMESTAMPTZ` | `UNIQUE(student_id, activity_date)`, `CHECK` all counts/minutes `>= 0`, index on `(student_id, activity_date)` |
| `model_versions` | `id BIGSERIAL PK`, `model_name VARCHAR(100)`, `algorithm VARCHAR(100)`, `version VARCHAR(50)`, `stage VARCHAR(30)`, `metrics_json TEXT`, `is_active BOOLEAN NOT NULL DEFAULT FALSE`, `registered_at TIMESTAMPTZ` | `UNIQUE(model_name, version)`, `CHECK (stage IN ('STAGING','PRODUCTION','ARCHIVED'))`, index on `is_active` |
| `predictions` | `id BIGSERIAL PK`, `student_id BIGINT FK->students`, `model_version_id BIGINT NULL FK->model_versions`, `model_version_label VARCHAR(50) NOT NULL`, `prediction_type VARCHAR(30) NOT NULL`, `predicted_class VARCHAR(50)`, `risk_level VARCHAR(20)`, `cluster_id INT NULL`, `cluster_label VARCHAR(100) NULL`, `confidence_score DECIMAL(5,4) NULL`, `input_features_json TEXT`, `explanations_json TEXT`, `predicted_at TIMESTAMPTZ NOT NULL` | `CHECK (prediction_type IN ('PREDICTION','CLASSIFICATION','CLUSTERING'))`, `CHECK (risk_level IS NULL OR risk_level IN ('LOW','MEDIUM','HIGH'))`, `CHECK (confidence_score IS NULL OR (confidence_score >= 0 AND confidence_score <= 1))`, indexes on `(student_id, predicted_at DESC)` and `(student_id, prediction_type, predicted_at DESC)` |
| `learning_paths` | `id BIGSERIAL PK`, `student_id BIGINT FK->students`, `prediction_id BIGINT NULL FK->predictions`, `title VARCHAR(255) NOT NULL`, `description TEXT`, `target_skill_or_course VARCHAR(200)`, `recommended_activity TEXT`, `recommendation_reason TEXT`, `priority VARCHAR(20) NOT NULL`, `start_date DATE`, `end_date DATE`, `status VARCHAR(20) NOT NULL`, `created_at TIMESTAMPTZ`, `updated_at TIMESTAMPTZ` | `CHECK (priority IN ('LOW','MEDIUM','HIGH'))`, `CHECK (status IN ('ACTIVE','COMPLETED','ARCHIVED'))`, index on `(student_id, status)` |
| `learning_goals` | `id BIGSERIAL PK`, `learning_path_id BIGINT FK->learning_paths ON DELETE CASCADE`, `title VARCHAR(255) NOT NULL`, `description TEXT`, `target_subject VARCHAR(200)`, `recommended_activity TEXT`, `reason TEXT`, `priority VARCHAR(20) NOT NULL`, `due_date DATE`, `status VARCHAR(20) NOT NULL`, `completed_at TIMESTAMPTZ NULL`, `created_at TIMESTAMPTZ`, `updated_at TIMESTAMPTZ` | `CHECK (priority IN ('LOW','MEDIUM','HIGH'))`, `CHECK (status IN ('PENDING','IN_PROGRESS','COMPLETED'))`, index on `learning_path_id` |
| `audit_logs` | `id BIGSERIAL PK`, `actor_user_id BIGINT NULL FK->users`, `actor_username VARCHAR(100)`, `action VARCHAR(100) NOT NULL`, `entity_type VARCHAR(100) NOT NULL`, `entity_id VARCHAR(100)`, `old_value_json TEXT`, `new_value_json TEXT`, `ip_address VARCHAR(64)`, `created_at TIMESTAMPTZ NOT NULL` | Index on `(entity_type, entity_id)`, `(actor_user_id, created_at DESC)` |

> **Compatibility note:** `V1__init_schema.sql` uses standard PostgreSQL SQL (`BIGSERIAL`, `TIMESTAMP WITH TIME ZONE`, `TEXT`, `BOOLEAN`, `DECIMAL`) compatible with both PostgreSQL 16 and H2 (`MODE=PostgreSQL`), so Flyway migrations can be verified directly in tests as well as against PostgreSQL.

---

## 7. Security & Authorization Matrix

### Authentication (FR-01)
- `POST /api/v1/auth/login`: accepts `{ "identifier": "email-or-username", "password": "..." }` (and also accepts `"email"` or `"username"` JSON alias via DTO for direct compatibility with `frontend/src/pages/auth/LoginPage.tsx`).
- Verifies user exists, `status == ACTIVE`, and `BCryptPasswordEncoder.matches(raw, hash)`.
- Updates `last_login_at`, generates JWT with `jti`, returns `{ accessToken, tokenType: "Bearer", expiresIn, user: { id, username, email, role, status, studentId, advisorId } }`.
- `POST /api/v1/auth/logout`: extracts current JWT `jti` and `exp`, inserts into `revoked_tokens`, returns `204 No Content`.
- `GET /api/v1/auth/me`: returns authenticated user profile including linked `studentId` or `advisorId`.

### Authorization Rules (FR-02, NFR-S03, NFR-S10)
| Capability | ADMIN | STUDENT | ADVISOR |
|---|---|---|---|
| `/api/v1/health`, `/actuator/health`, `/swagger-ui/**`, `/v3/api-docs/**`, `/api/v1/auth/login` | Public | Public | Public |
| `/api/v1/auth/me`, `/api/v1/auth/logout` | Yes | Yes | Yes |
| `/api/v1/users/**`, `/api/v1/audit-logs/**`, `/api/v1/admin/dashboard` | Yes | 403 | 403 |
| `/api/v1/courses/**`, `/api/v1/semesters/**` (write) | Yes | 403 | 403 |
| `/api/v1/courses/**`, `/api/v1/semesters/**` (read) | Yes | Yes | Yes |
| `/api/v1/students` (list/create) | Yes | 403 | 403 |
| `/api/v1/students/{id}` (read) | Yes | Own `studentId` only | Assigned student only |
| `/api/v1/students/{id}` (full PUT) | Yes | 403 | 403 |
| `/api/v1/students/{id}/profile` (PATCH allowed fields: `fullName`, `phone`) | Yes | Own `studentId` only | 403 |
| `/api/v1/students/{id}/performance`, `/predictions`, `/learning-paths`, `/activities`, `/dashboard` | Yes | Own `studentId` only | Assigned student only |
| `/api/v1/advisors` (list/create/assign) | Yes | 403 | 403 |
| `/api/v1/advisors/students`, `/advisors/students/{id}`, `/advisors/dashboard` | Yes (requires `?advisorId=`; `400` if omitted) | 403 | Own assigned students only |
| `/api/v1/academic-records/**`, `/api/v1/learning-activities/**` (read) | Yes (all) | Own `studentId` only | Assigned students only |
| `/api/v1/academic-records/**`, `/api/v1/learning-activities/**` (write) | Yes | 403 | 403 |
| `/api/v1/predict`, `/classify`, `/cluster` | Yes (optional `features` override allowed) | Own `studentId` only; `features` override forbidden (`403`) — always uses DB data | Assigned student only (optional `features` override allowed) |
| `/api/v1/students/{id}/learning-paths` (POST create) & `/learning-paths/{pathId}` (PUT/PATCH status/POST goals) | Yes | 403 | Assigned student only |
| `/api/v1/students/{id}/learning-paths/recommend` | Yes | Own `studentId` only | Assigned student only |
| `/api/v1/learning-goals/{goalId}/status` | Yes | Own goal only | 403 |
| `/api/v1/model-versions/**` (read) | Yes | Yes | Yes |
| `/api/v1/model-versions/**` (write) | Yes | 403 | 403 |

`AccessControlService` centralizes `assertCanReadStudent(studentId)`, `assertCanManageStudent(studentId)`, and `assertCanUpdateGoal(goalId)`, throwing `ForbiddenAccessException` (`403`) on violation.

---

## 8. REST API Specification (Base `/api/v1`)

All list endpoints support Spring pagination (`page`, `size` capped at 100, `sort`) and return `PageResponse<T>` (`content`, `page`, `size`, `totalElements`, `totalPages`, `last`).

### 8.1 Authentication & Users
- `POST /auth/login`
- `POST /auth/logout`
- `GET /auth/me`
- `GET /users` (filters: `role`, `status`, `q`)
- `POST /users` (creates a user account; primarily for `ADMIN`, or standalone `STUDENT`/`ADVISOR` accounts that can later be linked via `userId` in `POST /students` or `POST /advisors`)
- `GET /users/{id}`, `PUT /users/{id}` (updates email/username; changing `role` is rejected with `400` to prevent orphaned student/advisor profiles), `PATCH /users/{id}/status`

### 8.2 Students
- `GET /students` (filters: `q` matching code/name/email, `major`, `enrollmentYear`, `advisorId`, `riskLevel`)
- `POST /students` (either creates a linked `User` with `STUDENT` role + `Student` profile atomically, or attaches to an existing unlinked `STUDENT` user via optional `userId`; optionally assigns `advisorId`)
- `GET /students/{id}`, `PUT /students/{id}`
- `PATCH /students/{id}/profile` (student self-update of allowed fields: `fullName`, `phone`)
- `GET /students/{id}/performance` (overall GPA, per-semester GPA trend, course records, average attendance/study hours/assignment completion, weak courses below threshold `< 6.5` on 10-point scale)
- `GET /students/{id}/predictions` (paginated prediction history newest first)
- `GET /students/{id}/learning-paths` (returns `{ studentId, learningPaths: [...] }` matching SRS 9.6)
- `GET /students/{id}/activities` (paginated LMS activities with optional `fromDate`, `toDate`)

### 8.3 Advisors
- `GET /advisors`, `POST /advisors` (either creates linked `User` with `ADVISOR` role + `Advisor` profile atomically, or attaches to an existing unlinked `ADVISOR` user via optional `userId`), `GET /advisors/{id}`, `PUT /advisors/{id}`
- `POST /advisors/{advisorId}/assignments` (`{ studentId, notes }` — deactivates any previous active assignment for that student, creates new active row, updates `students.current_advisor_id`, writes audit log)
- `DELETE /advisors/{advisorId}/assignments/{studentId}` (marks assignment inactive, clears `current_advisor_id`, writes audit log)
- `GET /advisors/students` (assigned students for current advisor, or `?advisorId=` for `ADMIN` — returns `400` if `ADMIN` omits `advisorId`; paged, searchable by `q`, `riskLevel`, `predictedClass`)
- `GET /advisors/students/{id}` (detailed profile + performance summary + latest prediction/classification/cluster + active learning paths for an assigned student)
- `GET /advisors/dashboard` (for current advisor, or `?advisorId=` for `ADMIN`; returns `404` if `ADVISOR` account has no advisor profile yet)

### 8.4 Academic Data & LMS Activities
- `GET /courses`, `POST /courses`, `GET /courses/{id}`, `PUT /courses/{id}`
- `GET /semesters`, `POST /semesters`, `GET /semesters/{id}`, `PUT /semesters/{id}`
- `GET /academic-records` (filters: `studentId`, `semesterId`, `courseId`), `POST /academic-records`, `GET /academic-records/{id}`, `PUT /academic-records/{id}`, `DELETE /academic-records/{id}` (all mutations write `audit_logs`)
- `GET /learning-activities` (filters: `studentId`, `fromDate`, `toDate`), `POST /learning-activities`, `PUT /learning-activities/{id}`, `DELETE /learning-activities/{id}`

### 8.5 AI Integration, Predictions & Model Versions
- **Outbound Wire Contract to `ai-service` (Builder Call):**
  - `POST /predict`, `/classify`, `/cluster` send `{ "student_id": <long>, "features": { "gpa": <double>, "attendance_rate": <double>, "study_hours": <double>, "assignment_completion": <double>, "lms_activity": <int> } }` — matching `ai-service/app/schemas/prediction.py` snake_case fields.
  - `POST /recommend` sends `{ "student_id": <long>, "n_recommendations": 5, "features": { ... }, "predicted_class": <nullable>, "risk_level": <nullable>, "weak_courses": [...] }` — compatible with both current `RecommendationRequest` (Pydantic ignores extra fields) and richer future implementations.
- **DB Feature Aggregation Rule (Builder Call):**
  - Uses records from the `is_current = TRUE` semester if the student has records in it; otherwise uses their most recent semester with records (`semesters.start_date DESC`).
  - `gpa` = credit-weighted 4.0 GPA over selected semester; `attendance_rate`, `study_hours`, `assignment_completion` = arithmetic means over selected semester records.
  - `lms_activity` = sum of `(login_count + resource_views + quiz_attempts)` from `learning_activities` over the last 30 days (defaults to `0` if no LMS activity rows exist; only fails with `422` when the student has zero `academic_records` and no allowed `features` override was supplied).
- **Inbound Response Parsing & `modelVersion` Fallback (Builder Call):**
  - Parses both SRS camelCase (`predictedClass`, `riskLevel`, `confidenceScore`, `modelVersion`, `explanations`) and `ai-service` snake_case (`prediction`/`class_label`, `risk_level`, `confidence`/`probability`, `model_version`, `cluster_id`, `cluster_label`, `recommended_courses`, `explanation`).
  - If `ai-service` omits `model_version` on `/classify` or `/cluster`, Backend falls back to the currently active `model_versions.version` (or `"unreported"` if none is registered) so `predictions.model_version_label` remains `NOT NULL`.
- **Latest Prediction Resolution per `prediction_type` (Builder Call):**
  - Dashboards, student detail views, and `riskLevel`/`predictedClass` filters resolve the newest row **per `prediction_type`** (`PREDICTION` for `riskLevel`/`predictedClass`, `CLASSIFICATION` for latest classification if newer, `CLUSTERING` for `clusterId`/`clusterLabel`) so running `/cluster` never overwrites or nulls out a student's `riskLevel` or `predictedClass`.
- **Endpoints:**
  - `POST /predict` (SRS 9.5): authorizes `studentId`; rejects caller-supplied `features` with `403` when caller is `STUDENT`; aggregates features when omitted; calls `ai-service POST /predict`; links/upserts `model_versions`; persists `Prediction` (`predictionType = PREDICTION`); returns SRS 9.5 payload.
  - `POST /classify`: same authorization & feature flow -> calls `ai-service POST /classify` -> persists `Prediction` (`predictionType = CLASSIFICATION`).
  - `POST /cluster`: same flow -> calls `ai-service POST /cluster` -> persists `Prediction` (`predictionType = CLUSTERING`).
  - `GET /ai/health`: probes `ai-service GET /health` and returns status (`UP`/`DOWN`, details) without failing Backend.
  - `GET /ai/model-info`: queries `ai-service GET /model/info` (returns `503` if unavailable/501) alongside registered active `model_versions`.
  - `GET /model-versions`, `POST /model-versions`, `PATCH /model-versions/{id}/activate` (ADMIN manages active/approved model registry mirror).

### 8.6 Learning Paths & Learning Goals
- `POST /students/{id}/learning-paths`: create a learning path with nested goals (`ADMIN` or assigned `ADVISOR`).
- `POST /students/{id}/learning-paths/recommend`:
  - Requires the student to have at least one `academic_record` (else `422`). Passes aggregated features, weak courses, and latest `PREDICTION` (if any exists) to `ai-service POST /recommend`.
  - If `ai-service` returns structured `learningPaths` with `goals`, persists them directly; if it returns `{ recommended_courses: [...], explanation }` (matching `prediction.py`), synthesizes one `LearningPath` ("Lộ trình học tập đề xuất") linked to the latest `prediction_id` with one `PENDING` `LearningGoal` per recommended course and `recommendation_reason = explanation`.
  - **Re-recommendation behavior (Builder Call, FR-09.9):** Automatically archives (`status = ARCHIVED`) any previous `ACTIVE` AI-generated learning paths (`prediction_id IS NOT NULL`) for that student within the same transaction while leaving manually authored advisor/admin paths intact.
  - Returns `503` without modifying existing paths if `ai-service` is unavailable or returns `501`.
- `PUT /learning-paths/{pathId}`, `PATCH /learning-paths/{pathId}/status`, `POST /learning-paths/{pathId}/goals` (`ADMIN` or assigned `ADVISOR`).
- `PATCH /learning-goals/{goalId}/status`: updates goal status (`PENDING` / `IN_PROGRESS` / `COMPLETED`), sets/clears `completedAt`, automatically marks parent `LearningPath` as `COMPLETED` if all goals are `COMPLETED` (or `ACTIVE` if reopened), and returns updated goal + path progress percentage.

### 8.7 Dashboards & Audit Logs
- `GET /students/me/dashboard` and `GET /students/{id}/dashboard`: student profile, current GPA, semester GPA chart series, latest classification & risk level, weak courses, active learning paths with goal completion %, recent LMS activities, prediction history.
- `GET /advisors/dashboard`: total assigned students, classification distribution map, risk distribution map (`LOW`, `MEDIUM`, `HIGH`), high-risk student summaries, semester average GPA trend across assigned cohort.
- `GET /admin/dashboard`: total users (by role & status), total students, total advisors, total courses & academic records, active model version(s), live AI Service health probe status, Backend status.
- `GET /audit-logs` (ADMIN only, paginated, filterable by `entityType`, `action`, `actorUserId`).

---

## 9. Error Handling & Observability

- **Unified `ApiError` JSON** returned by `GlobalExceptionHandler`:
  ```json
  {
    "timestamp": "2026-12-29T14:00:00Z",
    "status": 503,
    "error": "SERVICE_UNAVAILABLE",
    "message": "AI Service hiện chưa khả dụng hoặc chưa triển khai mô hình dự đoán",
    "path": "/api/v1/predict",
    "fieldErrors": null
  }
  ```
  Matches `frontend/src/services/apiClient.ts` which reads `payload.message`.
- **Audit Logging (FR-05.9):** Automatically recorded via `AuditService` on user creation/status change, student/advisor creation & assignment changes, academic record create/update/delete, and model version activation.
- **Request Timing & Error Logging (FR-15.1, FR-15.3):** `RequestLoggingFilter` logs `method`, `path`, `status`, and `durationMs` via SLF4J; `GlobalExceptionHandler` logs unexpected 5xx exceptions with stack trace while returning sanitized messages to clients.

---

## 10. Verification & Testing Plan

- **Unit Tests (JUnit 5 + Mockito):**
  - `JwtServiceTest`: token generation, claim extraction, tampering detection, expiration rejection.
  - `AuthServiceTest`: login by email/username, wrong password, locked account, logout revocation.
  - `StudentServiceTest`, `AdvisorServiceTest`, `AcademicRecordServiceTest`, `LearningPathServiceTest`, `PredictionServiceTest`, `DashboardServiceTest`.
- **Integration & Security Tests (`@SpringBootTest`, `MockMvc`, H2 PostgreSQL mode + Flyway enabled in test profile, `MockRestServiceServer`):**
  - Flyway `V1` + `V2` execute cleanly against H2 (`MODE=PostgreSQL`) with `ddl-auto: validate` proving JPA entity ↔ SQL schema parity!
  - Full Auth lifecycle (`login` -> `me` -> `logout` -> old token rejected with `401`).
  - RBAC & IDOR security matrix tests (`TC-RBAC`): student accessing another student (`403`), advisor accessing unassigned student (`403`), non-admin calling admin endpoints (`403`).
  - Academic CRUD + GPA computation + audit log creation (`TC-ACADEMIC`).
  - Prediction integration (`TC-PREDICT`, `TC-AI-API`): mocked `200 OK` from AI Service persists `Prediction` + `ModelVersion`; mocked `501 Not Implemented` / connection failure returns `503 Service Unavailable` and persists zero rows.
  - Learning Path & Goal progress tracking (`TC-PATH`).
  - Student, Advisor, and Admin Dashboard aggregation tests.
- **CI Verification Commands:**
  - `./gradlew.bat clean build --no-daemon`
  - `./gradlew.bat test --no-daemon`

---

## 11. Left to the Builder

- Exact DTO field ordering and helper mapper implementation details (manual mappers or static `from()` factory methods — prefer explicit Java mappers over MapStruct to avoid Kotlin `kapt` annotation processor conflicts in `build.gradle.kts`).
- Exact SQL index naming conventions and Flyway checksum layout.
- Exact pagination default size (`20`) and sort defaults (`createdAt DESC` / `id DESC`).

