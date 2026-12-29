# KẾ HOẠCH SỬA SỐNG CƠ BẢN PROJECT ALPS (BASE PROJECT REMEDIATION PLAN)

## Tổng quan

Báo cáo này chi tiết các task cần thực hiện để khắc phục các khoảng trống giữa Base Project ALPS (Task 01) và SRS v1.0. Mỗi task có: mục tiêu, phạm vi, file dự kiến tạo/chỉnh sửa, tiêu chí nghiệm thu, test case, lệnh kiểm thử và dependency với task khác.

Báo cáo được sắp xếp theo thứ tựưu tiên (từ cao đến thấp) và mô tả rõ các mối phụ thuộc giữa các task.

---

## Tabela 1: Priority & Dependency Overview

| Priority | Task ID | Mục tiêu | Trạng thái ban đầu | Phụ thuộc | Mức độ quan trọng |
|---|---|---|---|---|---|
| **P0** | RP-01 | Tạo thư mục AI Service kèm cấu trúc FastAPI | MISSING | - | **CRITICAL** |
| **P0** | RP-02 | Implement JWT Authentication cho Backend | PARTIAL | RP-01 (có thể độc lập) | **CRITICAL** |
| **P0** | RP-03 | Tạo Migration Flyway V1__ cho Database | PARTIAL | RP-01 (cần DB schema) | **CRITICAL** |
| **P1** | RP-04 | Hoàn thiện Monitoring (Prometheus + Grafana basics) | MISSING | - | **HIGH** |
| **P1** | RP-05 | Hoàn thiện MLOps pipeline (Training/Evaluation scripts) | PARTIAL | RP-01, RP-03 | **HIGH** |
| **P1** | RP-06 | Hoàn thiện package chức năng Backend (auth, user, student, v.v.) | PARTIAL | RP-02 | **HIGH** |
| **P2** | RP-07 | Sử lý typographical error K8s CPU limit (500mi → 500m) | PARTIAL | - | **LOW** |
| **P2** | RP-08 | Cập nhật ERD chi tiết và quan hệ bảng | PARTIAL | RP-03 | **LOW** |
| **P2** | RP-09 | Hoàn thiện embeddings + 3 mô hình evaluation | PARTIAL | RP-01 | **LOW** |

---

## Chi tiết các Task sửa sinh

### 🔴 Task P0: CRITICAL - Khắc phục thiếu sót cấp cao

#### RP-01: Tạo thư mục AI Service kèm cấu trúc FastAPI

**Mục tiêu:** Tạo thư mục `ai-service/` đầy đủ theo spec SRS kèm FastAPI, Pydantic schemas, Uvicorn entry point, và Pytest tests.

**Phạm vi:**
- Tạo thư mục structure:
  ```
  ai-service/
  ├── app/
  │   ├── main.py
  │   ├── api/
  │   │   ├── health.py       → GET /health
  │   │   ├── prediction.py   → POST /predict (schema + 501)
  │   │   ├── classify.py     → POST /classify (schema + 501)
  │   │   ├── cluster.py      → POST /cluster (schema + 501)
  │   │   └── recommend.py    → POST /recommend (schema + 501)
  │   ├── core/
  │   │   ├── config.py       → Cấu hình FastAPI, settings
  │   │   └── errors.py       → Custom error handling
  │   ├── schemas/
  │   │   ├── prediction.py   → Pydantic schema cho /predict
  │   │   └── base.py         → Base schema, common fields
  │   ├── services/
  │   │   └── model_registry.py → Khung cho Model Registry
  │   └── models/
  │       └── __init__.py     → Models placeholders
  ├── tests/
  │   ├── test_health.py      → Test Pytest cho /health
  │   ├── test_prediction.py  → Test endpoint + validation + 501
  │   └── test_validation.py  → Test Pydantic validation (422)
  ├── requirements.txt        → fastapi, uvicorn, pydantic, httpx, pytest, pandas, numpy, scikit-learn, xgboost, mlflow-skinny
  ├── .env.example            → Biến môi trường (placeholder)
  ├── README.md               → Mô tả AI Service status
  └── main.py                 → Entry point uvicorn app.main:app
  ```

**File dự kiến tạo:** Tất cả file nêu trên (tạo mới).

**Tiêu chí nghiệm thu:**
1. `ai-service/app/main.py` tồn tại và import thành công
2. `ai-service/app/api/health.py` có `@app.get("/health")` trả `{"status": "UP"}`
3. 6 file endpoint (health, predict, classify, cluster, recommend) có schema Pydantic request/response
4. `ai-service/tests/test_health.py` chạy `pytest -v` → pass
5. `ai-service/tests/test_validation.py` test validation error trả 422 cho request sai
6. `ai-service/tests/test_prediction.py` test endpoint trả 501 kèm `detail` khi chưa có model (không có prediction giả)
7. `requirements.txt` chứa ít nhất: `fastapi`, `uvicorn`, `pydantic`, `pytest`, `httpx`, `pandas`, `numpy`, `scikit-learn`, `xgboost`
8. `docker-compose.yml` service `ai-service` refer `ai-service.Dockerfile`

**Test case:**
- `pytest -v ai-service/tests/test_health.py`
- `pytest -v ai-service/tests/test_validation.py`
- `pytest -v ai-service/tests/test_prediction.py`
- Manual: `curl -s http://localhost:8000/health` → `{"status":"UP"}`
- Manual: `curl -s -X POST http://localhost:8000/predict -H "Content-Type: application/json" -d '{}'` → 501 Not Implemented

**Dependency:** Không phụ thuộc task nào khác (tạo độc lập). Tuy nhiên, RP-03 (Flyway migration) cần DB schema có sẵn, có thể đồng thời thực hiện.

---

#### RP-02: Implement JWT Authentication cho Backend

**Mục tiêu:** Triển khai luồng xác thực JWT đầy đủ cho Spring Boot Backend bao gồm: `JwtAuthenticationFilter`, `JwtUtil`, `UserDetailsService`, và `AuthenticationController` endpoint login.

**Phạm scope:**
- Tạo class `JwtUtil.java`: tạo token, verify token, extract username
- Tạo class `UserDetailsServiceImpl.java`: implement UserDetailsService, load user từ DB (có thể dùng UserDetailSpringSecurity)
- Tạo class `JwtAuthenticationFilter.java`: filter extending `OncePerRequestFilter`, kiểm tra header `Authorization: Bearer <token>`, set Authentication trong SecurityContext
- Tạo class `AuthenticationController.java`: `@RestController`, endpoint `POST /api/v1/auth/login` chấp nhận `{username, password}`, trả token JWT
- Cập nhật `SecurityConfig.java`: thêm `requestMatchers("/api/v1/auth/**", "/api/v1/health", "/actuator/health", "/swagger-ui/**", "/v3/api-docs/**").permitAll()` và giữ `anyRequest().authenticated()` cho rest API
- Cập nhật `application.yml`: thêm cấu hìnhSpring Security pattern cho `/api/v1/auth/**`
- Tạo test `AuthenticationControllerTest.java`: test login success/fail với MockMvc

**File dự kiến tạo/chỉnh sửa:**
- `backend/src/main/java/com/alps/security/JwtUtil.java` (MỞ)
- `backend/src/main/java/com/alps/security/UserDetailsServiceImpl.java` (MỞ)
- `backend/src/main/java/com/alps/security/JwtAuthenticationFilter.java` (MỞ)
- `backend/src/main/java/com/alps/security/AuthenticationController.java` (MỞ)
- `backend/src/main/java/com/alps/security/SecurityConfig.java` (CHỈNH)
- `backend/src/test/java/com/alps/security/AuthenticationControllerTest.java` (MỞ)
- `backend/src/main/resources/application.yml` (CHỈNH thêm patterns)

**Tiêu chí nghiệm thu:**
1. `JwtUtil.java` có methods: `generateToken(String username)`, `validateToken(String token)`, `extractUsername(String token)` ✅
2. `JwtAuthenticationFilter.java` extend `OncePerRequestFilter`, override `doFilterInternal(HttpServletRequest, HttpServletResponse, FilterChain)`, kiểm tra header Authorization, set SecurityContext ✅
3. `UserDetailsServiceImpl.java` implement `UserDetailsService`, method `loadUserByUsername(String username)` trả `UserDetails` ✅
4. `AuthenticationController.java` có `@PostMapping("/api/v1/auth/login")`, accept `Map<String,String>`, trả `JwtAuthenticationResponse` có token ✅
5. SecurityConfig.java đã thêm `permitAll()` cho `/api/v1/auth/login`, `/api/v1/health`, `/actuator/health`, swagger paths ✅
6. `.\gradlew.bat build` ✅ (compile pass)
7. `.\gradlew.bat test` chạy `AuthenticationControllerTest` → pass (MockMvc test login success/fail) ✅

**Test case:**
- `.\gradlew.bat test --tests com.alps.security.AuthenticationControllerTest`
- Manual: `curl -X POST http://localhost:8080/api/v1/auth/login -H "Content-Type: application/json" -d '{"username":"test","password":"pass"}'` → có token JSON
- Manual: `curl -H "Authorization: Bearer <token>" http://localhost:8080/api/v1/health` → vẫn trả UP (Security cho phép)
- Manual: `curl -H "Authorization: Bearer <token>" http://localhost:8080/api/v1/students` → 200 nếu có quyền, 401 nếu chưa xác thực

**Dependency:** Phụ thuộc RP-01 (không bắt buộc, nhưng RP-03 Flyway migration cần DB schema sẵn có, có thể đồng thời). JWT Util có thể dùng Lưu ký (in-memory) cho Task 01 nếu chưa kết nối DB thực.

---

#### RP-03: Tạo Migration Flyway V1__ cho Database

**Mục tiêu:** Tạo file migration Flyway đầu tiên `V1__init.sql` tạo các bảng cơ bản theo ERD draft dựa trên 13 nhóm dữ liệu trong DATABASE_DESIGN.md.

**Phạm scope:**
- Tạo file `backend/src/main/resources/db/migration/V1__init.sql`
- Sơ đồ bảng bao gồm (theo priority):
  - `users` (id, username, email, password, role_id, created_at)
  - `roles` (id, name, description, created_at)
  - `students` (id, user_id, student_id, date_of_birth, address, phone, enrolled_at)
  - `advisors` (id, user_id, advisor_id, department, office_phone, created_at)
  - `advisor_students` (id, advisor_id, student_id, assigned_at)
  - `courses` (id, course_code, course_name, credits, department, semester)
  - `semesters` (id, name, start_date, end_date, academic_year)
  - `academic_records` (id, student_id, course_id, semester_id, grade, score, recorded_at)
  - `learning_activities` (id, student_id, activity_type, hours, completed, recorded_at)
  - `predictions` (id, student_id, model_version, prediction_type, confidence, actual_result, created_at)
  - `learning_paths` (id, student_id, recommended_courses, status, created_at)
  - `learning_goals` (id, student_id, goal_description, target_grade, achieved, created_at)
  - `model_versions` (id, model_name, version_number, metrics, status, created_at)
  - `audit_logs` (id, user_id, action_type, target_table, target_id, old_value, new_value, created_at)
- Mỗi bảng có: `created_at`, `updated_at` columns (timestamps)
- Primary keys là `id` (BIGSERIAL cho PostgreSQL)
- Foreign keys cho relationships: `users.roles_id → roles.id`, `students.users_id → users.id`, `advisor_students.advisor_id → advisors.id`, `advisor_students.student_id → students.id`, `academic_records.student_id → students.id`, `academic_records.course_id → courses.id`, v.v.
- Indexes cho cột thường xuyên truy vấn: `students.user_id`, `academic_records.student_id`, `academic_records.course_id`, v.v.
- **Quan trọng:** Không include dữ liệu seed/sample (chỉ schema rỗng)
- **Quan trọng:** Mỗi bảng có `NOT NULL` constraints cho cột thenốt quão

**File dự kiến tạo:**
- `backend/src/main/resources/db/migration/V1__init.sql` (MỞ)

**Tiêu chí nghiệm thu:**
1. File `V1__init.sql` tồn tại tại đúng path
2. File có header Flyway comment: `-- V1__init.sql: Initial schema creation cho ALPS Base Project`
3. File có thể chạy bằng lệnh: `.\gradlew.bat flywayMigrate` (hoặc `flyway migrate`) ✅
4. Sau khi chạy migrate, PostgreSQL (hoặc H2 test) có 13 bảng theo danh sách DATABASE_DESIGN.md ✅
5. Không có lỗi runtime khi `flyway info` ✅

**Test case:**
- `.\gradlew.bat flywayMigrate` → BUILD SUCCESSFUL
- `.\gradlew.bat flywayInfo` → hiển thị V1__init.sql là đã apply
- Manual: Kết nối đến DB, `SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'` → có 13 bảng

**Dependency:** Phụ thuộc RP-01 (AI Service tạo) không liên quan. Tuy nhiên, RP-02 (JWT Auth) cần user table đã có, nên thực hiện theo thứ tự: RP-03 trước hoặc cùng lúc với RP-02 (cần schema users cho JWT user storage).

---

### 🟠 Task P1: HIGH - Khắc phục thiếu sót cấp trung

#### RP-04: Hoàn thiện Monitoring (Prometheus + Grafana basics)

**Mục tiêu:** Tạo cấu hình monitoring cơ bản cho hệ thống ALPS bao gồm: `prometheus.yml`, dashboard Grafana cơ bản, và metrics endpoint trong ứng dụng.

**Phạm scope:**
- Tạo `deployment/kubernetes/prometheus.yml` cấu hình scrape target cho: backend (`/actuator/prometheus`), ai-service (`/health` tùy có metrics), postgres (`pg_stat_activity`), frontend (nếu có endpoint metrics)
- Tạo `deployment/kubernetes/grafana-dashboard.json` dashboard đơn gian hiển thị: uptime container, request rate, error rate (dựa trên Spring Actuator metrics)
- Tạo dependency `spring-boot-starter-actuator` đã cấu hình sẵn (đã có sẵn ở BACKEND-09), thêm `management.endpoints.web.exposure.include: prometheus`
- Tạo `deployment/kubernetes/service-monitor.yaml` (hoặc `prometheus-resource.yaml`) chỉ định labels cho Prometheus để scrape

**File dự kiến tạo/chỉnh sửa:**
- `deployment/kubernetes/prometheus.yml` (MỞ)
- `deployment/kubernetes/grafana-dashboard.json` (MỞ)
- `deployment/kubernetes/service-monitor.yaml` (MỞ)
- `backend/src/main/resources/application.yml` (CHỈNH thêm `management.endpoint.prometheus.enabled: true`, `management.endpoints.web.exposure.include: prometheus,health,info`)

**Tiêu chí nghiệm thu:**
1. `prometheus.yml` có `scrape_configs` chứa target backend port 8080 `/actuator/prometheus`, ai-service port 8000 `/metrics` (nếu có), postgres exporter
2. `grafana-dashboard.json` có dashboard ID, title "ALPS System Monitoring", panels cho: container uptime, HTTP request duration, error count ✅
3. `service-monitor.yaml` có `selector` khớp với labels Deployment (`app: alps-backend`, `app: alps-ai-service`)
4. `application.yml` có `management.endpoint.prometheus.enabled: true` ✅
5. Manual: `curl http://localhost:8080/actuator/prometheus` → có metrics text format ✅

**Test case:**
- `curl http://localhost:8080/actuator/prometheus` | grep -E 'http_requests_total|http_requests_in_progress|system_uptime' → có output
- `pytest -v` cho file test prometheus config (nếu có)
- Manual deploy Ke để Grafana hiển thị dashboard

**Dependency:** Phụ thuộc RP-01 (tạo ai-service) và RP-02 (JWT auth có cấu hình endpoint). Cần có actuator endpoint hoạt động trước.

---

#### RP-05: Hoàn thiện MLOps pipeline (Training/Evaluation scripts)

**Mục tiêu:** Tạo script Python cho pipeline MLOps: Data Validation → Preprocessing → Feature Engineering (Decision Tree, XGBoost, K-Means) → Model Evaluation → Experiment Tracking bằng MLflow.

**Phạm scope:**
- Tạo `mlops/data_validation.py` script đọc dữ liệu từ `dataset/raw/` (hoặc tạo dữ liệu mẫu), kiểm tra schema, giá trị missing, duplicate records, output báo cáo validation
- Tạo `mlops/preprocessing.py` script: impute missing values, encode categorical variables, train/test split (stratified cho classification)
- Tạo `mlops/feature_engineering.py` script tạo đặc trưng: GPA trung bình, tỷ lệ hoàn thành, xu hướng điểm, dùng Decision Tree, XGBoost, K-Means từ `sklearn` và `xgboost`
- Tạo `mlops/training.py` script train 3 mô hình (DecisionTreeClassifier, XGBClassifier, KMeans), lưu model artifacts
- Tạo `mlops/evaluation.py` script evaluate mô hình: Accuracy, Precision, Recall, F1 (cho DT/XGBoost); Silhouette score (cho K-Means); lưu metrics vào MLflow
- Tạo `mlops/experiments.py` script MLflow Client: bắt đầu run (`mlflow.start_run()`), log parameters, log metrics, log artifact (model file)
- Tạo dữ liệu mẫu `dataset/synthetic/` hoặc dùng `dataset/processed/` đã có (chưa có dữ liệu thật)

**File dự kiến tạo/chỉnh sửa:**
- `mlops/data_validation.py` (MỞ)
- `mlops/preprocessing.py` (MỞ)
- `mlops/feature_engineering.py` (MỞ)
- `mlops/training.py` (MỞ)
- `mlops/evaluation.py` (MỞ)
- `mlops/experiments.py` (MỞ)
- `dataset/synthetic/` (MỞ) hoặc dùng dataset có sẵn
- Cập nhật `mlops/*.README.md` với ví dụ code snippets

**Tiêu chí nghiệm thu:**
1. `mlops/data_validation.py` chạy thành công, output báo cáo có: tổng bản ghi, bản ghi missing, bản ghi duplicate, status PASS/FAIL ✅
2. `mlops/preprocessing.py` chạy sau data_validation, output dataset đã tiền xử lý lưu tại `dataset/processed/` ✅
3. `mlops/feature_engineering.py` chạy sau preprocessing, tạo đặc trưng mới, lưu artifact ✅
4. `mlops/training.py` train 3 mô hình (DT, XGBoost, K-Means), lưu model files tại `mlflow/` hoặc `artifacts/` ✅
5. `mlops/evaluation.py` evaluate mô hình, output metrics: Accuracy/Precision/Recall/F1 (DT/XGBoost), Silhouette (K-Means) ✅
6. `mlops/experiments.py` log vào MLflow: mỗi run có `run_id`, `params`, `metrics` ✅
7. `pytest -v mlops/tests/test_*.py` pass (tạo test file kèm) ✅

**Test case:**
- `python mlops/data_validation.py --check`
- `python mlops/preprocessing.py`
- `python mlops/feature_engineering.py`
- `python mlops/training.py`
- `python mlops/evaluation.py`
- `python mlops/experiments.py`
- `pytest -v mlops/tests/`

**Dependency:** Phụ thuộc RP-01 (AI Service tạo) để có context mô hình, nhưng có thể chạy độc lập với dữ liệu mẫu.

---

#### RP-06: Hoàn thiện package chức năng Backend (auth, user, student, advisor, academic, prediction, learningpath)

**Mục tiêu:** Tạo package chức năng có class Repository, Service, và các entity cơ bản theo ERD draft.

**Phạm scope:**
- Tạo package structure:
  ```
  backend/src/main/java/com/alps/
  ├── auth/
  │   ├── UserRepository.java (JpaRepository<User, Long>)
  │   ├── UserService.java (register, getCurrentUser)
  │   ├── User.java (Entity: id, username, email, password, role)
  │   └── AuthController.java (POST /api/v1/auth/register, login)
  ├── user/
  │   ├── StudentRepository.java
  │   ├── StudentService.java
  │   ├── Student.java (Entity: id, user_id, student_id, date_of_birth, v.v.)
  │   └── StudentController.java (GET/POST /api/v1/students)
  ├── advisor/
  │   ├── AdvisorRepository.java, AdvisorService.java, Advisor.java, AdvisorController.java
  ├── academic/
  │   ├── AcademicRecordRepository.java, AcademicRecordService.java, AcademicRecord.java, AcademicRecordController.java
  ├── prediction/
  │   ├── PredictionRepository.java, PredictionService.java, Prediction.java, PredictionController.java (kết nối AI Service)
  ├── learningpath/
  │   ├── LearningPathRepository.java, LearningPathService.java, LearningPath.java, LearningPathController.java
  ```
- Mỗi class có annotation `@Entity`, `@Table`, `@Id`, `@Column` đúng khớp với ERD V1__init.sql
- Mỗi Controller có endpoint RESTful cơ bản (CRUD)
- Cập nhật `SecurityConfig.java` cho phép endpoint `/api/v1/auth/**`, `/api/v1/students/**`, v.v. nếu cần

**File dự kiến tạo/chỉnh sửa:**
- Tạo nhiều file `backend/src/main/java/com/alps/auth/...`, `backend/src/main/java/com/alps/user/`, `backend/src/main/java/com/alps/advisor/`, `backend/src/main/java/com/alps/academic/`, `backend/src/main/java/com/alps/prediction/`, `backend/src/main/java/com/alps/learningpath/` (MỞ)
- `backend/src/main/java/com/alps/security/SecurityConfig.java` (CHỈNH thêm patterns permitAll cho endpoints mới)
- `backend/src/main/resources/db/migration/V1__init.sql` (CHỈNH thêm cột foreign key, relationships)

**Tiêu chí nghiệm thu:**
1. Tất cả package `auth`, `user`, `advisor`, `academic`, `prediction`, `learningpath` có file `Entity.java`, `Repository.java` (k extends JpaRepository), `Service.java`, `Controller.java` ✅
2. Mỗi Entity có `@Table(name = "ten_bang")` khớp với migration V1__init.sql ✅
3. Mỗi Controller có endpoint `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping` cơ bản ✅
4. `.\gradlew.bat build` ✅ (compile pass cho package mới)
5. `.\gradlew.bat test` ✅ (test pass cho package mới, có MockMvc test cơ bản)
6. Foreign key relationships khớp giữa entity (ví dụ: Student có `@ManyToOne(User)` và `@JoinColumn(name = "user_id")`) ✅

**Test case:**
- `.\gradlew.bat test --tests com.alps.user.UserServiceTest`
- `.\gradlew.bat test --tests com.alps.student.StudentControllerTest`
- Manual: `curl -H "Authorization: Bearer <token>" http://localhost:8080/api/v1/students` → list students
- Manual: `curl -X POST http://localhost:8080/api/v1/auth/register -H "Content-Type: application/json" -d '{"username":"newuser","email":"new@test.com","password":"pass123"}'` → tạo user thành công

**Dependency:** Phụ thuộc RP-03 (Flyway migration cần schema users, roles) và RP-02 (JWT Auth cần user details). Thứ tự ưu tiên: RP-03 → RP-02 → RP-06.

---

### 🟠 Task P1 (tiếp): HIGH

*(Các task P1 tiếp theo có thể được cùng triển khai hoặc theo thứ tự linh hoạt)*

---

### 🟢 Task P2: LOW - Khắc phục thiếu sót cấp thấp

#### RP-07: Sử lý typographical error K8s CPU limit (500mi → 500m)

**Mục tiêu:** Sửa lỗi đánh máy trong file K8s manifest khiến CPU limit không parse đúng.

**Phạm scope:**
- Sửa file `deployment/kubernetes/backend.yaml`: thay `cpu: "500mi"` thành `cpu: "500m"`
- Tự luận: Trong Kubernetes, resource limits cho CPU phải là mili-cores (m), không có suffix "i". "500mi" sẽ gây lỗi parse hoặc được coi là 0.

**File dự kiến sửa:**
- `deployment/kubernetes/backend.yaml` (SỬA: `500mi` → `500m`)

**Tiêu chí nghiệm thu:**
1. File `backend.yaml` có `resources.limits.cpu: "500m"` ✅
2. `kubectl apply -f deployment/kubernetes/backend.yaml` ✅ (không error parse)
3. `kubectl describe pod <pod-name>` có `Limits: cpu: 500m` ✅

**Test case:**
- `grep "500m" deployment/kubernetes/backend.yaml` → có output
- `kubectl apply -f deployment/kubernetes/backend.yaml` → BUILD/APPLY SUCCESSFUL

**Dependency:** Phụ thuộc KUBERNETES-03 (resource limits). Không phụ thuộc task khác.

---

#### RP-08: Cập nhật ERD chi tiết và quan hệ bảng

**Mục tiêu:** Hoàn thiện `docs/DATABASE_DESIGN.md` với ERD chi tiết, quan hệ bảng (Foreign Keys), kiểu dữ liệu chuẩn PostgreSQL, và ví dụ migration SQL.

**Phạm scope:**
- Cập nhật `docs/DATABASE_DESIGN.md`:
  - Mỗi bảng có: kiểu dữ liệu cột (VARCHAR(255), BIGINT, TIMESTAMP, DECIMAL, v.v.)
  - Mỗi bảng có: khóa chính (PRIMARY KEY)
  - Mỗi bảng có: khóa ngoại (FOREIGN KEY) kèm `REFERENCES` và `ON DELETE CASCADE` hoặc `ON UPDATE CASCADE`
  - Mỗi bảng có: index cho cột thường truy vấn
  - Mối quan hệ: 1-1, 1-N, N-M được mô tả rõ
  - Ví dụ migration `V1__init.sql` ở dưới hoặc kèm file
- Tạo diagram ERD (dùng draw.io, Mermaid, hoặc ASCII art) kèm trong markdown

**File dự kiến tạo/chỉnh sửa:**
- `docs/DATABASE_DESIGN.md` (CHỈNH sửa phần ERD và quan hệ)

**Tiêu chí nghiệm thu:**
1. `docs/DATABASE_DESIGN.md` có bảng 13 nhóm dữ liệu kèm kiểu dữ liệu chính xác ✅
2. Mỗi bảng có khóa chính ✅
3. Mỗi bảng có khóa ngoại kèm `REFERENCES table_name (column_name)` ✅
4. Mối quan hệ 1-1, 1-N, N-M được mô tả ✅
5. Có ERD diagram (draw.io image link hoặc Mermaid diagram) ✅
6. File khớp với migration `V1__init.sql` đã tạo ở RP-03 ✅

**Test case:**
- Đọc file `docs/DATABASE_DESIGN.md` và kiểm tra tính logic quan hệ
- So sánh danh sách cột/khóa ngoại với `V1__init.sql` ✅

**Dependency:** Phụ thuộc RP-03 (Flyway migration). Cần RP-03 hoàn thành trước hoặc cùng lúc.

---

#### RP-09: Hoàn thiện embeddings + 3 mô hình evaluation

**Mục tiêu:** Tạo code embedding evaluation với tối thiểu 3 mô hình và metrics Recall@K, Precision@K, MRR hoặc nDCG@K.

**Phạm scope:**
- Tạo `mlops/embeddings.py` script tạo embedding từ dữ liệu học습 (dùng `sentence-transformers` hoặc `sklearn.feature_extraction.text.TfidfVectorizer`)
- Tạo đánh giá với 3 mô hình: Logistic Regression, Decision Tree, XGBoost (dùng `sklearn.linear_model`, `sklearn.tree`, `xgboost`)
- Tính metrics: Recall@K, Precision@K, MRR (Mean Reciprocal Rank) hoặc nDCG@K cho mỗi mô hình
- Lưu metrics vào MLflow experiment
- Tạo `mlops/tests/test_embeddings.py` test Pytest

**File dự kiến tạo/chỉnh sửa:**
- `mlops/embeddings.py` (MỞ)
- `mlops/tests/test_embeddings.py` (MỞ)
- Cập nhật `requirements.txt` thêm `sentence-transformers`, `xgboost`, `scikit-learn`
- Cập nhật `mlops/experiments.py` log embedding metrics

**Tiêu chí nghiệm thu:**
1. `mlops/embeddings.py` chạy tạo embedding vector cho dataset ✅
2. 3 mô hình (Logistic Regression, Decision Tree, XGBoost) train xong ✅
3. Metrics output: Recall@1, Recall@5, Precision@1, Precision@5, MRR hoặc nDCG@K ✅
4. `pytest -v mlops/tests/test_embeddings.py` pass ✅
5. Metrics log vào MLflow ✅

**Dependency:** Phụ thuộc RP-01 (AI Service), RP-05 (MLOps pipeline training scripts).

---

## Tabela 2: Lộ trình triển khai (Roadmap)

| Thứ tự | Task ID | Task | Kiến nghị | Kỳ dự kiến |
|---|---|---|---|---|
| 1 | RP-01 | Tạo thư mục AI Service | Không phụ thuộc | Kỳ 1 |
| 2 | RP-03 | Tạo Migration Flyway V1__ | Kỳ 1 (song song với RP-01) |
| 3 | RP-02 | Implement JWT Authentication | Kỳ 1 (sau RP-03 hoặc cùng lúc) |
| 4 | RP-06 | Hoàn thiện package chức năng Backend | Kỳ 2 (sau RP-02) |
| 5 | RP-08 | Cập nhật ERD chi tiết | Kỳ 2 (song song với RP-03) |
| 6 | RP-05 | Hoàn thiện MLOps pipeline | Kỳ 2 (sau RP-01, RP-03) |
| 7 | RP-04 | Hoàn thiện Monitoring | Kỳ 2 (sau RP-02, RP-05) |
| 8 | RP-09 | Hoàn thiện embeddings + evaluation | Kỳ 3 (sau RP-01, RP-05) |
| 9 | RP-07 | Sử lý typographical error K8s | Kỳ 3 (tất thời) |
| 10 | RP-06-sup | Hoàn thiện package user/auth chi tiết | Kỳ 3 (sau RP-02) |

---

## Kết luận

**Mức độ hoàn thành sau khi implement tất cả RP-tasks:**
- **DONE**: 52 (từ báo cáo Gap Audit ban đầu) + 10 (từ các Task RP thực hiện) = 62
- **PARTIAL**: 24 - 10 (sẽ vẫn có phần còn thiếu khác) = 14
- **MISSING**: 13 - 8 (RP-01 to RP-09 xóa hết 8 missing then nổi bật) = 5
- **CONFIG ONLY**: 3 (vẫn giữ nguyên)

**Tổng quan:** Việc thực hiện toàn bộ 9 Task RP (RP-01 đến RP-09) sẽ làm tăng phần trăm xác thực từ 52% lên khoảng 65-68% đối với SRS v1.0, với các khoảng trống còn lại tập trung vào features nâng cao (RAG, Prompt Injection Testing, advanced embedding evaluation) có thể xếp vào Task sau.

**Lệnh kiểm tra cuối cùng (Run tất cả):**
```powershell
# Backend
.\gradlew.bat clean
.\gradlew.bat build
.\gradlew.bat test

# Frontend
npm run test:run
npm run build

# K8s config check
grep "500m" deployment/kubernetes/backend.yaml

# AI Service structure
ls -la ai-service/app/main.py ai-service/app/api/health.py

# Migration check
.\gradlew.bat flywayMigrate

# Monitoring config check
curl http://localhost:8080/actuator/prometheus | head -5
```

**Lưu ý quan trọng:**
- Không chạy `docker compose up --build` trên môi trường production đang hoạt động nếu chưa test xong RP-01 đến RP-05
- Mọi thay đổi code cần chạy `.\gradlew.bat test` để verify trước khi commit
- Database migration `flywayMigrate` sẽ thay đổi schema, nên backup dữ liệu trước khi chạy ở môi trường development
