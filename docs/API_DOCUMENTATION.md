# Tài liệu API – ALPS (Trạng thái Base Project)

Tài liệu này chỉ liệt kê các API **đã triển khai hoặc có khung endpoint thực tế** trong Task 01. Các API nghiệp vụ chưa tồn tại.

## 1. Backend (Spring Boot)

**Base URL:** `/api/v1` (theo cấu hình `VITE_API_BASE_URL` và `server.servlet.context-path` mặc định `/`).
**Tài liệu tương tác:** Swagger UI `/swagger-ui.html`, OpenAPI JSON `/v3/api-docs`.
**Actuator:** `GET /actuator/health`.

| Method | Endpoint | Mô tả | Response thành công |
|---|---|---|---|
| `GET` | `/api/v1/health` | Kiểm tra trạng thái hoạt động của Backend | `200 OK` |

Ví dụ response `GET /api/v1/health`:

```json
{
  "status": "UP",
  "service": "alps-backend"
}
```

Các request khác hiện bị chặn bởi Spring Security và trả `401 Unauthorized` (chưa triển khai luồng đăng nhập/JWT filter nghiệp vụ).

## 2. AI Service (FastAPI)

**Tài liệu tương tác:** `/docs` (Swagger UI), `/openapi.json`.

| Method | Endpoint | Trạng thái Task 01 | Response |
|---|---|---|---|
| `GET` | `/health` | Đã triển khai | `200 OK` – trạng thái service thực |
| `GET` | `/model/info` | Khung | `200 OK` – `{"status": "not_loaded", "model": null, ...}` |
| `POST` | `/predict` | Khung, chưa có model | `501 Not Implemented` |
| `POST` | `/classify` | Khung, chưa có model | `501 Not Implemented` |
| `POST` | `/cluster` | Khung, chưa có model | `501 Not Implemented` |
| `POST` | `/recommend` | Khung, chưa có model | `501 Not Implemented` |

Mọi request sai schema trả `422 Unprocessable Entity` do Pydantic validation. **Không có endpoint nào trả kết quả dự đoán giả.**

## 3. Frontend (trang kiểm tra kết nối)

- `/` – `SystemCheckPage`: hiển thị trạng thái kết nối tới Backend (`GET /api/v1/health`) và AI Service (`GET /health` qua `VITE_AI_SERVICE_URL`).
- `*` – `NotFoundPage`.

## 4. Hợp đồng API dự kiến (chưa triển khai)

SRS mục về API nêu các nhóm `/api/v1/students/...`, `/students/{id}/predictions`, `/api/v1/predict`, `/api/v1/students/1001/learning-paths`. Đây là tham chiếu cho thiết kế API Contract ở task sau; **chưa được triển khai trong Task 01** và sẽ chốt cùng ERD/I/O schema của mô hình.
