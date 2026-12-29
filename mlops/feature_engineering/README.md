# Bước 3 – Feature Engineering

**Trách nhiệm:** Xây dựng đặc trưng học tập phục vụ 3 nhóm bài toán trong SRS: phân loại trình độ, dự đoán nguy cơ kết quả thấp và phân cụm sinh viên. Ví dụ đặc trưng dự kiến: GPA trung bình theo học kỳ, xu hướng điểm, tỷ lệ hoàn thành bài tập, mức độ tương tác LMS, thời gian học tập.

**Ràng buộc:** Không sử dụng thông tin tương lai (target leakage); mọi công thức tạo đặc trưng phải được ghi lại trong metadata thí nghiệm để phục vụ inference.

**Trạng thái Task 01:** mới khởi tạo thư mục, chưa triển khai đặc trưng cụ thể khi chưa có dataset và định nghĩa nhãn được thống nhất.
