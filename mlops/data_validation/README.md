# Bước 1 – Data Validation

**Trách nhiệm:** Kiểm tra dữ liệu đầu vào từ `dataset/raw/` trước khi xử lý: schema, kiểu dữ liệu, giá trị thiếu, phạm vi điểm/chuyên cần/thời gian học, trùng lặp bản ghi sinh viên và dấu hiệu rò rỉ dữ liệu (data leakage).

**Đầu vào dự kiến:** bộ dữ liệu giáo dục có cấu trúc theo SRS (thông tin sinh viên, điểm số, kết quả học kỳ, thời gian học tập, chuyên cần, tương tác LMS, tỷ lệ hoàn thành bài tập).

**Đầu ra dự kiến:** báo cáo validation (số bản ghi hợp lệ/không hợp lệ, danh sách lỗi) và tín hiệu chấp nhận/dừng pipeline.

**Trạng thái Task 01:** mới khởi tạo thư mục, chưa triển khai script hay chạy trên dataset thực. Không tạo dữ liệu giả để chạy thử.
