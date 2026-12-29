# Kế hoạch Kiểm thử – ALPS (Task 01)

## Phạm vi kiểm thử Task 01

| Thành phần | Nội dung kiểm thử | Công cụ / lệnh |
|---|---|---|
| Frontend | Khởi chạy Vite dev, cấu hình Axios/env, Router, component cơ bản, build production | Vitest + React Testing Library: `npm test -- --run`, `npm run build`, `npm run dev` |
| Backend | Spring Boot khởi chạy, `GET /api/v1/health` (unit + integration), cấu hình PostgreSQL khi có env phù hợp, build/test bằng Gradle Wrapper | JUnit 5, Mockito, Spring Boot Test, MockMvc: `.\gradlew.bat clean`, `.\gradlew.bat test`, `.\gradlew.bat build` |
| AI Service | Khởi chạy FastAPI, `/health`, Pydantic validation (422), lỗi 501 cho endpoint chưa có model | Pytest: `pytest -v` |
| Docker | Kiểm tra Dockerfile, cú pháp `docker-compose.yml`, biến môi trường | `docker compose config`, soát cú pháp YAML |
| CI | 3 workflow chạy install/test/build, backend dùng Gradle Wrapper | GitHub Actions (chưa kích hoạt khi chưa push) |

## Kết quả thực tế

Kết quả lệnh đã chạy, trạng thái PASS/FAIL và lỗi phát sinh được ghi trong `docs/BASE_PROJECT_REPORT.md` mục 2. Không đánh dấu PASS nếu lệnh chưa thực sự chạy thành công.

## Kế hoạch cho các task sau (chưa triển khai)

- Unit test cho Authentication/Authorization, quản lý sinh viên, học tập và ánh xạ AI.
- Integration test Backend ↔ PostgreSQL với Flyway migration đã chốt.
- Kiểm thử hợp đồng API giữa Backend và AI Service.
- Kiểm thử mô hình trên tập test với tiêu chí đánh giá đã thống nhất (không promote nếu chưa đạt ngưỡng).
- Kiểm thử tải/monitoring cơ bản và kiểm thử trên Kubernetes khi triển khai thực tế.
