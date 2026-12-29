# Kế hoạch Triển khai Base Project ALPS (Task 01)

> **For agentic workers:** REQUIRED SUB-SKILL: Sử dụng `executing-plans` để triển khai từng tác vụ. Các bước đánh dấu `- [ ]` dùng để theo dõi tiến độ.

**Mục tiêu:** Khởi tạo bộ khung dự án ALPS chạy được, build được, kiểm thử được cho Frontend, Backend, AI Service, MLOps, Docker, CI và Kubernetes ở mức Base Project.

**Kiến trúc:** Tách biệt 3 thành phần ứng dụng (React/Vite/TS, Spring Boot/Java 21/Gradle, FastAPI/Python) cộng PostgreSQL, MLflow; giao tiếp qua HTTP REST; cấu hình bằng biến môi trường; chưa triển khai nghiệp vụ, ERD hay mô hình AI.

**Tech Stack:** React 18 + Vite + TypeScript + React Router + Axios + Tailwind CSS + Vitest + React Testing Library; Java 21 + Spring Boot 3.5.x + Gradle Kotlin DSL + Gradle Wrapper 8.14.3 + PostgreSQL + Flyway + Spring Security + JWT + Springdoc OpenAPI + Actuator + JUnit 5 + Mockito; Python 3.11 + FastAPI + Pydantic + Uvicorn + Pandas + NumPy + Scikit-learn + XGBoost + Pytest + MLflow Client; Docker, Docker Compose, GitHub Actions, Kubernetes.

**Đặc tả tham chiếu:** `SRS_Dự án_ALPS .docx` (mục 22.3 Documentation Structure), Task 01 trong yêu cầu bàn giao.

## Ràng buộc toàn dự án

- Không dùng Maven cho Backend; không có `pom.xml`; mọi lệnh Backend dùng `.\gradlew.bat ...` (Windows) hoặc `./gradlew ...` (Linux/macOS).
- Không hardcode API key, mật khẩu, JWT secret; mọi giá trị nhạy cảm nằm trong `.env.example` dưới dạng placeholder.
- Không tạo dữ liệu giả, kết quả dự đoán giả hoặc mô hình AI giả; endpoint AI chưa có model trả `501 Not Implemented`.
- Không chốt ERD/migration nghiệp vụ khi chưa đối chiếu ERD được thống nhất; Flyway chỉ có migration khung tối thiểu (nếu có) không tạo bảng nghiệp vụ.
- Mọi tài liệu, báo cáo viết bằng tiếng Việt; giữ nguyên tên kỹ thuật, endpoint, đường dẫn, câu lệnh và thông báo lỗi.
- Không tạo file rỗng chỉ để làm đẹp cấu trúc; mỗi file phải có nội dung hoặc ngữ cảnh thực tế (ví dụ `.gitkeep` chỉ dùng khi bắt buộc giữ thư mục trống cho pipeline/dataset và có README giải thích).
- Không tự ý commit, push hoặc deploy.

## Trọng tâm rà soát (Review Focus)

- Thiếu cấu hình môi trường (`DATABASE_URL`, `JWT_SECRET`, `VITE_API_BASE_URL`) → ứng dụng phải báo lỗi rõ ràng, không khởi tạo secret mặc định trong production.
- Endpoint AI chưa có model → trả `501` kèm thông báo tiếng Việt/Anh chuẩn, không trả số liệu giả.
- Backend khởi chạy khi chưa có PostgreSQL → health endpoint vẫn phản hồi `UP` cho liveness/readiness của ứng dụng, không phụ thuộc DB; cấu hình DB được kiểm tra khi có biến môi trường.
- Docker Compose khởi chạy sai thứ tự → `depends_on` có `condition: service_healthy` và health check thực tế cho postgres, backend, ai-service.
- CI chạy Gradle Wrapper (không phải `gradle`/`mvn`) và fail khi test fail.

---

### Tác vụ 1: Cấu trúc_root & tài liệu khung

**Files:**
- Tạo: `.gitignore`, `.env.example`, `README.md`, `docs/SRS.md`, `docs/SYSTEM_ARCHITECTURE.md`, `docs/DATABASE_DESIGN.md`, `docs/API_DOCUMENTATION.md`, `docs/TEST_PLAN.md`, `docs/PROJECT_SETUP.md`, `docs/USER_GUIDE.md`, `docs/BASE_PROJECT_REPORT.md`, `dataset/README.md`
- Tạo thư mục có nội dung giải thích: `dataset/raw/README.md`, `dataset/processed/README.md`, các thư mục `mlops/*` có `README.md` riêng mô tả trách nhiệm + vị trí thuật toán.

- [ ] **Bước 1:** Tạo `.gitignore` (loại trừ `node_modules`, `dist`, `.gradle`, `build`, `__pycache__`, `.venv`, `.env`, artifacts MLflow/dataset nhạy cảm) và `.env.example` với placeholder không chứa credential thật.
- [ ] **Bước 2:** Viết các tài liệu tiếng Việt phản ánh đúng trạng thái Base Project (chưa có nghiệp vụ/ERD/model); `docs/SRS.md` là bản tóm tắt tham chiếu tới file SRS gốc `SRS_Dự án_ALPS .docx`, không chép sai nội dung.
- [ ] **Bước 3:** Kiểm tra cấu trúc bằng `Get-ChildItem`, đảm bảo khớp mục 4 Task 01.

### Tác vụ 2: Frontend (React + Vite + TypeScript)

**Files:**
- `frontend/package.json`, `frontend/vite.config.ts`, `frontend/tsconfig.json`, `frontend/tsconfig.node.json`, `frontend/index.html`, `frontend/tailwind.config.js`, `frontend/postcss.config.js`, `frontend/.env.example`, `frontend/README.md`, `frontend/Dockerfile`
- `frontend/src/main.tsx`, `frontend/src/App.tsx`, `frontend/src/index.css`
- `frontend/src/components/StatusCard.tsx`, `frontend/src/layouts/MainLayout.tsx`, `frontend/src/pages/SystemCheckPage.tsx`, `frontend/src/pages/NotFoundPage.tsx`
- `frontend/src/hooks/useSystemHealth.ts`, `frontend/src/services/apiClient.ts`, `frontend/src/services/healthService.ts`, `frontend/src/types/health.ts`, `frontend/src/utils/env.ts`
- Test: `frontend/src/services/apiClient.test.ts`, `frontend/src/components/StatusCard.test.tsx`, `frontend/src/App.test.tsx`

- [ ] **Bước 1:** Khởi tạo `package.json` với React 18, React Router 6, Axios, Vite 5/6, TypeScript, Tailwind CSS 3, Vitest, @testing-library/react, @testing-library/jest-dom, jsdom.
- [ ] **Bước 2:** Cấu hình Vite, TypeScript, Tailwind, Vitest (`environment: 'jsdom'`, `setupFiles`).
- [ ] **Bước 3:** Cài đặt bằng `npm install`; cấu hình Axios baseURL từ `VITE_API_BASE_URL` (mặc định `/api/v1` cho dev proxy), có interceptor xử lý lỗi.
- [ ] **Bước 4:** Cài Router với `/` → trang kiểm tra kết nối hệ thống (gọi Backend `GET /api/v1/health` và AI Service `GET /health` qua cấu hình `VITE_AI_SERVICE_URL`), `/404`, fallback `*`.
- [ ] **Bước 5:** Viết test cho Axios config, StatusCard và App/Router; chạy `npm test -- --run` và `npm run build`, `npm run dev` (kiểm tra khởi chạy).

### Tác vụ 3: Backend (Java 21 + Spring Boot + Gradle Wrapper)

**Files:**
- `backend/settings.gradle.kts`, `backend/build.gradle.kts`, `backend/gradlew`, `backend/gradlew.bat`, `backend/gradle/wrapper/gradle-wrapper.jar`, `backend/gradle/wrapper/gradle-wrapper.properties`, `backend/README.md`, `backend/Dockerfile`
- `backend/src/main/java/com/alps/AlpsApplication.java`
- `backend/src/main/java/com/alps/common/ApiResponse.java`, `GlobalExceptionHandler.java`
- `backend/src/main/java/com/alps/config/OpenApiConfig.java`, `WebConfig.java`
- `backend/src/main/java/com/alps/security/SecurityConfig.java`, `JwtProperties.java`
- `backend/src/main/java/com/alps/health/HealthController.java`
- Packages khung có `package-info.java` mô tả trách nhiệm (không tạo file rỗng): `auth`, `user`, `student`, `advisor`, `academic`, `prediction`, `learningpath`.
- `backend/src/main/resources/application.yml`, `backend/src/main/resources/db/migration/README.md`
- Test: `backend/src/test/java/com/alps/health/HealthControllerTest.java` (unit/MockMvc standalone), `backend/src/test/java/com/alps/AlpsApplicationIntegrationTest.java` (`@SpringBootTest` + `@AutoConfigureMockMvc`), `backend/src/test/resources/application-test.yml`.

- [ ] **Bước 1:** Tạo `settings.gradle.kts`, `build.gradle.kts` (Java 21 toolchain, plugin Spring Boot 3.5.x, dependency-management, dependencies: web, security, data-jpa, validation, actuator, springdoc-openapi-starter-webmvc-ui 2.8.x, postgresql, flyway-core + flyway-database-postgresql, jjwt 0.12.x, lombok, test starter, spring-security-test, mockito, h2 cho test isolation) và sinh Gradle Wrapper 8.14.3 bằng Gradle đã cài sẵn trong cache máy (`~/.gradle/wrapper/dists/gradle-8.14.3-bin/.../bin/gradle.bat wrapper --gradle-version 8.14.3`), xác nhận không có `pom.xml`.
- [ ] **Bước 2:** Viết `HealthController` trả `GET /api/v1/health` với cấu trúc `{ "status": "UP", "service": "alps-backend" }` (không hardcode thông tin nhạy cảm), cấu hình Security cho phép `/api/v1/health`, `/actuator/health`, `/swagger-ui/**`, `/v3/api-docs/**`; các request khác yêu cầu xác thực (không triển khai JWT filter nghiệp vụ).
- [ ] **Bước 3:** Cấu hình `application.yml` dùng `${DATABASE_URL}`, `${DATABASE_USERNAME}`, `${DATABASE_PASSWORD}`, `${JWT_SECRET}`, `${JWT_EXPIRATION_MS}`; Flyway bật khi có cấu hình DB, `ddl-auto: validate`; không tạo migration nghiệp vụ.
- [ ] **Bước 4:** Viết unit test + integration test cho `GET /api/v1/health`; chạy bắt buộc `.\gradlew.bat clean`, `.\gradlew.bat test`, `.\gradlew.bat build` và ghi log thực tế.

### Tác vụ 4: AI Service (Python FastAPI)

**Files:**
- `ai-service/app/main.py`, `ai-service/app/api/health.py`, `ai-service/app/api/prediction.py`, `ai-service/app/core/config.py`, `ai-service/app/core/errors.py`, `ai-service/app/schemas/prediction.py`, `ai-service/app/services/model_registry.py`, `ai-service/app/models/__init__.py`
- `ai-service/requirements.txt`, `ai-service/.env.example`, `ai-service/README.md`, `ai-service/Dockerfile`, `ai-service/pytest.ini`
- Test: `ai-service/tests/test_health.py`, `ai-service/tests/test_prediction.py`, `ai-service/tests/test_validation.py`

- [ ] **Bước 1:** Cài dependencies Python cần thiết cho kiểm thử (fastapi, uvicorn, pydantic, httpx, pytest; requirements.txt liệt kê đầy đủ theo Task 01 gồm pandas, numpy, scikit-learn, xgboost, mlflow-skinny).
- [ ] **Bước 2:** Định nghĩa Pydantic schema request/response cho `/predict`, `/classify`, `/cluster`, `/recommend`, `/model/info`; validation chặt chẽ (không chấp nhận trường trống/sai kiểu).
- [ ] **Bước 3:** `GET /health` trả trạng thái service thật; 4 endpoint AI trả HTTP `501 Not Implemented` kèm `detail` rõ ràng; `GET /model/info` trả `{"status": "not_loaded", "model": null, "message": "..."}` — không trả dự đoán giả.
- [ ] **Bước 4:** Chạy `pytest -v`, kiểm tra khởi chạy `uvicorn app.main:app` (hoặc TestClient) và ghi kết quả.

### Tác vụ 5: MLOps, Docker, CI, Kubernetes

**Files:**
- `mlops/data_validation/README.md`, `mlops/preprocessing/README.md`, `mlops/feature_engineering/README.md`, `mlops/training/README.md`, `mlops/evaluation/README.md`, `mlops/experiments/README.md`, `mlops/mlflow/README.md` (mô tả pipeline, vị trí Decision Tree / XGBoost / K-Means, ngưỡng đánh giá và rule không tự động promote model)
- `deployment/docker/frontend.Dockerfile`, `deployment/docker/backend.Dockerfile`, `deployment/docker/ai-service.Dockerfile` (hoặc Dockerfile tại mỗi service + bản tham chiếu trong deployment/docker/README.md — chọn một cách nhất quán, không trùng lặp vô nghĩa)
- `docker-compose.yml`, `.env.example` (root)
- `.github/workflows/frontend-ci.yml`, `backend-ci.yml`, `ai-service-ci.yml`
- `deployment/kubernetes/*.yaml`: configmap, secret template, frontend, backend, ai-service, services, ingress, hpa, postgres-statefulset (hoặc README phương án external managed PostgreSQL)

- [ ] **Bước 1:** Viết tài liệu MLOps với quy trình Validation → Preprocessing → Feature Engineering → Training (DT/XGBoost/K-Means) → Evaluation → Experiment Tracking → MLflow Registry; nêu rõ chưa huấn luyện và không auto-promote khi chưa đạt tiêu chí.
- [ ] **Bước 2:** Viết 3 Dockerfile đa giai đoạn (frontend build + nginx, backend Gradle Wrapper build + JRE 21, ai-service Python 3.11) và `docker-compose.yml` có health check, volume, env vars, `depends_on: condition: service_healthy`.
- [ ] **Bước 3:** Viết 3 workflow GitHub Actions: cài deps, test, build; backend dùng `./gradlew`.
- [ ] **Bước 4:** Viết manifest Kubernetes với readiness/liveness probe, requests/limits, HPA, Ingress, ConfigMap/Secret template (không hardcode secret), PostgreSQL StatefulSet đơn instance (không replication độc lập).
- [ ] **Bước 5:** Kiểm tra cú pháp Dockerfile/compose (docker compose config nếu daemon/Docker CLI cho phép), YAML bằng Python/PyYAML nếu có.

### Tác vụ 6: Tổng hợp báo cáo & nghiệm thu

**Files:**
- `README.md`, `docs/BASE_PROJECT_REPORT.md`, `docs/API_DOCUMENTATION.md`, `docs/TEST_PLAN.md`

- [ ] **Bước 1:** Cập nhật tài liệu với kết quả kiểm thử thực tế (lệnh, PASS/FAIL, lỗi nếu có), không đánh dấu PASS khi chưa chạy.
- [ ] **Bước 2:** Rà soát lại toàn bộ cấu trúc thư mục, không có `pom.xml`, không có secret thực, không có dữ liệu/model giả.
- [ ] **Bước 3:** Xuất báo cáo theo mục 16 Task 01 bằng tiếng Việt.
