# Bước 7 – MLflow Model Registry

**Trách nhiệm:** Quản lý vòng đời phiên bản mô hình (Staging/Production/Archived) và ánh xạ tới bảng `model_versions` dự kiến trong DATABASE_DESIGN.md.

**Quy tắc bắt buộc:** Không tự động đăng ký hoặc promote mô hình lên Production khi chưa vượt qua tiêu chí đánh giá tại `mlops/evaluation/` và chưa được phê duyệt.

**Hạ tầng Task 01:** dịch vụ `mlflow` được khai báo trong `docker-compose.yml` với volume lưu trữ; chưa cấu hình backend store production hay registry thực tế.

**Trạng thái Task 01:** mới khởi tạo thư mục, chưa có mô hình nào được đăng ký.
