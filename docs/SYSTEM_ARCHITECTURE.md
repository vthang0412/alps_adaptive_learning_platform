# Kiến trúc Hệ thống ALPS (Trạng thái Base Project)

## Tổng quan

ALPS là ứng dụng Web tách biệt các thành phần theo SRS mục 2.1:

```text
Trình duyệt
   │  (HTTP/HTTPS)
   ▼
Frontend (ReactJS + Vite + TypeScript, Nginx khi đóng gói Docker)
   │  /api/v1/*           │  /ai/*
   ▼                      ▼
Backend (Spring Boot)   AI Service (FastAPI)
   │  JDBC/JPA               │  (dự kiến đọc dữ liệu/MLflow)
   ▼                         ▼
PostgreSQL              MLflow (Tracking + Model Registry)
```

## Thành phần trong Task 01

| Thành phần | Vai trò hiện tại | Giao tiếp |
|---|---|---|
| `frontend/` | Ứng dụng React + Vite + TS, React Router, Axios, Tailwind, Vitest/RTL; trang kiểm tra kết nối hệ thống | Gọi `GET /api/v1/health` của Backend và `GET /health` của AI Service |
| `backend/` | Spring Boot 3.x / Java 21 / Gradle Wrapper; cấu hình Security, JWT properties, OpenAPI, Actuator, Flyway; API `GET /api/v1/health` | PostgreSQL qua biến môi trường; Swagger UI tại `/swagger-ui.html` |
| `ai-service/` | FastAPI + Pydantic; 6 endpoint khung (`/health`, `/predict`, `/classify`, `/cluster`, `/recommend`, `/model/info`) | Các endpoint AI trả `501 Not Implemented` khi chưa có model |
| `postgres` | PostgreSQL 16, lưu trữ dữ liệu có cấu trúc | Volume `postgres_data` |
| `mlflow` | MLflow tracking/registry phục vụ pipeline sau này | Volume `mlflow_data` |

## Nguyên tắc kiến trúc

- **Cấu hình ngoài mã nguồn:** mọi thông tin kết nối, credentials, JWT secret được truyền qua biến môi trường (`.env.example` chỉ chứa placeholder).
- **Readiness trước khởi chạy:** trong `docker-compose.yml`, service ứng dụng chỉ khởi chạy sau khi dependency cần thiết đạt `service_healthy`.
- **Ranh giới Task 01:** chưa có luồng xác thực nghiệp vụ, quản lý sinh viên, prediction hay learning path; các package theo chức năng chỉ là khung tổ chức mã nguồn.
- **MLOps:** quy trình Validation → Preprocessing → Feature Engineering → Training (Decision Tree, XGBoost, K-Means) → Evaluation → Experiment Tracking → MLflow Registry được mô tả tại `mlops/*/README.md`, chưa có pipeline chạy thực tế.

## Triển khai (đã chuẩn bị cấu hình, chưa deploy)

- Docker: 3 Dockerfile + `docker-compose.yml`.
- CI: 3 workflow GitHub Actions (frontend, backend dùng Gradle Wrapper, ai-service), mới dừng ở test/build, chưa auto-deploy.
- Kubernetes: manifest trong `deployment/kubernetes/` gồm Deployment, Service, ConfigMap, Secret template, Ingress, HPA, probe và requests/limits; PostgreSQL theo phương án StatefulSet đơn instance hoặc dịch vụ quản lý bên ngoài (không replica độc lập khi chưa có replication).
