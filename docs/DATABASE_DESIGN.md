# Thiết kế Dữ liệu Dự kiến – ALPS

## Trạng thái Task 01

**Chưa chốt thiết kế bảng, kiểu dữ liệu, khóa ngoại hay migration nghiệp vụ.** Theo yêu cầu Task 01 mục 8, chỉ liệt kê các nhóm dữ liệu dự kiến và cấu hình kết nối PostgreSQL bằng biến môi trường; mọi quyết định ERD phải đối chiếu với ERD được nhóm thống nhất trước khi viết Flyway migration.

Thư mục `backend/src/main/resources/db/migration/` chỉ chứa `README.md` giải thích quy ước, không có file migration tạo bảng nghiệp vụ.

## Nhóm dữ liệu dự kiến (theo Task 01 / SRS)

| Nhóm | Mục đích dự kiến |
|---|---|
| `users` | Tài khoản đăng nhập của sinh viên, cố vấn, quản trị viên |
| `roles` | Vai trò phục vụ phân quyền (Authentication/Authorization) |
| `students` | Hồ sơ sinh viên |
| `advisors` | Hồ sơ cố vấn học tập |
| `advisor_students` | Liên kết phân công cố vấn – sinh viên |
| `courses` | Danh mục môn học |
| `semesters` | Học kỳ |
| `academic_records` | Kết quả học tập/điểm số theo môn và học kỳ |
| `learning_activities` | Thời gian học tập, chuyên cần, tương tác LMS, hoàn thành bài tập |
| `predictions` | Kết quả dự đoán/phân loại từ AI Service |
| `learning_paths` | Lộ trình học tập được đề xuất |
| `learning_goals` | Mục tiêu học tập của sinh viên |
| `model_versions` | Phiên bản mô hình đối chiếu với MLflow Model Registry |
| `audit_logs` | Nhật ký thao tác phục vụ kiểm toán |

## Cấu hình kết nối

Backend đọc các biến môi trường: `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` (xem `.env.example`, `backend/src/main/resources/application.yml` và `docs/PROJECT_SETUP.md`). Flyway được cấu hình nhưng chưa có migration nghiệp vụ; `spring.jpa.hibernate.ddl-auto: validate` để tránh tự động tạo schema không kiểm soát.

## Quy ước khi chốt ERD (Task sau)

1. Đối chiếu danh sách nhóm trên với ERD/SRS được nhóm phê duyệt.
2. Xác định khóa chính, khóa ngoại, ràng buộc unique/not-null, chuẩn thời gian (UTC) và chiến lược đánh số.
3. Viết migration Flyway có đánh số tăng dần (`V1__...sql`), có script rollback được xem xét, không chỉnh sửa migration đã áp dụng.
4. Bổ sung chỉ mục cho các truy vấn thường gặp và kiểm tra kế hoạch truy vấn với tập dữ liệu thực.
