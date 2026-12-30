# Tài liệu API – ALPS Backend (Spring Boot)

**Base URL:** `/api/v1`  
**Swagger UI:** `/swagger-ui.html` · **OpenAPI JSON:** `/v3/api-docs`  
**Actuator:** `GET /actuator/health`, `GET /actuator/info`, `GET /actuator/metrics`  
**Xác thực:** Bearer JWT (`Authorization: Bearer <accessToken>`).

Tất cả lỗi được chuẩn hóa về cấu trúc JSON `ApiError`:
```json
{
  "timestamp": "2026-12-30T03:00:00Z",
  "status": 403,
  "error": "FORBIDDEN",
  "message": "Mô tả lỗi rõ ràng",
  "path": "/api/v1/...",
  "fieldErrors": null
}
```

## 1. Health & Authentication

| Method | Endpoint | Quyền | Mô tả |
|---|---|---|---|
| `GET` | `/api/v1/health` | Public | Trạng thái Backend (`{"status":"UP","service":"alps-backend"}`) |
| `POST` | `/api/v1/auth/login` | Public | Đăng nhập bằng `identifier` / `email` / `username` + `password`, trả JWT |
| `POST` | `/api/v1/auth/logout` | Authenticated | Thu hồi JWT hiện tại (`revoked_tokens`), trả `204` |
| `GET` | `/api/v1/auth/me` | Authenticated | Thông tin người dùng hiện tại kèm `studentId` / `advisorId` |

## 2. User Management (Admin)

| Method | Endpoint | Quyền | Mô tả |
|---|---|---|---|
| `GET` | `/api/v1/users` | `ADMIN` | Danh sách tài khoản (phân trang, lọc `role`, `status`, `q`) |
| `POST` | `/api/v1/users` | `ADMIN` | Tạo tài khoản mới |
| `GET` | `/api/v1/users/{id}` | `ADMIN` | Chi tiết tài khoản |
| `PUT` | `/api/v1/users/{id}` | `ADMIN` | Cập nhật `username`/`email` (không cho đổi `role`) |
| `PATCH` | `/api/v1/users/{id}/status` | `ADMIN` | Đổi trạng thái (`ACTIVE`, `INACTIVE`, `LOCKED`) |

## 3. Student Management

| Method | Endpoint | Quyền | Mô tả |
|---|---|---|---|
| `GET` | `/api/v1/students` | `ADMIN` | Danh sách sinh viên (lọc `q`, `major`, `enrollmentYear`, `advisorId`, `riskLevel`, `predictedClass`) |
| `POST` | `/api/v1/students` | `ADMIN` | Tạo hồ sơ sinh viên (tạo User mới hoặc gắn `userId` sẵn có, tùy chọn `advisorId`) |
| `GET` | `/api/v1/students/{id}` | `ADMIN`, chính `STUDENT`, `ADVISOR` phụ trách | Chi tiết sinh viên |
| `PUT` | `/api/v1/students/{id}` | `ADMIN` | Cập nhật toàn bộ hồ sơ sinh viên |
| `PATCH` | `/api/v1/students/{id}/profile` | `ADMIN`, chính `STUDENT` | Sinh viên cập nhật trường được phép (`fullName`, `phone`) |
| `GET` | `/api/v1/students/{id}/performance` | `ADMIN`, chính `STUDENT`, `ADVISOR` phụ trách | GPA tích lũy, xu hướng theo học kỳ, môn yếu (`score < 6.5`), danh sách điểm |
| `GET` | `/api/v1/students/{id}/activities` | `ADMIN`, chính `STUDENT`, `ADVISOR` phụ trách | Lịch sử hoạt động LMS (phân trang, lọc `fromDate`, `toDate`) |
| `GET` | `/api/v1/students/{id}/predictions` | `ADMIN`, chính `STUDENT`, `ADVISOR` phụ trách | Lịch sử dự đoán/phân loại/phân cụm (mới nhất trước) |
| `GET` | `/api/v1/students/{id}/learning-paths` | `ADMIN`, chính `STUDENT`, `ADVISOR` phụ trách | Danh sách lộ trình học tập kèm mục tiêu và `%` tiến độ |

## 4. Advisor Management

| Method | Endpoint | Quyền | Mô tả |
|---|---|---|---|
| `GET` | `/api/v1/advisors` | `ADMIN` | Danh sách cố vấn (lọc `q`, `department`) |
| `POST` | `/api/v1/advisors` | `ADMIN` | Tạo cố vấn mới |
| `GET` | `/api/v1/advisors/{id}` | `ADMIN` | Chi tiết cố vấn |
| `PUT` | `/api/v1/advisors/{id}` | `ADMIN` | Cập nhật thông tin cố vấn |
| `POST` | `/api/v1/advisors/{advisorId}/assignments` | `ADMIN` | Phân công / chuyển phân công sinh viên (tự động đóng phân công cũ) |
| `DELETE` | `/api/v1/advisors/{advisorId}/assignments/{studentId}` | `ADMIN` | Hủy phân công sinh viên |
| `GET` | `/api/v1/advisors/students` | `ADVISOR`, `ADMIN` (bắt buộc `?advisorId=`) | Danh sách sinh viên được phân công (lọc `q`, `riskLevel`, `predictedClass`) |
| `GET` | `/api/v1/advisors/students/{studentId}` | `ADVISOR` phụ trách, `ADMIN` | Chi tiết học tập, dự đoán mới nhất và lộ trình của sinh viên |

## 5. Academic Data & LMS Activities

| Method | Endpoint | Quyền | Mô tả |
|---|---|---|---|
| `GET` / `POST` / `PUT` | `/api/v1/courses`, `/courses/{id}` | Read: Auth · Write: `ADMIN` | Quản lý danh mục môn học |
| `GET` / `POST` / `PUT` | `/api/v1/semesters`, `/semesters/{id}` | Read: Auth · Write: `ADMIN` | Quản lý học kỳ (`isCurrent`) |
| `GET` / `POST` / `PUT` / `DELETE` | `/api/v1/academic-records`, `/{id}` | Read: scoped · Write: `ADMIN` | Điểm số (`0-10`), GPA (`0-4`), chuyên cần (`0-100`), giờ học, hoàn thành bài tập (có audit log) |
| `GET` / `POST` / `PUT` / `DELETE` | `/api/v1/learning-activities`, `/{id}` | Read: scoped · Write: `ADMIN` | Ghi nhận hoạt động LMS theo ngày |

## 6. AI Integration, Predictions & Model Versions

| Method | Endpoint | Quyền | Mô tả |
|---|---|---|---|
| `POST` | `/api/v1/predict` | `ADMIN`, `ADVISOR` phụ trách, chính `STUDENT` (không truyền `features`) | Dự đoán nguy cơ & phân loại qua AI Service; trả `503` nếu AI Service chưa sẵn sàng (`501`/lỗi) |
| `POST` | `/api/v1/classify` | Như trên | Phân loại trình độ sinh viên qua AI Service |
| `POST` | `/api/v1/cluster` | Như trên | Phân cụm sinh viên qua AI Service (không ghi đè `riskLevel` của `PREDICTION`) |
| `GET` | `/api/v1/ai/health` | Authenticated | Kiểm tra trạng thái AI Service (`UP`/`DOWN`) |
| `GET` | `/api/v1/ai/model-info` | Authenticated | Thông tin mô hình từ AI Service và danh sách model active |
| `GET` / `POST` / `PATCH` | `/api/v1/model-versions`, `/{id}/activate` | Read: Auth · Write: `ADMIN` | Quản lý phiên bản mô hình đồng bộ MLflow |

## 7. Learning Paths & Goals

| Method | Endpoint | Quyền | Mô tả |
|---|---|---|---|
| `POST` | `/api/v1/students/{studentId}/learning-paths` | `ADMIN`, `ADVISOR` phụ trách | Tạo lộ trình học tập thủ công kèm mục tiêu |
| `POST` | `/api/v1/students/{studentId}/learning-paths/recommend` | `ADMIN`, `ADVISOR` phụ trách, chính `STUDENT` | Gọi AI Service `/recommend`, tự động lưu trữ lộ trình AI cũ (`ARCHIVED`) khi thành công |
| `PUT` / `PATCH` | `/api/v1/learning-paths/{pathId}`, `/{pathId}/status` | `ADMIN`, `ADVISOR` phụ trách | Cập nhật nội dung hoặc trạng thái lộ trình |
| `POST` | `/api/v1/learning-paths/{pathId}/goals` | `ADMIN`, `ADVISOR` phụ trách | Thêm mục tiêu mới vào lộ trình |
| `PATCH` | `/api/v1/learning-goals/{goalId}/status` | `ADMIN`, chính `STUDENT` | Cập nhật tiến độ mục tiêu (`PENDING`/`IN_PROGRESS`/`COMPLETED`), tự tính `%` và cập nhật trạng thái lộ trình cha |

## 8. Dashboards & Audit Logs

| Method | Endpoint | Quyền | Mô tả |
|---|---|---|---|
| `GET` | `/api/v1/students/me/dashboard` | `STUDENT` | Dashboard cá nhân của sinh viên đang đăng nhập |
| `GET` | `/api/v1/students/{studentId}/dashboard` | `ADMIN`, chính `STUDENT`, `ADVISOR` phụ trách | Dashboard chi tiết sinh viên |
| `GET` | `/api/v1/advisors/dashboard` | `ADVISOR`, `ADMIN` (`?advisorId=`) | Thống kê sinh viên phụ trách, phân bố trình độ/nguy cơ, danh sách nguy cơ cao, xu hướng GPA |
| `GET` | `/api/v1/admin/dashboard` | `ADMIN` | Tổng quan tài khoản, sinh viên, cố vấn, dữ liệu học tập, tình trạng Backend & AI Service, model active |
| `GET` | `/api/v1/audit-logs` | `ADMIN` | Tra cứu nhật ký thay đổi (lọc `entityType`, `action`, `actorUserId`) |
