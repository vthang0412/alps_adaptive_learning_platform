# ALPS Backend Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implement the complete ALPS Spring Boot 3.2.2 Backend (15-table PostgreSQL/Flyway schema, JWT Auth & RBAC, Student/Advisor/Academic/LMS/Prediction/LearningPath/Dashboard/Audit REST APIs, strict `ai-service` integration, Swagger/OpenAPI, and full JUnit 5 test suite) matching `srs_alps.md`.

**Architecture:** Domain-oriented modular monolith under `com.alps.*` (`auth`, `user`, `student`, `advisor`, `academic`, `lms`, `ai`, `prediction`, `learningpath`, `dashboard`, `audit`, `security`, `common`, `config`, `health`). Flyway manages all relational schema migrations (`V1__init_schema.sql`, `V2__seed_roles.sql`) validated by Hibernate (`ddl-auto: validate`) in both PostgreSQL and H2 (`MODE=PostgreSQL`) tests. `AiServiceClient` communicates strictly with `ai-service` over Spring `RestClient`, returning `503 Service Unavailable` when unavailable or `501` without ever fabricating predictions.

**Tech Stack:** Java 21, Spring Boot 3.2.2 (Web, Data JPA, Security, Validation, Actuator), PostgreSQL 16, Flyway 10.1.0, Springdoc OpenAPI 2.5.0, H2 (`MODE=PostgreSQL` for tests), JUnit 5, Mockito, `MockMvc`, `MockRestServiceServer`, Gradle Kotlin DSL.

**Spec:** `docs/superpowers/specs/2026-12-29-alps-backend-design.md`

---

## Global Constraints

- Java 21 toolchain, Spring Boot 3.2.2, Gradle Kotlin DSL (`backend/build.gradle.kts`).
- Keep `GET /api/v1/health` returning `{"status":"UP","service":"alps-backend"}` publicly without auth.
- Preserve existing env vars (`DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `JWT_SECRET`, `JWT_EXPIRATION_MS`, `BACKEND_PORT`, `FLYWAY_ENABLED`, `SPRING_PROFILES_ACTIVE`) and add `AI_SERVICE_URL`, `CORS_ALLOWED_ORIGINS`, `ALPS_BOOTSTRAP_ADMIN_*`.
- Never hardcode production credentials or admin passwords in source code or migrations (NFR-S08).
- Never return password hashes in API responses (NFR-S04).
- Never fabricate or persist fake AI predictions when `ai-service` is unavailable or returns `501` (SRS UC-03, FR-13.7).
- All timestamps stored in UTC (`TIMESTAMP WITH TIME ZONE` / `Instant`); course `score` in `[0.00, 10.00]`, `gpa` in `[0.00, 4.00]`, `attendance_rate` & `assignment_completion` in `[0.00, 100.00]`, `study_hours >= 0`, `confidence_score` in `[0.0000, 1.0000]`.
- Keep `spring.jpa.hibernate.ddl-auto: validate` in both runtime (`application.yml`) and test (`application-test.yml` with Flyway enabled on H2 PostgreSQL mode) so schema drift fails tests immediately.
- CI commands `./gradlew.bat clean build --no-daemon` and `./gradlew.bat test --no-daemon` must exit 0.

## Review Focus

1. **Revoked JWT or account locked mid-session:** Logging out (`POST /auth/logout`) or having an admin change user status to `LOCKED`/`INACTIVE` while a valid unexpired JWT is held must immediately reject subsequent requests with `401 Unauthorized` (tested in Task 2).
2. **Student forging AI features or accessing peer data/goals:** A `STUDENT` sending caller-supplied `features` to `POST /predict`, reading another student's profile/records/predictions, or updating another student's learning goal must receive `403 Forbidden` with zero DB mutation (tested in Tasks 3, 5, 6).
3. **Previous advisor retains access after student reassignment:** Reassigning a student to Advisor B must deactivate Advisor A's `advisor_students` row, update `students.current_advisor_id`, and cause Advisor A's next request for that student to fail with `403 Forbidden` (tested in Task 3).
4. **Running `/cluster` overwrites latest `riskLevel` / `predictedClass`:** Calling `POST /cluster` after `POST /predict` must preserve the student's latest `PREDICTION` `riskLevel` and `predictedClass` across dashboards and list filters (tested in Tasks 5 & 7).
5. **AI Service `501`/unreachable degrades gracefully without breaking Backend or mutating state:** `POST /predict` and `POST /students/{id}/learning-paths/recommend` return `503 Service Unavailable` with zero persisted predictions and zero archived learning paths, while `GET /admin/dashboard` still returns `200 OK` reporting `aiServiceStatus: "DOWN"` (tested in Tasks 5, 6, 7).

---

## File Structure Overview

- **Build & Config:** `backend/build.gradle.kts`, `backend/src/main/resources/application.yml`, `application-docker.yml`, `backend/src/test/resources/application-test.yml`
- **Flyway Migrations:** `backend/src/main/resources/db/migration/V1__init_schema.sql`, `V2__seed_roles.sql`
- **Common & Config:** `com.alps.common.*`, `com.alps.config.*`
- **Security & Auth:** `com.alps.security.*`, `com.alps.auth.*`
- **Domain Modules:** `com.alps.user.*`, `com.alps.audit.*`, `com.alps.student.*`, `com.alps.advisor.*`, `com.alps.academic.*`, `com.alps.lms.*`, `com.alps.ai.*`, `com.alps.prediction.*`, `com.alps.learningpath.*`, `com.alps.dashboard.*`
- **Tests:** `backend/src/test/java/com/alps/**` (unit + Spring Boot integration/security tests)
- **Docs Update:** `docs/API_DOCUMENTATION.md`, `docs/DATABASE_DESIGN.md`

---

### Task 1: Build Configuration, Flyway Schema (15 Tables), & Common Infrastructure

**Files:**
- Modify: `backend/build.gradle.kts`
- Modify: `backend/src/main/resources/application.yml`
- Create: `backend/src/main/resources/application-docker.yml`
- Modify: `backend/src/test/resources/application-test.yml`
- Create: `backend/src/main/resources/db/migration/V1__init_schema.sql`
- Create: `backend/src/main/resources/db/migration/V2__seed_roles.sql`
- Create: `backend/src/main/java/com/alps/common/ApiError.java`
- Create: `backend/src/main/java/com/alps/common/PageResponse.java`
- Create: `backend/src/main/java/com/alps/common/RequestLoggingFilter.java`
- Create: `backend/src/main/java/com/alps/common/exception/ResourceNotFoundException.java`
- Create: `backend/src/main/java/com/alps/common/exception/DuplicateResourceException.java`
- Create: `backend/src/main/java/com/alps/common/exception/BusinessValidationException.java`
- Create: `backend/src/main/java/com/alps/common/exception/ForbiddenAccessException.java`
- Create: `backend/src/main/java/com/alps/common/exception/AiServiceUnavailableException.java`
- Create: `backend/src/main/java/com/alps/common/exception/AccountInactiveException.java`
- Modify: `backend/src/main/java/com/alps/common/GlobalExceptionHandler.java`
- Modify: `backend/src/main/java/com/alps/config/OpenApiConfig.java`
- Create: `backend/src/main/java/com/alps/config/CorsConfig.java`
- Create: `backend/src/main/java/com/alps/config/RestClientConfig.java`
- Test: `backend/src/test/java/com/alps/SchemaAndHealthIntegrationTest.java`

**Interfaces:**
- Consumes: Existing `AlpsApplication`, `HealthController`.
- Produces:
  - `ApiError(Instant timestamp, int status, String error, String message, String path, Map<String, String> fieldErrors)`
  - `PageResponse<T>` with static factory `PageResponse.from(Page<T>)`
  - Exception types mapped cleanly by `GlobalExceptionHandler`: `ResourceNotFoundException` (404), `DuplicateResourceException` (409), `BusinessValidationException` (422), `ForbiddenAccessException` (403), `AiServiceUnavailableException` (503), `AccountInactiveException` (403), `MethodArgumentNotValidException` (400 with `fieldErrors`), `IllegalArgumentException` (400), `BadCredentialsException` (401).
  - Flyway schema with all 15 tables (`roles`, `users`, `revoked_tokens`, `advisors`, `students`, `advisor_students`, `courses`, `semesters`, `academic_records`, `learning_activities`, `model_versions`, `predictions`, `learning_paths`, `learning_goals`, `audit_logs`).
  - `RestClient` bean named `aiRestClient` configured from `alps.ai.*` properties.

- [ ] **Step 1: Update `backend/build.gradle.kts` and verify Gradle/JUnit 5 setup**
  - Add `implementation("org.springframework.boot:spring-boot-starter-actuator:3.2.2")`.
  - Add `testImplementation("com.h2database:h2")` and `testImplementation("org.springframework.security:spring-security-test")`.
  - Add `tasks.withType<Test> { useJUnitPlatform() }` so Gradle runs JUnit 5 tests reliably.
  - Ensure Gradle wrapper version compatibility if Gradle 9.7.1 conflicts with Spring Boot 3.2.2 / Kotlin 1.9.23 (pin to `gradle-8.14.3-bin.zip` matching `deployment/docker/backend.Dockerfile` if needed).

- [ ] **Step 2: Write Flyway migrations `V1__init_schema.sql` and `V2__seed_roles.sql`**
  - Define all 15 tables with exact columns, PKs, FKs, UNIQUE constraints, CHECK constraints, and composite indexes from Spec Section 6 (including `(student_id, prediction_type, predicted_at DESC)` on `predictions`).
  - Ensure SQL syntax is 100% compatible with PostgreSQL 16 and H2 (`MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH`).
  - `V2__seed_roles.sql`: Insert `ADMIN`, `STUDENT`, `ADVISOR` into `roles` idempotently.

- [ ] **Step 3: Configure `application.yml`, `application-docker.yml`, and `application-test.yml`**
  - Keep `application.yml` env-driven; add `alps.ai.*`, `alps.cors.allowed-origins`, and `alps.bootstrap-admin.*` defaults.
  - `application-docker.yml`: sets `alps.ai.base-url: ${AI_SERVICE_URL:http://ai-service:8000}`.
  - `application-test.yml`: uses `jdbc:h2:mem:alps_test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1`, `flyway.enabled: true`, `jpa.hibernate.ddl-auto: validate`, test `jwt.secret` (>= 32 chars).

- [ ] **Step 4: Implement `com.alps.common.*` and `com.alps.config.*`**
  - Implement `ApiError`, `PageResponse<T>`, all 6 domain exceptions, `GlobalExceptionHandler`, `RequestLoggingFilter` (logs method, URI, status, elapsed ms).
  - Update `OpenApiConfig` with `SecurityScheme` (`bearerAuth`, HTTP Bearer JWT) and API metadata.
  - Implement `CorsConfig` reading `alps.cors.allowed-origins` and `RestClientConfig` building `aiRestClient` via `SimpleClientHttpRequestFactory` with `connectTimeout` (3000ms) and `readTimeout` (5000ms).

- [ ] **Step 5: Write `SchemaAndHealthIntegrationTest` and verify it passes**
  - Assert `GET /api/v1/health` returns `200` with `{"status":"UP","service":"alps-backend"}`.
  - Assert `GET /actuator/health` returns `200` with `status: UP`.
  - Query `JdbcTemplate` for all 15 table names and verify `roles` contains `ADMIN`, `STUDENT`, `ADVISOR`.
  - Run: `.\gradlew.bat test --tests com.alps.SchemaAndHealthIntegrationTest --no-daemon`
  - Expected: PASS (Flyway V1+V2 succeed and Hibernate validates).

- [ ] **Step 6: Commit Task 1**

---

### Task 2: Security Foundation, JWT Service, Authentication (`/auth/*`), & Audit Logging

**Files:**
- Create: `backend/src/main/java/com/alps/user/RoleName.java`
- Create: `backend/src/main/java/com/alps/user/Role.java`
- Create: `backend/src/main/java/com/alps/user/RoleRepository.java`
- Create: `backend/src/main/java/com/alps/user/UserStatus.java`
- Modify: `backend/src/main/java/com/alps/user/User.java`
- Modify: `backend/src/main/java/com/alps/user/UserRepository.java`
- Create: `backend/src/main/java/com/alps/audit/AuditLog.java`
- Create: `backend/src/main/java/com/alps/audit/AuditLogRepository.java`
- Create: `backend/src/main/java/com/alps/audit/AuditService.java`
- Create: `backend/src/main/java/com/alps/audit/AuditLogResponse.java`
- Create: `backend/src/main/java/com/alps/audit/AuditLogController.java`
- Create: `backend/src/main/java/com/alps/security/JwtProperties.java`
- Create: `backend/src/main/java/com/alps/security/JwtClaims.java`
- Create: `backend/src/main/java/com/alps/security/JwtService.java`
- Create: `backend/src/main/java/com/alps/security/RevokedToken.java`
- Create: `backend/src/main/java/com/alps/security/RevokedTokenRepository.java`
- Create: `backend/src/main/java/com/alps/security/TokenRevocationService.java`
- Create: `backend/src/main/java/com/alps/security/CustomUserDetails.java`
- Modify: `backend/src/main/java/com/alps/security/UserDetailsServiceImpl.java`
- Create: `backend/src/main/java/com/alps/security/JwtAuthenticationFilter.java`
- Modify: `backend/src/main/java/com/alps/security/SecurityConfig.java`
- Create: `backend/src/main/java/com/alps/config/BootstrapAdminInitializer.java`
- Create: `backend/src/main/java/com/alps/auth/dto/LoginRequest.java`
- Create: `backend/src/main/java/com/alps/auth/dto/LoginResponse.java`
- Create: `backend/src/main/java/com/alps/auth/dto/UserProfileResponse.java`
- Create: `backend/src/main/java/com/alps/auth/AuthService.java`
- Create: `backend/src/main/java/com/alps/auth/AuthController.java`
- Test: `backend/src/test/java/com/alps/security/JwtServiceTest.java`
- Test: `backend/src/test/java/com/alps/auth/AuthIntegrationTest.java`

**Interfaces:**
- Consumes: Task 1 exceptions, `ApiError`, `PageResponse`, `V1` tables (`roles`, `users`, `revoked_tokens`, `audit_logs`).
- Produces:
  - `Role`, `RoleName` (`ADMIN`, `STUDENT`, `ADVISOR`), `User`, `UserStatus` (`ACTIVE`, `INACTIVE`, `LOCKED`), `RoleRepository`, `UserRepository`.
  - `JwtService`: `generateToken(User user) -> String`, `parseAndValidate(String token) -> JwtClaims`, `getExpirationMs() -> long`.
  - `CustomUserDetails`: `getUserId()`, `getEmail()`, `getRoleName()`, `getStatus()`.
  - `AuditService`: `log(String action, String entityType, String entityId, Object oldVal, Object newVal)` (auto-resolves current authenticated user & request IP when available).
  - Endpoints: `POST /api/v1/auth/login`, `POST /api/v1/auth/logout`, `GET /api/v1/auth/me`, `GET /api/v1/audit-logs` (ADMIN only).

- [ ] **Step 1: Write unit tests in `JwtServiceTest`**
  - Test valid token generation & claim round-trip (`sub`, `uid`, `role`, `jti`, `iat`, `exp`).
  - Test tampered payload or signature throws `JwtException`/invalid exception.
  - Test expired token is rejected.
  - Test secret shorter than 32 bytes throws `IllegalStateException` on startup.

- [ ] **Step 2: Implement `Role`, `User` (aligned with `V1__init_schema.sql`), `AuditLog`, and `AuditService`**
  - Map `users.password_hash`, `users.role_id`, `users.status`, `users.last_login_at`, `created_at`, `updated_at`.
  - `AuditLogController`: `GET /api/v1/audit-logs` (`@PreAuthorize("hasRole('ADMIN')")`, filters `entityType`, `action`, `actorUserId`, paginated).

- [ ] **Step 3: Implement `JwtService`, `TokenRevocationService`, `UserDetailsServiceImpl`, `JwtAuthenticationFilter`, `SecurityConfig`, and `BootstrapAdminInitializer`**
  - `JwtAuthenticationFilter`: checks Bearer header -> validates JWT -> checks `!tokenRevocationService.isRevoked(jti)` -> loads `CustomUserDetails` -> checks `status == ACTIVE` -> sets `SecurityContextHolder`. Invalid/revoked/locked leaves unauthenticated (`401`).
  - `SecurityConfig`: enables `@EnableMethodSecurity`, configures `BCryptPasswordEncoder`, CORS, stateless session, permits `/api/v1/health`, `/actuator/health`, `/swagger-ui/**`, `/v3/api-docs/**`, `/api/v1/auth/login`, registers JSON `AuthenticationEntryPoint` (401 `ApiError`) and `AccessDeniedHandler` (403 `ApiError`).
  - `BootstrapAdminInitializer`: runs on `ApplicationReadyEvent`; if `alps.bootstrap-admin.email` and `password` are non-blank and no user with that email exists, creates an `ACTIVE` `ADMIN` user.

- [ ] **Step 4: Implement `AuthService` and `AuthController`**
  - `LoginRequest` accepts `identifier`, `email`, or `username` (at least one required) + `password`.
  - `POST /api/v1/auth/login`: verifies credentials & `ACTIVE` status, updates `last_login_at`, returns `LoginResponse` (never includes passwordHash).
  - `POST /api/v1/auth/logout`: revokes current token's `jti` until `exp`, returns `204`.
  - `GET /api/v1/auth/me`: returns `UserProfileResponse` (with nullable `studentId` and `advisorId` populated via optional lookup hook expanded in Task 3).

- [ ] **Step 5: Write `AuthIntegrationTest` (including Review Focus #1) and verify all tests pass**
  - Test login by email (`200`, returns JWT) and login by username (`200`).
  - Test wrong password (`401`), `LOCKED`/`INACTIVE` user login (`403`).
  - Test `GET /api/v1/auth/me` with valid token (`200`) and without token (`401`).
  - **Review Focus #1:** Test `POST /api/v1/auth/logout` returns `204` and reusing that exact token on `GET /api/v1/auth/me` returns `401`. Also test locking a user while holding an unexpired JWT immediately causes `GET /api/v1/auth/me` to return `401`.
  - Run: `.\gradlew.bat test --tests "com.alps.security.*" --tests "com.alps.auth.*" --no-daemon`
  - Expected: PASS.

- [ ] **Step 6: Commit Task 2**

---

### Task 3: User Management (`/users`), Student Management (`/students`), Advisor Management (`/advisors`), & AccessControlService

**Files:**
- Create: `backend/src/main/java/com/alps/user/dto/*` (`CreateUserRequest`, `UpdateUserRequest`, `UpdateUserStatusRequest`, `UserResponse`)
- Create: `backend/src/main/java/com/alps/user/UserService.java`
- Create: `backend/src/main/java/com/alps/user/UserController.java`
- Create: `backend/src/main/java/com/alps/student/Student.java`
- Create: `backend/src/main/java/com/alps/student/StudentRepository.java`
- Create: `backend/src/main/java/com/alps/student/dto/*` (`CreateStudentRequest`, `UpdateStudentRequest`, `UpdateStudentProfileRequest`, `StudentResponse`)
- Create: `backend/src/main/java/com/alps/student/StudentService.java`
- Create: `backend/src/main/java/com/alps/student/StudentController.java`
- Create: `backend/src/main/java/com/alps/advisor/Advisor.java`
- Create: `backend/src/main/java/com/alps/advisor/AdvisorStudent.java`
- Create: `backend/src/main/java/com/alps/advisor/AdvisorRepository.java`
- Create: `backend/src/main/java/com/alps/advisor/AdvisorStudentRepository.java`
- Create: `backend/src/main/java/com/alps/advisor/dto/*` (`CreateAdvisorRequest`, `UpdateAdvisorRequest`, `AssignStudentRequest`, `AdvisorResponse`, `AdvisorAssignmentResponse`)
- Create: `backend/src/main/java/com/alps/advisor/AdvisorService.java`
- Create: `backend/src/main/java/com/alps/advisor/AdvisorController.java`
- Create: `backend/src/main/java/com/alps/security/AccessControlService.java`
- Modify: `backend/src/main/java/com/alps/auth/AuthService.java` (populate `studentId`/`advisorId`)
- Test: `backend/src/test/java/com/alps/student/StudentAndAdvisorIntegrationTest.java`

**Interfaces:**
- Consumes: Task 2 `User`, `Role`, `AuditService`, `CustomUserDetails`, `SecurityConfig`.
- Produces:
  - `Student`, `StudentRepository`, `Advisor`, `AdvisorRepository`, `AdvisorStudent`, `AdvisorStudentRepository`.
  - `AccessControlService`: `getCurrentUser()`, `isAdmin()`, `isStudent()`, `isAdvisor()`, `requireCurrentStudentId()`, `requireCurrentAdvisorId()`, `assertCanReadStudent(Long studentId)`, `assertCanManageStudent(Long studentId)`, `resolveTargetAdvisorId(Long requestedAdvisorId)`.
  - Endpoints: `/users/**`, `/students/**` (CRUD + `/profile`), `/advisors/**` (CRUD + `/assignments` + `/advisors/students` + `/advisors/students/{id}`).

- [ ] **Step 1: Implement `UserService` and `UserController` (`/api/v1/users`)**
  - `ADMIN`-only CRUD + `PATCH /users/{id}/status`.
  - `PUT /users/{id}` updates `username`/`email` only; if a role change is attempted or invalid field passed, reject with `400`.
  - Log `USER_CREATED`, `USER_UPDATED`, `USER_STATUS_CHANGED` via `AuditService`.

- [ ] **Step 2: Implement `Student`, `Advisor`, `AdvisorStudent` entities & repositories**
  - Match `V1__init_schema.sql` columns (`students.current_advisor_id`, `advisor_students.active`, `assigned_at`, `unassigned_at`).
  - Repository queries: paginated student search (`q`, `major`, `enrollmentYear`, `advisorId`), advisor assigned students (`advisorId`, `q`), active assignment lookup.

- [ ] **Step 3: Implement `AccessControlService` and wire `studentId`/`advisorId` into `AuthService`**
  - `assertCanReadStudent(studentId)`: passes for `ADMIN`; for `STUDENT` checks `student.user.id == currentUser.id`; for `ADVISOR` checks `advisorStudentRepository.existsByAdvisorUserIdAndStudentIdAndActiveTrue(currentUser.id, studentId)`; else throws `ForbiddenAccessException` (`403`).
  - `resolveTargetAdvisorId(requestedAdvisorId)`: for `ADVISOR` returns own advisorId (throws `404` if no advisor profile, `403` if mismatched); for `ADMIN` requires non-null `requestedAdvisorId` (else throws `IllegalArgumentException` -> `400`).

- [ ] **Step 4: Implement `StudentService`/`StudentController` and `AdvisorService`/`AdvisorController`**
  - `POST /students`: supports either creating a new `User` (`STUDENT` role) atomically or attaching to an existing unlinked `STUDENT` `userId`; optionally assigns `advisorId` atomically via `AdvisorService`.
  - `PATCH /students/{id}/profile`: `ADMIN` or own `STUDENT` updates only `fullName` and `phone`.
  - `POST /advisors/{advisorId}/assignments`: in one `@Transactional` method, deactivates any existing `active=true` row for `studentId` (`active=false`, `unassignedAt=now`), inserts new `active=true` row, sets `student.currentAdvisor = advisor`, writes `ADVISOR_ASSIGNED` audit log.
  - `DELETE /advisors/{advisorId}/assignments/{studentId}`: deactivates active assignment, clears `student.currentAdvisor`, writes `ADVISOR_UNASSIGNED` audit log.

- [ ] **Step 5: Write `StudentAndAdvisorIntegrationTest` (including Review Focus #2 & #3) and verify**
  - Test `POST /users`, `PUT /users/{id}` rejecting role change, `PATCH /users/{id}/status`.
  - Test `POST /students` (atomic & linking existing `userId`), `GET /students?q=...`, `PATCH /students/{id}/profile`.
  - **Review Focus #2 (part 1):** Student A cannot `GET /students/{studentB}` or `PATCH /students/{studentB}/profile` (`403`); Student/Advisor cannot `POST /students` or `GET /users` (`403`).
  - **Review Focus #3:** Assign Student 1 to Advisor A -> Advisor A reads Student 1 (`200`), Advisor B gets `403`. Reassign Student 1 to Advisor B -> verify only 1 active row in `advisor_students`, `students.current_advisor_id == advisorB.id`, Advisor B gets `200`, and Advisor A immediately gets `403`.
  - Test `ADMIN` calling `GET /advisors/students` without `?advisorId=` gets `400`, with `?advisorId=` gets `200`.
  - Run: `.\gradlew.bat test --tests com.alps.student.StudentAndAdvisorIntegrationTest --no-daemon`
  - Expected: PASS.

- [ ] **Step 6: Commit Task 3**

---

### Task 4: Academic Data (`/courses`, `/semesters`, `/academic-records`) & LMS Activities (`/learning-activities`)

**Files:**
- Create: `backend/src/main/java/com/alps/academic/Course.java`
- Create: `backend/src/main/java/com/alps/academic/Semester.java`
- Create: `backend/src/main/java/com/alps/academic/AcademicRecord.java`
- Create: `backend/src/main/java/com/alps/academic/CourseRepository.java`
- Create: `backend/src/main/java/com/alps/academic/SemesterRepository.java`
- Create: `backend/src/main/java/com/alps/academic/AcademicRecordRepository.java`
- Create: `backend/src/main/java/com/alps/academic/dto/*` (`CourseRequest`, `CourseResponse`, `SemesterRequest`, `SemesterResponse`, `AcademicRecordRequest`, `AcademicRecordResponse`, `StudentPerformanceResponse`, `SemesterPerformanceDto`, `WeakCourseDto`)
- Create: `backend/src/main/java/com/alps/academic/CourseController.java`
- Create: `backend/src/main/java/com/alps/academic/SemesterController.java`
- Create: `backend/src/main/java/com/alps/academic/AcademicRecordService.java`
- Create: `backend/src/main/java/com/alps/academic/AcademicRecordController.java`
- Create: `backend/src/main/java/com/alps/academic/StudentPerformanceService.java`
- Create: `backend/src/main/java/com/alps/lms/LearningActivity.java`
- Create: `backend/src/main/java/com/alps/lms/LearningActivityRepository.java`
- Create: `backend/src/main/java/com/alps/lms/dto/*` (`LearningActivityRequest`, `LearningActivityResponse`)
- Create: `backend/src/main/java/com/alps/lms/LearningActivityService.java`
- Create: `backend/src/main/java/com/alps/lms/LearningActivityController.java`
- Modify: `backend/src/main/java/com/alps/student/StudentController.java` (wire `GET /students/{id}/performance` and `GET /students/{id}/activities`)
- Test: `backend/src/test/java/com/alps/academic/AcademicAndLmsIntegrationTest.java`

**Interfaces:**
- Consumes: Task 3 `Student`, `StudentRepository`, `AccessControlService`, Task 2 `AuditService`.
- Produces:
  - `Course`, `Semester`, `AcademicRecord`, `AcademicRecordRepository`, `LearningActivity`, `LearningActivityRepository`.
  - `StudentPerformanceService.getStudentPerformance(Long studentId) -> StudentPerformanceResponse` (cumulative credit-weighted 4.0 GPA, per-semester GPA trend, average attendance/studyHours/assignmentCompletion, weak courses where `score < 6.50`, full course record list).
  - Endpoints: `/courses/**`, `/semesters/**`, `/academic-records/**`, `/learning-activities/**`, `GET /students/{id}/performance`, `GET /students/{id}/activities`.

- [ ] **Step 1: Implement `Course`, `Semester`, `AcademicRecord`, and `LearningActivity` entities & repositories**
  - Enforce Bean Validation annotations matching DB constraints (`score` 0..10, `gpa` 0..4, `attendanceRate` 0..100, `studyHours >= 0`, `assignmentCompletion` 0..100, LMS counts `>= 0`).
  - When `gpa` is omitted in `AcademicRecordRequest`, compute `score / 10.0 * 4.0` rounded to 2 decimal places (`HALF_UP`).

- [ ] **Step 2: Implement Controllers & Services with RBAC + Audit Logging**
  - `GET /courses`, `GET /semesters`: any authenticated user; `POST`/`PUT`: `ADMIN` only.
  - `GET /academic-records`, `GET /academic-records/{id}`, `GET /learning-activities`: `ADMIN` sees all; `STUDENT` restricted to own `studentId` (`403` if querying another); `ADVISOR` restricted to assigned students (`403` if querying unassigned). `POST`/`PUT`/`DELETE`: `ADMIN` only, writing `AuditLog` with old/new JSON snapshots.
  - Wire `GET /students/{id}/performance` and `GET /students/{id}/activities` in `StudentController` guarded by `AccessControlService.assertCanReadStudent(id)`.

- [ ] **Step 3: Write `AcademicAndLmsIntegrationTest` and verify**
  - Test creating courses, semesters, academic records, and LMS activities; verify duplicate `(student, course, semester)` returns `409 Conflict` and out-of-range `score=12` or `attendanceRate=150` returns `400 Bad Request` with `fieldErrors`.
  - Verify credit-weighted GPA computation and weak-course detection (`score < 6.5`) in `GET /students/{id}/performance`.
  - Verify RBAC: Student reads own records (`200`), cannot read peer's records (`403`), cannot POST record (`403`); Advisor reads assigned student (`200`), cannot read unassigned (`403`).
  - Verify `audit_logs` contains entries for academic record create/update/delete.
  - Run: `.\gradlew.bat test --tests com.alps.academic.AcademicAndLmsIntegrationTest --no-daemon`
  - Expected: PASS.

- [ ] **Step 4: Commit Task 4**

---

### Task 5: AI Service Client, Model Version Registry (`/model-versions`, `/ai/*`), & Predictions (`/predict`, `/classify`, `/cluster`)

**Files:**
- Create: `backend/src/main/java/com/alps/ai/AiServiceProperties.java`
- Create: `backend/src/main/java/com/alps/ai/dto/*` (`AiFeaturesDto`, `AiPredictRequest`, `AiPredictResult`, `AiClassifyResult`, `AiClusterResult`, `AiRecommendRequest`, `AiRecommendResult`, `AiHealthResponse`, `AiModelInfoResponse`)
- Create: `backend/src/main/java/com/alps/ai/AiServiceClient.java`
- Create: `backend/src/main/java/com/alps/ai/ModelVersion.java`
- Create: `backend/src/main/java/com/alps/ai/ModelVersionRepository.java`
- Create: `backend/src/main/java/com/alps/ai/ModelVersionService.java`
- Create: `backend/src/main/java/com/alps/ai/ModelVersionController.java`
- Create: `backend/src/main/java/com/alps/ai/AiProxyController.java`
- Create: `backend/src/main/java/com/alps/prediction/PredictionType.java`
- Create: `backend/src/main/java/com/alps/prediction/RiskLevel.java`
- Create: `backend/src/main/java/com/alps/prediction/Prediction.java`
- Create: `backend/src/main/java/com/alps/prediction/PredictionRepository.java`
- Create: `backend/src/main/java/com/alps/prediction/StudentFeatureAggregator.java`
- Create: `backend/src/main/java/com/alps/prediction/dto/*` (`PredictionRequest`, `PredictionResponse`)
- Create: `backend/src/main/java/com/alps/prediction/PredictionService.java`
- Create: `backend/src/main/java/com/alps/prediction/PredictionController.java`
- Modify: `backend/src/main/java/com/alps/student/StudentController.java` (wire `GET /students/{id}/predictions`)
- Test: `backend/src/test/java/com/alps/prediction/PredictionIntegrationTest.java`

**Interfaces:**
- Consumes: Task 1 `aiRestClient`, Task 3 `StudentRepository`, `AccessControlService`, Task 4 `AcademicRecordRepository`, `LearningActivityRepository`.
- Produces:
  - `AiServiceClient`: `checkHealth()`, `getModelInfo()`, `predict(Long studentId, AiFeaturesDto features)`, `classify(Long studentId, AiFeaturesDto features)`, `cluster(Long studentId, AiFeaturesDto features)`, `recommend(AiRecommendRequest req)`.
  - `StudentFeatureAggregator.aggregate(Long studentId) -> AiFeaturesDto` (current semester or latest semester with records; 30-day LMS sum defaulting to `0`; throws `BusinessValidationException` 422 if student has zero academic records).
  - `PredictionRepository`: `findFirstByStudentIdAndPredictionTypeOrderByPredictedAtDesc(Long studentId, PredictionType type)` and batch/list queries for dashboards.
  - Endpoints: `POST /api/v1/predict`, `POST /api/v1/classify`, `POST /api/v1/cluster`, `GET /api/v1/students/{id}/predictions`, `GET /api/v1/ai/health`, `GET /api/v1/ai/model-info`, `GET/POST/PATCH /api/v1/model-versions/**`.

- [ ] **Step 1: Implement `AiServiceClient` with dual camelCase/snake_case parsing and strict error mapping**
  - Outbound JSON uses snake_case (`student_id`, `features: { gpa, attendance_rate, study_hours, assignment_completion, lms_activity }`).
  - Parse responses via Jackson `JsonNode` supporting both SRS camelCase (`predictedClass`, `riskLevel`, `confidenceScore`, `modelVersion`, `explanations`) and `ai-service` snake_case (`prediction`/`class_label`, `risk_level`, `confidence`/`probability`, `model_version`, `cluster_id`, `cluster_label`, `recommended_courses`, `explanation`).
  - Map `HttpStatusCodeException` (`501`, `5xx`), `ResourceAccessException` (connection refused/timeout) to `AiServiceUnavailableException` (`503`). `checkHealth()` catches errors and returns `AiHealthResponse(status="DOWN", ...)`.

- [ ] **Step 2: Implement `ModelVersion` registry and `AiProxyController`**
  - `GET /model-versions` (authenticated), `POST /model-versions` & `PATCH /model-versions/{id}/activate` (`ADMIN` only, audit-logged).
  - `GET /ai/health` and `GET /ai/model-info` (authenticated).

- [ ] **Step 3: Implement `StudentFeatureAggregator`, `Prediction` entity/repo, `PredictionService`, and `PredictionController`**
  - Enforce: if caller is `STUDENT` and `request.features() != null`, throw `ForbiddenAccessException` (`403`).
  - Aggregate from DB when `features == null` (throws `422` if no academic records).
  - Resolve `modelVersionLabel`: use AI response's version if non-blank; else active `ModelVersion.version`; else `"unreported"`. Upsert/link `ModelVersion` when matched.
  - Persist `Prediction` with `predictionType` (`PREDICTION` / `CLASSIFICATION` / `CLUSTERING`), serialized input features & explanations JSON.
  - Wire `GET /students/{id}/predictions` (paginated, newest first) in `StudentController`.

- [ ] **Step 4: Write `PredictionIntegrationTest` (including Review Focus #2, #4, #5) and verify**
  - Bind `MockRestServiceServer` to `aiRestClient` (or configure `RestClient.Builder` test bean so `MockRestServiceServer` intercepts cleanly).
  - Test `POST /predict` with mocked `200` SRS camelCase response AND snake_case response -> returns SRS 9.5 JSON and persists `Prediction`.
  - Test `POST /classify` and `POST /cluster` persist rows with correct `predictionType` and fallback `modelVersionLabel` when omitted.
  - **Review Focus #2 (part 2):** `STUDENT` sending custom `features` to `POST /predict` -> `403`, zero rows persisted.
  - **Review Focus #4:** Run `POST /predict` (`riskLevel=HIGH`) then `POST /cluster` (`clusterId=2`) -> verify `findLatestByType(studentId, PREDICTION)` still returns `HIGH` and `findLatestByType(studentId, CLUSTERING)` returns cluster `2`.
  - **Review Focus #5 (part 1):** Mock `ai-service` returning `501 Not Implemented` -> `POST /predict` returns `503 Service Unavailable` and persists zero rows.
  - Test student with zero academic records calling `POST /predict` -> `422 Unprocessable Entity`.
  - Run: `.\gradlew.bat test --tests com.alps.prediction.PredictionIntegrationTest --no-daemon`
  - Expected: PASS.

- [ ] **Step 5: Commit Task 5**

---

### Task 6: Learning Paths & Learning Goals (`/learning-paths`, `/learning-goals`, AI `/recommend`)

**Files:**
- Create: `backend/src/main/java/com/alps/learningpath/PriorityLevel.java`
- Create: `backend/src/main/java/com/alps/learningpath/PathStatus.java`
- Create: `backend/src/main/java/com/alps/learningpath/GoalStatus.java`
- Create: `backend/src/main/java/com/alps/learningpath/LearningPath.java`
- Create: `backend/src/main/java/com/alps/learningpath/LearningGoal.java`
- Create: `backend/src/main/java/com/alps/learningpath/LearningPathRepository.java`
- Create: `backend/src/main/java/com/alps/learningpath/LearningGoalRepository.java`
- Create: `backend/src/main/java/com/alps/learningpath/dto/*` (`CreateLearningPathRequest`, `UpdateLearningPathRequest`, `CreateLearningGoalRequest`, `UpdateGoalStatusRequest`, `UpdatePathStatusRequest`, `LearningGoalResponse`, `LearningPathResponse`, `StudentLearningPathsResponse`)
- Create: `backend/src/main/java/com/alps/learningpath/LearningPathService.java`
- Create: `backend/src/main/java/com/alps/learningpath/LearningPathController.java`
- Modify: `backend/src/main/java/com/alps/security/AccessControlService.java` (add `assertCanUpdateGoal`)
- Modify: `backend/src/main/java/com/alps/student/StudentController.java` (wire `GET /students/{id}/learning-paths` and `POST /students/{id}/learning-paths` / `/recommend`)
- Test: `backend/src/test/java/com/alps/learningpath/LearningPathIntegrationTest.java`

**Interfaces:**
- Consumes: Task 3 `StudentRepository`, `AccessControlService`, Task 4 `StudentPerformanceService`, Task 5 `AiServiceClient`, `StudentFeatureAggregator`, `PredictionRepository`.
- Produces:
  - `LearningPath`, `LearningGoal`, `LearningPathRepository`, `LearningGoalRepository`.
  - `LearningPathService.getStudentLearningPaths(Long studentId) -> StudentLearningPathsResponse` (SRS 9.6 shape with `progressPercent` per path).
  - Endpoints: `GET /students/{id}/learning-paths`, `POST /students/{id}/learning-paths`, `POST /students/{id}/learning-paths/recommend`, `PUT /learning-paths/{pathId}`, `PATCH /learning-paths/{pathId}/status`, `POST /learning-paths/{pathId}/goals`, `PATCH /learning-goals/{goalId}/status`.

- [ ] **Step 1: Implement `LearningPath`, `LearningGoal` entities & repositories**
  - Match `V1__init_schema.sql` columns (`prediction_id`, `target_skill_or_course`, `recommended_activity`, `recommendation_reason`, `priority`, `start_date`, `end_date`, `status`; goal `due_date`, `completed_at`).
  - Helper calculation: `progressPercent = goals.isEmpty() ? 0.0 : (completedCount * 100.0 / goals.size())`.

- [ ] **Step 2: Implement `LearningPathService` & `LearningPathController`**
  - `recommendLearningPath(studentId)`: checks `assertCanReadStudent(studentId)`, aggregates features (422 if no academic records) + weak courses + latest `PREDICTION` (nullable), calls `aiServiceClient.recommend(...)` **before** modifying DB (so `503` leaves DB untouched!). Inside `@Transactional`, archives prior `ACTIVE` AI-generated paths (`prediction != null`) and saves newly recommended path(s) + goals (supporting both structured `learningPaths` and `{recommended_courses, explanation}` payloads).
  - `updateGoalStatus(goalId, status)`: checks `ADMIN` or owning `STUDENT` (`403` for other student or advisor). Updates `status` and `completedAt`; if all goals on the parent path are `COMPLETED`, sets parent path `status = COMPLETED`; if reopened from `COMPLETED`, sets parent path back to `ACTIVE`.

- [ ] **Step 3: Write `LearningPathIntegrationTest` (including Review Focus #2 & #5) and verify**
  - Test manual path + goal creation by ADMIN/assigned ADVISOR, rejected for STUDENT (`403`).
  - Test `GET /students/{id}/learning-paths` returns SRS 9.6 structure (`studentId`, `learningPaths[*].goals`).
  - Test `PATCH /learning-goals/{goalId}/status`: student marks all goals `COMPLETED` -> `progressPercent == 100.0` and parent path becomes `COMPLETED`; reopening one goal reverts parent to `ACTIVE`.
  - **Review Focus #2 (part 3):** Peer student calling `PATCH /learning-goals/{goalId}/status` -> `403`.
  - Test `POST /students/{id}/learning-paths/recommend` with mocked `ai-service` `{recommended_courses, explanation}` -> persists path + goals; calling it a second time archives the first AI path while leaving a manually created advisor path `ACTIVE`.
  - **Review Focus #5 (part 2):** Mock `ai-service /recommend` returning `501` -> returns `503` and does NOT archive existing active paths.
  - Run: `.\gradlew.bat test --tests com.alps.learningpath.LearningPathIntegrationTest --no-daemon`
  - Expected: PASS.

- [ ] **Step 4: Commit Task 6**

---

### Task 7: Dashboards (`/students/*/dashboard`, `/advisors/dashboard`, `/admin/dashboard`) & Enriched Student/Advisor Queries

**Files:**
- Create: `backend/src/main/java/com/alps/dashboard/dto/StudentDashboardResponse.java`
- Create: `backend/src/main/java/com/alps/dashboard/dto/AdvisorDashboardResponse.java`
- Create: `backend/src/main/java/com/alps/dashboard/dto/AdminDashboardResponse.java`
- Create: `backend/src/main/java/com/alps/dashboard/DashboardService.java`
- Create: `backend/src/main/java/com/alps/dashboard/DashboardController.java`
- Modify: `backend/src/main/java/com/alps/student/StudentService.java` (add `riskLevel` filter using latest `PREDICTION` per student)
- Modify: `backend/src/main/java/com/alps/advisor/AdvisorService.java` (enrich `GET /advisors/students` & `GET /advisors/students/{id}` with latest `PREDICTION`/`CLASSIFICATION`/`CLUSTERING`, performance summary, active paths, and `riskLevel`/`predictedClass` filters)
- Test: `backend/src/test/java/com/alps/dashboard/DashboardIntegrationTest.java`

**Interfaces:**
- Consumes: Task 3 `StudentService`, `AdvisorService`, `AccessControlService`, Task 4 `StudentPerformanceService`, `LearningActivityRepository`, Task 5 `PredictionRepository`, `ModelVersionRepository`, `AiServiceClient`, Task 6 `LearningPathService`.
- Produces:
  - `GET /api/v1/students/me/dashboard` & `GET /api/v1/students/{id}/dashboard`
  - `GET /api/v1/advisors/dashboard` (optional `?advisorId=` required for `ADMIN`)
  - `GET /api/v1/admin/dashboard` (`ADMIN` only)

- [ ] **Step 1: Implement `DashboardService` & `DashboardController`**
  - **Student Dashboard:** profile, current GPA, semester GPA trend, latest `PREDICTION` (`riskLevel`, `predictedClass`, `explanations`, `modelVersion`), latest `CLASSIFICATION`, latest `CLUSTERING`, weak courses, active learning paths & overall goal completion %, recent 10 LMS activities, recent 10 predictions.
  - **Advisor Dashboard:** total assigned students, `classificationDistribution` (`Map<String, Long>`), `riskDistribution` (`LOW`/`MEDIUM`/`HIGH` counts), `highRiskStudents` list, semester average GPA trend across assigned students. Resolves latest prediction **per `prediction_type`**.
  - **Admin Dashboard:** total users (broken down by role and status), total students, total advisors, total courses & academic records, active `ModelVersion` list, live `AiServiceClient.checkHealth()` result (`UP`/`DOWN`), backend status `UP`.

- [ ] **Step 2: Enrich `GET /students?riskLevel=` and `GET /advisors/students` / `GET /advisors/students/{id}`**
  - Ensure `riskLevel` and `predictedClass` filters inspect each student's latest `PREDICTION` (and `CLASSIFICATION`) so `/cluster` never hides high-risk students.

- [ ] **Step 3: Write `DashboardIntegrationTest` (including Review Focus #4 & #5) and verify**
  - Seed students (one HIGH risk + one LOW risk), courses, semesters, academic records, LMS activities, predictions (including a subsequent `CLUSTERING` row on the HIGH-risk student), and learning paths.
  - Verify `GET /students/me/dashboard` and `GET /students/{id}/dashboard` return accurate GPA, riskLevel (`HIGH`, not wiped by cluster), weak courses, goal progress %, and history.
  - Verify `GET /advisors/dashboard` returns exact counts (`totalAssignedStudents`, `riskDistribution`, `highRiskStudents`, semester trend); verify `400` if `ADMIN` omits `?advisorId=`; verify `403` if `STUDENT` calls it.
  - **Review Focus #5 (part 3):** With `ai-service` returning error/unreachable, verify `GET /admin/dashboard` still returns `200 OK` with `aiServiceStatus: "DOWN"` and accurate user/student/advisor/record counts.
  - Run: `.\gradlew.bat test --tests com.alps.dashboard.DashboardIntegrationTest --no-daemon`
  - Expected: PASS.

- [ ] **Step 4: Commit Task 7**

---

### Task 8: Targeted Unit Tests, Docs Alignment, & Full CI Verification

**Files:**
- Create: `backend/src/test/java/com/alps/prediction/StudentFeatureAggregatorTest.java`
- Create: `backend/src/test/java/com/alps/learningpath/LearningPathProgressUnitTest.java`
- Create: `backend/src/test/java/com/alps/security/AccessControlServiceTest.java`
- Modify: `docs/API_DOCUMENTATION.md`
- Modify: `docs/DATABASE_DESIGN.md`

**Interfaces:**
- Consumes: All modules from Tasks 1–7.
- Produces: Complete unit + integration test coverage and updated Backend API & DB docs matching SRS DoD (Section 22.2).

- [ ] **Step 1: Add pure Mockito unit tests for core domain logic**
  - `StudentFeatureAggregatorTest`: current semester preference vs fallback to latest semester, credit-weighted 4.0 GPA, 30-day LMS aggregation defaulting to `0`, empty records throwing `BusinessValidationException`.
  - `LearningPathProgressUnitTest`: 0 goals -> `0%`, partial completion -> exact percentage, 100% -> `COMPLETED`, reopen -> `ACTIVE`.
  - `AccessControlServiceTest`: role matrix edge cases (`ADMIN`, `STUDENT` own vs other, `ADVISOR` assigned vs unassigned, missing profile -> `404`).

- [ ] **Step 2: Update `docs/API_DOCUMENTATION.md` and `docs/DATABASE_DESIGN.md`**
  - Document all implemented `/api/v1/*` endpoints, roles, query parameters, and error codes.
  - Document all 15 Flyway-managed tables (`V1__init_schema.sql`, `V2__seed_roles.sql`) and constraints.

- [ ] **Step 3: Run full CI verification commands**
  - Run: `cd backend; .\gradlew.bat clean build --no-daemon`
  - Run: `cd backend; .\gradlew.bat test --no-daemon`
  - Expected: `BUILD SUCCESSFUL`, all unit and integration tests PASS with 0 failures and 0 errors.

- [ ] **Step 4: Commit Task 8**

