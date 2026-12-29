# Bước 5 – Model Evaluation

**Trách nhiệm:** Đánh giá mô hình trên tập validation/test bằng các chỉ số phù hợp (Accuracy, Precision, Recall, F1, ROC-AUC cho phân loại/dự đoán; Silhouette cho K-Means) đối chiếu với tiêu chí đánh giá đã thống nhất trong SRS/kế hoạch kiểm thử.

**Quy tắc promote:** Mô hình **không được tự động đưa vào production** nếu chưa vượt qua ngưỡng đánh giá và chưa được phê duyệt. Mọi quyết định phải được ghi kèm báo cáo đánh giá và phiên bản MLflow.

**Trạng thái Task 01:** mới khởi tạo thư mục, chưa thiết lập ngưỡng cụ thể hay chạy đánh giá.
