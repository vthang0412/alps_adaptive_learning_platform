# Hướng dẫn Sử dụng ALPS (Trạng thái Base Project)

## Hiện tại có thể làm gì

Task 01 mới khởi tạo bộ khung dự án, **chưa có giao diện nghiệp vụ, đăng nhập, dữ liệu sinh viên hay dự đoán AI**. Người dùng/dev có thể:

1. Mở trang kiểm tra kết nối hệ thống tại Frontend (`/`): xem trạng thái của Backend (`GET /api/v1/health`) và AI Service (`GET /health`).
2. Kiểm tra API Backend qua Swagger UI (`http://localhost:8080/swagger-ui.html`) hoặc `GET /api/v1/health`.
3. Kiểm tra API AI Service qua Swagger UI (`http://localhost:8000/docs`): `/health`, `/model/info` và các endpoint khung trả `501 Not Implemented`.
4. Chạy bộ kiểm thử của từng thành phần theo `docs/PROJECT_SETUP.md`.

## Chưa khả dụng

- Đăng nhập, phân quyền theo vai trò (chỉ có cấu hình nền tảng).
- Dashboard sinh viên / cố vấn, quản lý sinh viên, điểm số, lộ trình học tập.
- Dự đoán, phân loại, phân cụm hoặc gợi ý từ mô hình AI.

Các tính năng này sẽ được triển khai ở các task tiếp theo sau khi nhóm thống nhất ERD, API Contract, dataset và tiêu chí đánh giá mô hình.
