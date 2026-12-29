# Bước 2 – Data Preprocessing

**Trách nhiệm:** Làm sạch dữ liệu đã qua validation: xử lý giá trị thiếu, chuẩn hóa/mã hóa biến phân loại, tách tập train/validation/test theo nguyên tắc tránh rò rỉ dữ liệu giữa các thời điểm dự đoán.

**Đầu vào:** dữ liệu hợp lệ từ `dataset/raw/` (sau bước `data_validation`).
**Đầu ra:** tập dữ liệu đã tiền xử lý lưu tại `dataset/processed/` kèm metadata phiên bản và tham số transform để tái sử dụng khi inference.

**Trạng thái Task 01:** mới khởi tạo thư mục, chưa triển khai script. Mọi transform phải được fit chỉ trên tập train.
