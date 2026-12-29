# Triển khai Docker và Kubernetes – ALPS (Trạng thái Base Project)

## Docker Compose

Docker Compose đã được cấu hình với 5 service:

| Service | Mô tả | Cổng |
|---|---|---|
| `postgres` | PostgreSQL 16, lưu trữ dữ liệu có cấu trúc | 5432 |
| `backend` | Spring Boot 3.2.2 + Java 21 | 8080 |
| `frontend` | React + Vite + Tailwind | 5173 |
| `ai-service` | FastAPI + Pydantic + Uvicorn | 8000 |
| `mlflow` | MLflow tracking & model registry | 5000 |

### Yêu cầu quan trọng

- **Health checks**: Mỗi service có health check để Kubernetes/Docker biết service sẵn sàng
- **Dependencies**: `backend` phụ thuộc vào `postgres` (condition: service_healthy), `frontend` phụ thuộc vào `backend`, `ai-service` phụ thuộc vào `postgres`
- **Environment variables**: Tất cả credentials và cấu hình nhạy cảm thông qua `.env` file (xem `.env.example`)
- **Volumes**: `postgres_data` và `mlflow_data` được gắn để giữ dữ liệu dài hạn

### Cách chạy

```powershell
# Từ thư mục gốc ALPS
docker compose up --build -d
# Xem log
docker compose logs -f backend
# Dừng
docker compose down
```

## Kubernetes

Manifest Kubernetes đã được chuẩn bị tại `deployment/kubernetes/`. Bao gồm:

| Tài liệu | Mô tả |
|---|---|
| `configmap.yaml` | Cấu hình không nhạy cảm (URL, environment) |
| `secret.yaml` | Miễn nhiệm mật khẩu, JWT secret (chưa có giá trị thực) |
| `postgres.yaml` | PostgreSQL Deployment + Service + PVC |
| `backend.yaml` | Backend Deployment + Service |
| `ai-service.yaml` | AI Service Deployment + Service |
| `ingress.yaml` | Cấu hình Ingress (host: alps.local) |
| `hpa.yaml` | Horizontal Pod Autoscaler cho backend và ai-service |

### Lưu ý quan trọng

- **Ingress**: Đặt host là `alps.local`, cần thêm vào `/etc/hosts` hoặc DNS resolver
- **Secrets**: Chứa placeholder values - **không bao giờ commit giá trị thực tế**
- **PostgreSQL**: Sử dụng PersistentVolumeClaim cho dữ liệu cục bộ; trong production nên dùngmanaged PostgreSQL service
- **HPA**: Tự động scale dựa trên CPU utilization (50%)
- **Resource requests/limits**: Đã được định nghĩa nhưng có thể tinh chỉnh theo tải thực tế

### Cách deploy (reference)

```bash
# Tạo namespace (tùy chọn)
kubectl create namespace alps

# Deploy cấu hình
kubectl apply -f deployment/kubernetes/configmap.yaml
kubectl apply -f deployment/kubernetes/secret.yaml
kubectl apply -f deployment/kubernetes/postgres.yaml

# Chờ PostgreSQL sẵn sàng
kubectl wait --for=condition=ready pod -l app=alps-postgres

# Deploy ứng dụng
kubectl apply -f deployment/kubernetes/backend.yaml
kubectl apply -f deployment/kubernetes/ai-service.yaml
kubectl apply -f deployment/kubernetes/frontend.yaml (nếu có Ingress)
kubectl apply -f deployment/kubernetes/ingress.yaml
kubectl apply -f deployment/kubernetes/hpa.yaml
```

## GitHub Actions CI

3 workflow đã được chuẩn tại `.github/workflows/`:
- `frontend-ci.yml`: Cài deps, test, build (React/Vite)
- `backend-ci.yml`: Build và test bằng Gradle Wrapper
- `ai-service-ci.yml`: Cài dependencies Python, chạy Pytest

Mỗi workflow chạy trên mỗi push/pull request và báo lỗi khi test thất bại.
