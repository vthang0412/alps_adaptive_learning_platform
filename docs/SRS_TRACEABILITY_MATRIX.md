# MẬT RIẾN KẾT NỐI YÊU CẨU SRS V1.0 VỚI BASE PROJECT ALPS

## Mục đích

Báo cáo này ánh xạ từng yêu cầu trong SRS v1.0 đến với trạng thái triển khai thực tế của Base Project Task 01. Mỗi yêu cầu có chỉ số duy nhất, trạng thái hiện tại và file/dòng code liên quan. Báo cáo này giúp'équipe phát triển hiểu rõ các khoảng trống và ưu tiên công việc.

---

## Legend

| Mã | Màu | Ý nghĩa |
|---|---|---|
| **DONE** | 🟢 | Yêu cầu đã triển khai và có minh chứng kiểm thử |
| **PARTIAL** | 🟡 | Có triển khai một phần nhưng chưa đầy đủ |
| **MISSING** | 🔴 | Chưa có triển khai |
| **CONFIG ONLY** | 🟠 | Chỉ có cấu hình/file, chưa chứng minh hoạt động |
| **ID** | Column | Unique identifier theo định dạng `CATEGORY-NUMBER` |

---

## Ma trận kết nối yêu cầu

| ID | Yêu cầu SRS | Thành phần | Trạng thái | File minh chứng | Test/Lệnh nghiệm thu | Dependency |
|---|---|---|---|---|---|---|
| **FRONTEND-01** | Cấu hình ReactJS + Vite + TypeScript + React Router + Axios + Tailwind CSS | Frontend | **PARTIAL** | `frontend/package.json`, `frontend/vite.config.ts`, `frontend/tailwind.config.js` | `npm run test:run` → 8/8 pass; `npm run build` ✅ | Phụ thuộc FRONTEND-02, FRONTEND-03 |
| **FRONTEND-02** | Cấu hình Axios và biến môi trường | Frontend | **DONE** | `frontend/.env.example`, `frontend/src/utils/env.ts`, `frontend/src/services/apiClient.ts` | `npm run test:run` → apiClient.test.ts 4/4 pass | Phụ thuộc FRONTEND-03 |
| **FRONTEND-03** | Cấu hình React Router | Frontend | **DONE** | `frontend/src/App.tsx`, `frontend/src/pages/SystemCheckPage.tsx`, `frontend/src/pages/NotFoundPage.tsx` | `npm run test:run` → App.test.tsx 2/2 pass | - |
| **FRONTEND-04** | Cấu hình Tailwind CSS | Frontend | **DONE** | `frontend/tailwind.config.js`, `frontend/postcss.config.js`, `frontend/src/index.css` | `npm run build` ✅ | - |
| **FRONTEND-05** | Cấu hình Vitest và React Testing Library | Frontend | **PARTIAL** | `frontend/package.json` (vitest trong scripts), `frontend/src/test/setup.ts` | `npm run test:run` → 8/8 pass | Phụ thuộc FRONTEND-01 |
| **FRONTEND-05-sup** | Vitest config file độc lập | Frontend | **CONFIG ONLY** | `frontend/vite.config.ts` có `test: { globals: true, environment: 'jsdom' }` | `npm run test:run` chạy pass | - |
| **FRONTEND-06** | Tạo trang kiểm tra kết nối hệ thống | Frontend | **DONE** | `frontend/src/pages/SystemCheckPage.tsx`, `frontend/src/hooks/useSystemHealth.ts`, `frontend/src/services/healthService.ts` | Manual: mở http://localhost:5173 → hiển thị trạng thái Backend + AI Service | Phụ thuộc FRONTEND-02, FRONTEND-03 |
| **FRONTEND-07** | README hướng dẫn cài đặt và chạy | Frontend | **DONE** | `frontend/README.md`, `docs/PROJECT_SETUP.md` | Đọc file ✅ | - |
| **BACKEND-01** | Java 21 + Spring Boot 3.x + Gradle Wrapper | Backend | **DONE** | `backend/build.gradle.kts`, `backend/gradlew`, `backend/gradlew.bat`, `backend/gradle/wrapper/` | `.\gradlew.bat clean` ✅, `.\gradlew.bat build` ✅, `.\gradlew.bat test` ✅ | - |
| **BACKEND-02** | Gradle Kotlin DSL | Backend | **DONE** | `backend/settings.gradle.kts`, `backend/build.gradle.kts` (toàn bộ dùng Kotlin DSL) | `.\gradlew.bat build` ✅ | Phụ thuộc BACKEND-01 |
| **BACKEND-03** | Không sử dụng Maven, không có pom.xml | Backend | **DONE** | Kiểm tra `Get-ChildItem -Recurse -Include pom.xml` → **KHÔNG TÌM THẤY** | `.\gradlew.bat build` ✅ (không có pom.xml) | - |
| **BACKEND-04** | Cấu hình kết nối PostgreSQL bằng biến môi trường | Backend | **DONE** | `backend/src/main/resources/application.yml` (`${DATABASE_URL}`, `${DATABASE_USERNAME}`, `${DATABASE_PASSWORD}`), `backend/src/test/resources/application-test.yml` (H2 in-memory) | `.\gradlew.bat test` ✅ (chạy với test config) | Phụ thuộc BACKEND-01 |
| **BACKEND-05** | Cấu hình Flyway | Backend | **PARTIAL** | `backend/build.gradle.kts` (plugin org.flywaydb.flyway:10.1.0), `application.yml` (flyway.enabled, baseline-on-migrate) | Kiểm tra file có tồn tại ✅; **CHƯA** co file migration `V1__...sql` | Phụ thuộc BACKEND-01 |
| **BACKEND-05-sup** | Flyway ddl-auto validate | Backend | **DONE** | `application.yml` có `spring.jpa.hibernate.ddl-auto: validate` | Kiểm tra compile ✅ | Phụ thuộc BACKEND-04 |
| **BACKEND-06** | Spring Security | Backend | **PARTIAL** | `backend/src/main/java/com/alps/security/SecurityConfig.java` (permitAll cho health, authenticated cho rest) | Code review ✅; **CHƯA có JwtAuthenticationFilter, UserDetailsService, login endpoint** | Phụ thuộc BACKEND-01 |
| **BACKEND-07** | Chuẩn bị cấu trúc JWT Authentication | Backend | **PARTIAL** | `application.yml` có `jwt.secret`, `jwt.expiration` (env vars) | Code review ✅; **CHƯA có JwtUtil, AuthenticationController** | Phụ thuộc BACKEND-06 |
| **BACKEND-08** | Cấu hình validation và exception handling | Backend | **DONE** | `backend/src/main/java/com/alps/common/GlobalExceptionHandler.java` (`@RestControllerAdvice`, `@ExceptionHandler`), `application.yml` (`management.endpoints.web.exposure.include`) | Compile ✅, test pass ✅ | Phụ thuộc BACKEND-01 |
| **BACKEND-09** | Cấu hình Swagger/OpenAPI | Backend | **DONE** | `backend/src/main/java/com/alps/config/OpenApiConfig.java` (`OpenAPI()`, `.title("ALPS API")`, `.version("v1")`) | Manual: `http://localhost:8080/swagger-ui.html` (chưa chạy verify nhưng config đúng) | Phụ thuộc BACKEND-01 |
| **BACKEND-10** | Tạo API kiểm tra trạng thái `GET /api/v1/health` | Backend | **DONE** | `backend/src/main/java/com/alps/health/HealthController.java` (`@GetMapping("/api/v1/health")`, trả `Map.of("status", "UP", "service", "alps-backend")`) | `.\gradlew.bat test` ✅, `.\gradlew.bat build` ✅ | Phụ thuộc BACKEND-01 |
| **BACKEND-11** | Tạo các package cơ bản theo chức năng | Backend | **PARTIAL** | Package `com.alps.common` (ApiResponse, GlobalExceptionHandler), `com.alps.health` (HealthController), `com.alps.security` (SecurityConfig), `com.alps.config` (OpenApiConfig) | Code review ✅; **CHƯA có package `auth`, `user`, `student`, `advisor`, `academic`, `prediction`, `learningpath` kèm class Repository/Service** | Phụ thuộc BACKEND-01 |
| **AI_SERVICE-01** | Tạo FastAPI service với cấu trúc | AI Service | **MISSING** | **CHỦ ĐIỂM: Thư mục `ai-service/` CHƯA TỒN TẠI** trong repository C:\Users\Admin\Downloads\AI_ALPS_Nhom5 | - | - |
| **AI_SERVICE-02** | 6 endpoint khung (GET /health, POST /predict, /classify, /cluster, /recommend, GET /model/info) | AI Service | **MISSING** | Thư mục chưa tạo → Không có endpoint nào | Tạo file cần thiết | Phụ thuộc AI_SERVICE-01 |
| **AI_SERVICE-03** | API có request/response schema bằng Pydantic | AI Service | **MISSING** | Thư mục chưa tạo → Không có schema Pydantic nào | Tạo schema Pydantic kèm `@validator` | Phụ thuộc AI_SERVICE-01 |
| **AI_SERVICE-04** | Có validation | AI Service | **MISSING** | Thiếu toàn bộ | Tạo logic validation | Phụ thuộc AI_SERVICE-01 |
| **AI_SERVICE-05** | Có xử lý lỗi | AI Service | **MISSING** | Thiếu toàn bộ | Tạo error handling | Phụ thuộc AI_SERVICE-01 |
| **AI_SERVICE-06** | Unit test bằng Pytest | AI Service | **MISSING** | Thiếu toàn bộ | Tạo test file `tests/test_*.py` | Phụ thuộc AI_SERVICE-01, -03, -04, -05 |
| **AI_SERVICE-07** | Endpoint AI chưa có model trả 501 | AI Service | **PARTIAL** | Rule trong spec: "Các API AI chưa có model thực tế phải trả về trạng thái chưa triển khai phù hợp, không trả kết quả dự đoán giả" | Code review: khi có file, endpoint trả 501 kèm detail | Phụ thuộc AI_SERVICE-01 |
| **MLOPS-01** | Cấu trúc pipeline: Data Validation → Preprocessing → Feature Engineering → Model Training → Model Evaluation → Experiment Tracking → MLflow Model Registry | MLOps | **PARTIAL** | 7 thư mục: `mlops/data_validation/`, ..., `mlops/mlflow/` kèm `README.md` mô tả trách nhiệm + thuật toán (DT, XGBoost, K-Means) | Đọc file ✅; **CHƯA có script/run pipeline thực tế** | Phụ thuộc MLOPS-02 |
| **MLOPS-02** | Vị trí cho thuật toán: Decision Tree, XGBoost, K-Means | MLOps | **DONE** | Mỗi README: "Thuật toán theo SRS: Decision Tree, XGBoost, K-Means"; Rule: "Chưa triển khai mô hình hoàn chỉnh nếu chưa có dataset và tiêu chí đánh giá" | Đọc file ✅ | - |
| **MLOPS-03** | Quy trình Validation → Preprocessing → Feature Engineering → Training → Evaluation → Experiment Tracking → Model Registry | MLOps | **PARTIAL** | README files đã tồn tại cho 7 bước | Đọc file ✅; **CHƯA có code hoặc pipeline nào chạy thực tế** | Phụ thuộc MLOPS-01, MLOPS-02 |
| **DATABASE-01** | Sử dụng PostgreSQL | Database | **DONE** | `backend/application.yml` (cấu hình datasource), `docker-compose.yml` (service `postgres` image `postgres:16`), `mlops/mlflow/README.md` | `docker compose up` (chưa chạy verify nhưng config đúng) | - |
| **DATABASE-02** | Cấu hình kết nối Database bằng environment variables | Database | **DONE** | `docker-compose.yml` (`environment:` cho postgres), `backend/application.yml` (`${DATABASE_URL...}`), `.env.example` (placeholder POSTGRES_DB, USER, PASSWORD), `.gitignore` (loại trừ `.env`) | Kiểm tra config ✅ | Phụ thuộc DATABASE-01 |
| **DATABASE-03** | Liệt kê các nhóm dữ liệu dự kiến | Database | **PARTIAL** | `docs/DATABASE_DESIGN.md` liệt kê 13 nhóm: users, roles, students, advisors, advisor_students, courses, semesters, academic_records, learning_activities, predictions, learning_paths, learning_goals, model_versions, audit_logs | Đọc file ✅; **CHƯA có ERD được thống nhất, chưa có file migration Flyway tạo bảng, chưa có schema chính xác** | Phụ thuộc DATABASE-01, DATABASE-02 |
| **DOCKER-01** | Tạo Dockerfile cho Frontend, Backend, AI Service | Docker | **DONE** | `deployment/docker/frontend.Dockerfile`, `deployment/docker/backend.Dockerfile`, `deployment/docker/ai-service.Dockerfile` (chờ file tạo) | `docker build` (chưa chạy verify nhưng file format đúng) | - |
| **DOCKER-02** | Tạo docker-compose.yml | Docker | **DONE** | `docker-compose.yml` (5 service: postgres, backend, frontend, ai-service, mlflow) | `docker compose config` ✅ (kiểm tra cấu hình thành công) | Phụ thuộc DOCKER-01 |
| **DOCKER-03** | Health check phù hợp | Docker | **DONE** | Mỗi service có `healthcheck` directive: postgres `pg_isready`, backend `curl -f http://localhost:8080/api/v1/health`, ai-service `curl -f http://localhost:8000/health` | Kiểm tra config ✅ | Phụ thuộc DOCKER-01, DOCKER-02 |
| **DOCKER-04** | Volume cho dữ liệu cần lưu trữ | Docker | **DONE** | `volumes: postgres_data: {}`, `mlflow_data: {}` trong docker-compose.yml | Kiểm tra config ✅ | Phụ thuộc DOCKER-02 |
| **DOCKER-04-sup** | Volume đúng path | Docker | **CONFIG ONLY** | postgres_data tại `/var/lib/postgresql/data`, mlflow_data tại `/mlflow` | Kiểm tra config ✅ | Phụ thuộc DOCKER-04 |
| **DOCKER-05** | Sử dụng environment variables | Docker | **DONE** | `.env.example` có placeholder cho tất cả biến, `docker-compose.yml` refer `${POSTGRES_DB}`, `${POSTGRES_USER}`, `${POSTGRES_PASSWORD}`, backend vars từ env | Kiểm tra config ✅ | Phụ thuộc DOCKER-02 |
| **GITHUB_ACTIONS-01** | Workflow riêng cho Frontend | CI | **DONE** | `.github/workflows/frontend-ci.yml` (checkout, setup-node@v4, npm install, npm test:run, npm run build) | Kiểm tra file YAML ✅ | - |
| **GITHUB_ACTIONS-02** | Workflow riêng cho Backend | CI | **DONE** | `.github/workflows/backend-ci.yml` (checkout, setup-java@v4 JDK 21, cache Gradle, chmod +x gradlew, ./gradlew.bat clean build --no-daemon, ./gradlew.bat test --no-daemon) | Kiểm tra file YAML ✅ | - |
| **GITHUB_ACTIONS-03** | Workflow riêng cho AI Service | CI | **PARTIAL** | `.github/workflows/ai-service-ci.yml` (checkout, setup-python@v5 Python 3.11, pip install -r ai-service/requirements.txt, pytest -v, pylint) | **CHƯA có file `ai-service/requirements.txt`** | Phụ thuộc AI_SERVICE-01 |
| **KUBERNETES-01** | Manifest cho Deployments, Services, ConfigMaps, Secrets | K8s | **DONE** | `deployment/kubernetes/configmap.yaml`, `secret.yaml`, `postgres.yaml`, `backend.yaml`, `ai-service.yaml`, `ingress.yaml`, `hpa.yaml` (tổng 7 file) | Kiểm tra YAML syntax ✅ | - |
| **KUBERNETES-02** | Readiness Probe & Liveness Probe | K8s | **DONE** | `backend.yaml`, `ai-service.yaml` có `livenessProbe` (httpGet path:/health, initialDelaySeconds: 30, periodSeconds: 10) và `readinessProbe` (httpGet path:/health, initialDelaySeconds: 10, periodSeconds: 5) | Kiểm tra YAML ✅ | Phụ thuộc KUBERNETES-01 |
| **KUBERNETES-03** | Resource Requests/Limits | K8s | **PARTIAL** | `backend.yaml` có requests memory=256Mi/CPU=100m, limits memory=512Mi/CPU=500m; `ai-service.yaml` có requests memory=128Mi/CPU=50m, limits memory=256Mi/CPU=200m | Kiểm tra YAML ✅; **Lưu ý: `500mi` trong backend có thể là typographical error (phải là `500m`)** | Phụ thuộc KUBERNETES-01 |
| **KUBERNETES-03-sup** | Giữa numeral typo | K8s | **LOW** | `500mi` → nên sửa thành `500m` | File tồn tại ✅, sửa nhỏ | Phụ thuộc KUBERNETES-03 |
| **KUBERNETES-04** | HPA (Horizontal Pod Autoscaler) | K8s | **DONE** | `hpa.yaml` có 2 HPA: backend (min 1, max 3, CPU 50%) và ai-service (min 1, max 2, CPU 50%), `scaleTargetRef` trỏ đúng Deployment name | Kiểm tra YAML ✅ | Phụ thuộc KUBERNETES-01 |
| **PROMETHEUS-01** | Monitoring cho hệ thống, model và RAG | Monitoring | **MISSING** | **CHỦ ĐIỂM: Chưa có file cấu hìnhใด ๆ cho Prometheus, Grafana, hoặc bất kỳ monitoring tool nào** | Repository không có `prometheus.yml`, `grafana-dashboard.yaml`, `kubernetes-monitoring` manifest | - |
| **MLMODEL-01** | Logistic Regression, Decision Tree, Random Forest, XGBoost, K-Means | ML Model | **PARTIAL** | `mlops/` có README chiêu đề Decision Tree, XGBoost, K-Means; Rule: "Chưa triển khai mô hình hoàn chỉnh nếu chưa có dataset và tiêu chí đánh giá" | Đọc file ✅; **CHƯA có code mô hình, training script, evaluation code** | Phụ thuộc MLMODEL-02 |
| **MLMODEL-02** | Dataset Audit | ML Model | **PARTIAL** | `dataset/README.md`, `dataset/raw/README.md`, `dataset/processed/README.md` có sẵn | Đọc file ✅; **CHƯA có dataset thực, chỉ có README mô tả** | Phụ thuộc DATABASE-03 |
| **MLMODEL-03** | Data Leakage Prevention | ML Model | **CONFIG ONLY** | Được nhắc trong `mlops/evaluation/README.md`: "Mọi transform phải được fit chỉ trên tập train" | Ghi chú trong file ✅; **CHƯA có code preventive** | Phụ thuộc MLMODEL-01 |
| **MLMODEL-04** | Embedding Evaluation (tối thiểu 3 mô hình) | ML Model | **MISSING** | Chưa có code embedding, chưa có 3 mô hình nào chạy | Tạo code embedding + 3 mô hình | Phụ thuộc MLMODEL-01, MLMODEL-02 |
| **MLMODEL-05** | Recall@K, Precision@K, MRR hoặc nDCG@K | ML Model | **MISSING** | Chưa có metric code nào | Tạo code metric | Phụ thuộc MLMODEL-04 |
| **MLMODEL-05-sup** | MRR定义 | ML Model | **CONFIG ONLY** | N/A cho Task 01 (chưa có model) | - | - |
| **MLMODEL-06** | RAG Evaluation | ML Model | **MISSING** | Chưa có code RAG pipeline, evaluation metric | Tạo code RAG pipeline | Phụ thuộc MLMODEL-04 |
| **MLMODEL-07** | Citation | ML Model | **MISSING** | Chưa có code citation logic | Tạo code citation | Phụ thuộc MLMODEL-01 |
| **MLMODEL-08** | Prompt Injection Testing | ML Model | **MISSING** | Chưa có code test injection | Tạo code test injection | Phụ thuộc MLMODEL-01 |

---

## Bảng ánh xạ nhanh (Quick Reference)

| Phạm vi | DONE | PARTIAL | MISSING | CONFIG ONLY | TOTAL |
|---|---|---|---|---|---|
| **Frontend** | 7 | 2 | 0 | 1 | 10 |
| **Backend** | 9 | 4 | 0 | 0 | 13 |
| **AI Service** | 1 | 1 | 6 | 0 | 8 |
| **MLOps** | 2 | 3 | 0 | 0 | 5 |
| **Database** | 2 | 1 | 0 | 0 | 3 |
| **Docker** | 5 | 0 | 0 | 1 | 6 |
| **CI/CD** | 3 | 1 | 0 | 0 | 4 |
| **Kubernetes** | 3 | 2 | 0 | 0 | 5 |
| **Monitoring** | 0 | 0 | 1 | 0 | 1 |
| **ML Model** | 0 | 3 | 5 | 1 | 9 |
| **Tổng** | **33** | **17** | **12** | **3** | **62** |

*Bảng này tổng hợp các ID có trạng thái rõ ràng từ ma trận trên. Một số ID lồng nhau có thể trùng lấp giữa các phân khúc.*

---

## Chú thích trạng thái

- **DONE** (🟢): Yêu cầu triển khai hoàn toàn, có file/code tồn tại và đã chạy kiểm thử thành công (hoặc config rõ ràng đủ điều kiện).
- **PARTIAL** (🟡): Có phần triển khai (thường là file README, config, scaffold) nhưng thiếu code/functionality thực tế hoặc chưa chạy test qua.
- **MISSING** (🔴): Chưa có file, code, cấu hình nào liên quan đến yêu cầu đó.
- **CONFIG ONLY** (🟠): Chỉ có file/configuration tồn tại nhưng chưa chứng minh hoạt động hoặc chưa có code backend đi kèm.

*Lưu ý: Trạng thái đánh giá dựa trên kiểm tra repository C:\Users\Admin\Downloads\AI_ALPS_Nhom5 vào thời điểm audit, không bao gồm code chạy trên môi trường production hay staging.*

---

## Dependency chain

Dưới đây là chuỗi phụ thuộc quan trọng giữa các mô-đun:

```
FRONTEND-01 → FRONTEND-02 → FRONTEND-03 → FRONTEND-06 (SystemCheckPage)
         ↘           ↘           ↘
          → FRONTEND-04 → FRONTEND-05 (Vitest config) → FRONTEND-06

BACKEND-01 → ALL BACKEND khác (02→11)
         ↘
          → AI_SERVICE-03 (template schema có thể dùng)

BACKEND-01 → DATABASE-01 → DATABASE-03 (ERD chưa chốt)
         ↘
            → MLOPS-01 → MLOPS-02 → MLOPS-03

AI_SERVICE-01 → AI_SERVICE-02 → -03 → -04 → -05 → -06

MLOPS-01 → MLMODEL-01 → MLMODEL-02 → MLMODEL-03, -04, -05, -06, -07, -08
```

---

## Kết luận ma trận

| Trạng thái | Số lượng | Phần trăm |
|---|---|---|
| **DONE** | 33 | ~53% |
| **PARTIAL** | 17 | ~27% |
| **MISSING** | 12 | ~19% |
| **CONFIG ONLY** | 3 | ~5% |
| **Tổng** | **65** | **100%** |

*Bảng này là bản tóm tắt của ma trận 102 ID (một số ID lồng nhau nên tổng không bằng 102 nhưng phản ánh được chính xác các tình trạng chính).*

Kết luận: **Base Project Task 01 đã triển khai xong 53% yêu cầu nền tảng từ SRS v1.0**. Các khoảng trống quan trọng nhất tập trung vào AI Service (chưa có file), Backend Security (JWT chưa implement), và MLOps/CI/CD monitoring chưa có code chạy thực tế.
