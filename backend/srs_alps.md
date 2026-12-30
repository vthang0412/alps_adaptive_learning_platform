# SOFTWARE REQUIREMENTS SPECIFICATION (SRS)

## AI-POWERED ADAPTIVE LEARNING & STUDENT PERFORMANCE PREDICTION

### Hệ thống Gợi ý Lộ trình Học tập và Phân loại Trình độ Sinh viên

| Thuộc tính | Giá trị |
| :--- | :--- |
| Tên dự án | AI-Powered Adaptive Learning & Student Performance Prediction |
| Tên viết tắt | ALPS |
| Loại tài liệu | Software Requirements Specification |
| Phiên bản | 1.0 |
| Trạng thái | Initial Baseline |
| Môn học | Phát triển hệ thống thông minh |
| Quy mô nhóm | 5 thành viên |
| Backend | Java Spring Boot |
| AI Service | Python FastAPI |
| Frontend | ReactJS + Vite |
| Database | PostgreSQL |
| MLOps | MLflow, Docker, GitHub Actions |
| Deployment | Kubernetes |
| Ngôn ngữ tài liệu | Tiếng Việt |

---

## 1. INTRODUCTION – GIỚI THIỆU

### 1.1. Purpose – Mục đích tài liệu

Tài liệu SRS mô tả đầy đủ các yêu cầu chức năng, yêu cầu phi chức năng, kiến trúc, dữ liệu, giao diện và quy trình hoạt động của hệ thống ALPS.

**Mục đích:**

* Xác định phạm vi và mục tiêu dự án.
* Thống nhất yêu cầu giữa các thành viên.
* Làm cơ sở thiết kế Database, API và giao diện.
* Làm cơ sở triển khai các mô hình Machine Learning.
* Xác định tiêu chí kiểm thử và nghiệm thu.
* Làm tài liệu tham chiếu khi viết báo cáo cuối khóa.

Tất cả thành viên phải tuân thủ tài liệu này khi phát triển chức năng thuộc phạm vi được giao.

### 1.2. Project Overview – Tổng quan dự án

ALPS là hệ thống hỗ trợ phân tích kết quả học tập và đề xuất lộ trình học tập cá nhân hóa cho sinh viên bằng các thuật toán Machine Learning.

Hệ thống thu thập dữ liệu giáo dục có cấu trúc, bao gồm:

* Thông tin sinh viên.
* Điểm số các môn học.
* Kết quả học tập theo học kỳ.
* Thời gian học tập.
* Tỷ lệ chuyên cần.
* Mức độ tương tác với hệ thống LMS.
* Tỷ lệ hoàn thành bài tập.

Dựa trên dữ liệu thu thập được, hệ thống thực hiện:

1. Phân tích dữ liệu học tập.
2. Phân loại trình độ sinh viên.
3. Dự đoán nguy cơ kết quả học tập thấp.
4. Phân cụm sinh viên theo đặc điểm học tập.
5. Đề xuất lộ trình học tập phù hợp.
6. Theo dõi sự tiến bộ của sinh viên.
7. Cung cấp công cụ theo dõi cho cố vấn học tập.

### 1.3. Problem Statement – Vấn đề cần giải quyết

Các hệ thống quản lý học tập truyền thống chủ yếu lưu trữ và hiển thị điểm số, nhưng chưa thực sự hỗ trợ phân tích sâu hành vi học tập.

Những vấn đề cần giải quyết:

* Sinh viên khó xác định chính xác điểm yếu trong quá trình học.
* Sinh viên chưa có lộ trình cải thiện phù hợp với năng lực cá nhân.
* Cố vấn học tập khó theo dõi đồng thời tình hình học tập của nhiều sinh viên.
* Khó phát hiện sớm sinh viên có nguy cơ đạt kết quả thấp.
* Thiếu công cụ phân tích dữ liệu học tập dựa trên Machine Learning.

ALPS được xây dựng nhằm giải quyết những vấn đề trên.

### 1.4. Project Objectives – Mục tiêu dự án

* **O1 – Student Performance Classification:** Xây dựng hệ thống phân loại trình độ học tập sinh viên dựa trên dữ liệu giáo dục.
* **O2 – Student Performance Prediction:** Dự đoán nguy cơ kết quả học tập thấp dựa trên dữ liệu lịch sử và các đặc trưng học tập.
* **O3 – Adaptive Learning Path:** Đề xuất lộ trình học tập phù hợp với tình trạng và năng lực của từng sinh viên.
* **O4 – Academic Analytics:** Cung cấp Dashboard phân tích kết quả học tập cho sinh viên và cố vấn.
* **O5 – MLOps Automation:** Xây dựng quy trình tự động kiểm thử, huấn luyện, đánh giá và quản lý phiên bản mô hình.
* **O6 – System Deployment:** Triển khai hệ thống sử dụng Docker và Kubernetes, hỗ trợ khả năng mở rộng.

### 1.5. Project Scope – Phạm vi dự án

#### In Scope – Chức năng thuộc phạm vi

* Authentication và Authorization.
* Quản lý tài khoản và hồ sơ sinh viên.
* Quản lý dữ liệu học tập.
* Thu thập và xử lý Dataset.
* Exploratory Data Analysis.
* Feature Engineering.
* Decision Tree.
* XGBoost.
* K-Means.
* Model Evaluation.
* Student Performance Prediction.
* Student Classification.
* Learning Path Recommendation.
* Student Dashboard.
* Advisor Dashboard.
* Docker.
* CI/CD.
* MLflow.
* Kubernetes và Autoscaling.
* Testing và Monitoring cơ bản.

#### Out of Scope – Ngoài phạm vi

* Tích hợp trực tiếp hệ thống quản lý đào tạo của trường.
* Tích hợp LMS thương mại bên ngoài.
* Ứng dụng Mobile Native.
* Thanh toán học phí.
* Quản lý ký túc xá và thư viện.
* Tự động ra quyết định đình chỉ hoặc xử lý học vụ.
* AI Chatbot đa năng.
* Nhận diện khuôn mặt hoặc giám sát thi.
* Tự động thay thế quyết định của cố vấn học tập.

Các chức năng ngoài phạm vi chỉ được bổ sung khi nhóm thống nhất thay đổi SRS.

### 1.6. Definitions and Acronyms – Thuật ngữ

| Thuật ngữ | Ý nghĩa |
| :--- | :--- |
| AI | Artificial Intelligence |
| ML | Machine Learning |
| MLOps | Machine Learning Operations |
| EDA | Exploratory Data Analysis |
| ETL | Extract, Transform, Load |
| GPA | Grade Point Average |
| LMS | Learning Management System |
| API | Application Programming Interface |
| CI/CD | Continuous Integration / Continuous Deployment |
| DT | Decision Tree |
| XGBoost | Extreme Gradient Boosting |
| K-Means | Thuật toán phân cụm |
| HPA | Horizontal Pod Autoscaler |
| Model Registry | Hệ thống quản lý phiên bản mô hình |
| Learning Path | Lộ trình học tập |
| Data Leakage | Rò rỉ dữ liệu giữa các tập hoặc thời điểm dự đoán |

---

## 2. OVERALL DESCRIPTION – MÔ TẢ TỔNG QUAN

### 2.1. Product Perspective – Vị trí sản phẩm

ALPS là ứng dụng Web có kiến trúc phân tách Frontend, Backend và AI Service.

Các thành phần:

* ReactJS Web Application.
* Spring Boot Backend.
* Python FastAPI AI Service.
* PostgreSQL Database.
* MLflow Model Registry.
* Docker Container Environment.
* Kubernetes Deployment.
* GitHub Actions CI/CD.

Frontend giao tiếp với Backend thông qua REST API. Backend chịu trách nhiệm xử lý nghiệp vụ, xác thực, phân quyền và quản lý dữ liệu. AI Service chịu trách nhiệm tiền xử lý dữ liệu đầu vào cần thiết, dự đoán, phân loại và đề xuất kết quả. PostgreSQL lưu trữ dữ liệu ứng dụng và kết quả phân tích. MLflow quản lý các phiên bản mô hình.

### 2.2. User Classes and Characteristics – Các nhóm người dùng

Hệ thống có ba vai trò:

#### 2.2.1. ADMIN – Quản trị viên

**Trách nhiệm:**

* Quản lý tài khoản.
* Quản lý sinh viên.
* Quản lý cố vấn học tập.
* Quản lý dữ liệu học tập.
* Quản lý cấu hình hệ thống.
* Theo dõi tình trạng hoạt động.

**Đặc điểm:** Có kiến thức cơ bản về hệ thống quản lý và dữ liệu.

#### 2.2.2. STUDENT – Sinh viên

**Trách nhiệm:**

* Xem thông tin cá nhân.
* Theo dõi điểm số.
* Xem kết quả phân loại trình độ.
* Xem kết quả dự đoán.
* Xem lộ trình học tập.
* Theo dõi tiến độ học tập.

**Đặc điểm:** Là đối tượng sử dụng chính của hệ thống.

#### 2.2.3. ADVISOR – Cố vấn học tập

**Trách nhiệm:**

* Xem danh sách sinh viên được phân công.
* Theo dõi kết quả học tập.
* Xem phân loại trình độ.
* Xem sinh viên có nguy cơ kết quả thấp.
* Theo dõi lịch sử dự đoán.
* Xem đề xuất lộ trình học tập.
* Theo dõi sự tiến bộ của sinh viên.

**Đặc điểm:** Có quyền truy cập dữ liệu học tập của những sinh viên thuộc phạm vi được phân công.

### 2.3. Operating Environment – Môi trường hoạt động

| Thành phần | Công nghệ |
| :--- | :--- |
| Frontend | ReactJS, Vite |
| Backend | Java 21, Spring Boot |
| AI Service | Python, FastAPI |
| Database | PostgreSQL |
| ML Framework | Scikit-learn, XGBoost |
| Data Processing | Pandas, NumPy |
| Model Tracking | MLflow |
| Container | Docker |
| Container Orchestration | Kubernetes |
| CI/CD | GitHub Actions |
| API Testing | Postman |
| Unit Testing Backend | JUnit 5 |
| Frontend Testing | Vitest, React Testing Library |
| AI Testing | Pytest |
| Documentation | Swagger / OpenAPI |
| Version Control | Git, GitHub |

### 2.4. Design and Implementation Constraints – Ràng buộc

* Backend phải được xây dựng bằng Spring Boot.
* AI Service phải được triển khai riêng bằng Python.
* Frontend phải sử dụng ReactJS.
* PostgreSQL là hệ quản trị cơ sở dữ liệu chính.
* Các thành phần phải giao tiếp thông qua API được định nghĩa.
* Dữ liệu dùng huấn luyện và kiểm thử phải được phân tách.
* Không sử dụng dữ liệu tương lai làm đầu vào dự đoán quá khứ.
* Mọi kết quả AI phải có thể truy xuất phiên bản mô hình.
* Chỉ người có quyền mới được truy cập thông tin sinh viên.
* Mọi quyết định học vụ phải do người có thẩm quyền thực hiện.

### 2.5. Assumptions and Dependencies – Giả định và phụ thuộc

* Nhóm có thể sử dụng Dataset giáo dục công khai hoặc Dataset tổng hợp có kiểm soát.
* Dataset có đủ thông tin cần thiết để thử nghiệm các mô hình.
* Các trường dữ liệu có định nghĩa thống nhất.
* AI Service hoạt động độc lập với Backend.
* Các thành viên có môi trường phát triển phù hợp.
* Các mô hình Machine Learning được huấn luyện trước khi đưa vào môi trường triển khai.
* Kubernetes được triển khai trên môi trường phù hợp với tài nguyên nhóm.

---

## 3. SYSTEM REQUIREMENTS – YÊU CẦU HỆ THỐNG

### 3.1. Functional Requirements – Yêu cầu chức năng

#### FR-01: Authentication – Xác thực

Hệ thống phải hỗ trợ đăng nhập bằng tài khoản đã được cấp.

* **FR-01.1:** Người dùng có thể đăng nhập bằng email/username và mật khẩu.
* **FR-01.2:** Hệ thống xác thực thông tin tài khoản.
* **FR-01.3:** Hệ thống phát hành JWT khi đăng nhập thành công.
* **FR-01.4:** Hệ thống từ chối đăng nhập khi thông tin không hợp lệ.
* **FR-01.5:** Hệ thống hỗ trợ đăng xuất.
* **FR-01.6:** Hệ thống kiểm tra trạng thái tài khoản.
* **FR-01.7:** Hệ thống tự động hết hạn phiên xác thực theo cấu hình.

#### FR-02: Authorization – Phân quyền

* **FR-02.1:** ADMIN có quyền quản trị hệ thống.
* **FR-02.2:** STUDENT chỉ được truy cập dữ liệu của bản thân.
* **FR-02.3:** ADVISOR chỉ được xem dữ liệu sinh viên được phân công.
* **FR-02.4:** Hệ thống phải kiểm tra quyền ở Backend.
* **FR-02.5:** Người dùng không được truy cập API vượt quá quyền hạn.

#### FR-03: Student Management – Quản lý sinh viên

* **FR-03.1:** ADMIN có thể tạo tài khoản sinh viên.
* **FR-03.2:** ADMIN có thể cập nhật thông tin sinh viên.
* **FR-03.3:** ADMIN có thể xem danh sách sinh viên.
* **FR-03.4:** ADMIN có thể tìm kiếm sinh viên.
* **FR-03.5:** ADMIN có thể cập nhật trạng thái tài khoản.
* **FR-03.6:** STUDENT có thể xem hồ sơ cá nhân.
* **FR-03.7:** STUDENT có thể cập nhật các trường thông tin được phép.

#### FR-04: Advisor Management – Quản lý cố vấn

* **FR-04.1:** ADMIN có thể tạo tài khoản cố vấn.
* **FR-04.2:** ADMIN có thể phân công sinh viên cho cố vấn.
* **FR-04.3:** ADMIN có thể thay đổi phân công.
* **FR-04.4:** ADVISOR có thể xem danh sách sinh viên được phân công.
* **FR-04.5:** ADVISOR có thể xem hồ sơ học tập của sinh viên được phân công.

#### FR-05: Academic Data Management – Quản lý dữ liệu học tập

* **FR-05.1:** Hệ thống lưu trữ thông tin điểm số.
* **FR-05.2:** Hệ thống lưu trữ GPA.
* **FR-05.3:** Hệ thống lưu trữ tỷ lệ chuyên cần.
* **FR-05.4:** Hệ thống lưu trữ thời gian học.
* **FR-05.5:** Hệ thống lưu trữ tỷ lệ hoàn thành bài tập.
* **FR-05.6:** Hệ thống lưu trữ dữ liệu tương tác LMS.
* **FR-05.7:** ADMIN có thể nhập hoặc cập nhật dữ liệu học tập.
* **FR-05.8:** Hệ thống kiểm tra tính hợp lệ của dữ liệu.
* **FR-05.9:** Hệ thống lưu lịch sử thay đổi dữ liệu quan trọng.

#### FR-06: Data Processing – Xử lý dữ liệu

* **FR-06.1:** Hệ thống hỗ trợ nhập Dataset.
* **FR-06.2:** Hệ thống kiểm tra cấu trúc dữ liệu.
* **FR-06.3:** Hệ thống phát hiện dữ liệu thiếu.
* **FR-06.4:** Hệ thống xử lý dữ liệu trùng lặp.
* **FR-06.5:** Hệ thống xử lý ngoại lệ theo quy tắc được xác định.
* **FR-06.6:** Hệ thống chuẩn hóa dữ liệu đầu vào.
* **FR-06.7:** Hệ thống tạo Feature phục vụ huấn luyện.
* **FR-06.8:** Hệ thống lưu lại kết quả xử lý và thống kê chất lượng dữ liệu.

#### FR-07: Student Performance Classification – Phân loại trình độ

* **FR-07.1:** Hệ thống sử dụng Decision Tree để phân loại.
* **FR-07.2:** Hệ thống sử dụng XGBoost để phân loại.
* **FR-07.3:** Hệ thống sử dụng K-Means để phân cụm.
* **FR-07.4:** Hệ thống có thể kết hợp kết quả phân cụm với thuật toán phân loại.
* **FR-07.5:** Hệ thống trả về nhãn trình độ.
* **FR-07.6:** Hệ thống hiển thị thông tin giải thích cơ bản.
* **FR-07.7:** Hệ thống lưu lịch sử phân loại.
* **FR-07.8:** Hệ thống ghi nhận phiên bản mô hình đã sử dụng.

Nhãn phân loại dự kiến:

* Beginner / Yếu.
* Average / Trung bình.
* Good / Khá.
* Excellent / Giỏi.

> Ngưỡng GPA và cách ánh xạ nhãn phải được xác định dựa trên thang điểm, dữ liệu thực nghiệm và quy định học thuật được lựa chọn. Không được mặc định các ngưỡng khi chưa thống nhất.

#### FR-08: Student Performance Prediction – Dự đoán kết quả

* **FR-08.1:** Hệ thống tiếp nhận dữ liệu học tập của sinh viên.
* **FR-08.2:** Hệ thống sử dụng mô hình đã huấn luyện để dự đoán.
* **FR-08.3:** Hệ thống trả về kết quả dự đoán.
* **FR-08.4:** Hệ thống đánh giá mức nguy cơ kết quả học tập thấp.
* **FR-08.5:** Hệ thống lưu kết quả dự đoán.
* **FR-08.6:** Hệ thống ghi nhận thời gian dự đoán.
* **FR-08.7:** Hệ thống ghi nhận phiên bản mô hình.
* **FR-08.8:** Hệ thống cho phép xem lịch sử dự đoán.

Các mức nguy cơ dự kiến:

| Mức | Ý nghĩa |
| :--- | :--- |
| LOW | Nguy cơ thấp |
| MEDIUM | Nguy cơ trung bình |
| HIGH | Nguy cơ cao |

> Các ngưỡng phải được xác định trong quá trình xây dựng và đánh giá mô hình. Kết quả dự đoán chỉ mang tính hỗ trợ, không phải kết luận chính thức về năng lực hoặc kết quả tương lai của sinh viên.

#### FR-09: Learning Path Recommendation – Đề xuất lộ trình

* **FR-09.1:** Hệ thống sử dụng kết quả phân loại và dự đoán để đề xuất lộ trình.
* **FR-09.2:** Hệ thống xác định các môn học hoặc kỹ năng cần cải thiện.
* **FR-09.3:** Hệ thống đề xuất mục tiêu học tập.
* **FR-09.4:** Hệ thống đề xuất hoạt động học tập.
* **FR-09.5:** Hệ thống cung cấp lý do cho từng đề xuất.
* **FR-09.6:** Sinh viên có thể xem lộ trình cá nhân.
* **FR-09.7:** Sinh viên có thể cập nhật trạng thái hoàn thành mục tiêu.
* **FR-09.8:** Hệ thống ghi nhận tiến độ học tập.
* **FR-09.9:** Hệ thống có thể cập nhật đề xuất khi dữ liệu học tập thay đổi.

Mỗi Learning Path phải có:

* Tên mục tiêu.
* Mô tả mục tiêu.
* Kỹ năng hoặc môn học cần cải thiện.
* Hoạt động đề xuất.
* Mức độ ưu tiên.
* Thời hạn dự kiến.
* Trạng thái hoàn thành.
* Lý do đề xuất.

#### FR-10: Student Dashboard – Dashboard sinh viên

* **FR-10.1:** Hiển thị thông tin tổng quan.
* **FR-10.2:** Hiển thị GPA.
* **FR-10.3:** Hiển thị biểu đồ kết quả học tập.
* **FR-10.4:** Hiển thị trình độ hiện tại.
* **FR-10.5:** Hiển thị mức nguy cơ dự đoán.
* **FR-10.6:** Hiển thị các môn học cần cải thiện.
* **FR-10.7:** Hiển thị Learning Path.
* **FR-10.8:** Hiển thị tiến độ hoàn thành mục tiêu.
* **FR-10.9:** Hiển thị lịch sử kết quả phân tích.

#### FR-11: Advisor Dashboard – Dashboard cố vấn

* **FR-11.1:** Hiển thị số lượng sinh viên được phân công.
* **FR-11.2:** Hiển thị thống kê trình độ sinh viên.
* **FR-11.3:** Hiển thị số lượng sinh viên theo mức nguy cơ.
* **FR-11.4:** Hiển thị danh sách sinh viên có nguy cơ cao.
* **FR-11.5:** Cho phép tìm kiếm sinh viên.
* **FR-11.6:** Cho phép xem chi tiết kết quả học tập.
* **FR-11.7:** Cho phép xem lịch sử dự đoán.
* **FR-11.8:** Cho phép xem Learning Path của sinh viên.
* **FR-11.9:** Hiển thị xu hướng tiến bộ theo thời gian.

#### FR-12: Admin Dashboard – Dashboard quản trị

* **FR-12.1:** Hiển thị số lượng tài khoản.
* **FR-12.2:** Hiển thị thống kê sinh viên.
* **FR-12.3:** Quản lý dữ liệu học tập.
* **FR-12.4:** Quản lý phân công cố vấn.
* **FR-12.5:** Theo dõi tình trạng hoạt động hệ thống.
* **FR-12.6:** Theo dõi trạng thái AI Service.
* **FR-12.7:** Xem thông tin phiên bản mô hình đang sử dụng.

#### FR-13: AI Service Management – Quản lý AI Service

* **FR-13.1:** Backend có thể gửi dữ liệu đến AI Service.
* **FR-13.2:** AI Service trả kết quả theo API Contract.
* **FR-13.3:** AI Service kiểm tra dữ liệu đầu vào.
* **FR-13.4:** AI Service trả lỗi khi dữ liệu không hợp lệ.
* **FR-13.5:** AI Service sử dụng phiên bản mô hình đã được phê duyệt.
* **FR-13.6:** AI Service hỗ trợ kiểm tra tình trạng hoạt động.
* **FR-13.7:** Hệ thống có cơ chế xử lý khi AI Service không khả dụng.

#### FR-14: MLOps Pipeline

* **FR-14.1:** Hệ thống quản lý source code bằng Git.
* **FR-14.2:** GitHub Actions tự động chạy kiểm thử.
* **FR-14.3:** Pipeline kiểm tra chất lượng dữ liệu.
* **FR-14.4:** Pipeline hỗ trợ huấn luyện mô hình.
* **FR-14.5:** Pipeline đánh giá kết quả mô hình.
* **FR-14.6:** Pipeline lưu thông tin thí nghiệm.
* **FR-14.7:** MLflow lưu trữ thông tin phiên bản mô hình.
* **FR-14.8:** Chỉ mô hình đạt tiêu chí nghiệm thu mới được đưa vào triển khai.
* **FR-14.9:** Hệ thống hỗ trợ quay lại phiên bản mô hình trước đó.
* **FR-14.10:** Docker đóng gói các thành phần.
* **FR-14.11:** Kubernetes triển khai các thành phần.
* **FR-14.12:** Kubernetes hỗ trợ tự động mở rộng khi đáp ứng điều kiện cấu hình.

#### FR-15: Monitoring and Logging

* **FR-15.1:** Ghi nhận lỗi Backend.
* **FR-15.2:** Ghi nhận lỗi AI Service.
* **FR-15.3:** Ghi nhận thời gian xử lý API.
* **FR-15.4:** Ghi nhận trạng thái các dịch vụ.
* **FR-15.5:** Theo dõi tài nguyên hệ thống.
* **FR-15.6:** Theo dõi tình trạng triển khai.

---

## 4. NON-FUNCTIONAL REQUIREMENTS – YÊU CẦU PHI CHỨC NĂNG

### 4.1. Performance – Hiệu năng

| ID | Yêu cầu | Tiêu chí mục tiêu |
| :--- | :--- | :--- |
| NFR-P01 | Thời gian phản hồi API thông thường | P95 ≤ 2 giây |
| NFR-P02 | Thời gian phản hồi Dashboard | ≤ 3 giây với dữ liệu thử nghiệm |
| NFR-P03 | Thời gian dự đoán AI | ≤ 5 giây với mô hình đã nạp |
| NFR-P04 | Truy vấn dữ liệu | Có phân trang đối với danh sách lớn |
| NFR-P05 | Tài nguyên | Không gây tiêu thụ tài nguyên bất thường |

Các ngưỡng được đánh giá trong môi trường thử nghiệm được thống nhất trước.

### 4.2. Security – Bảo mật

* **NFR-S01:** Mật khẩu phải được hash bằng BCrypt hoặc thuật toán an toàn tương đương.
* **NFR-S02:** Sử dụng JWT để xác thực.
* **NFR-S03:** Phân quyền ở phía Backend.
* **NFR-S04:** Không trả thông tin nhạy cảm trong API.
* **NFR-S05:** Bảo vệ các API quản trị.
* **NFR-S06:** Chống SQL Injection bằng truy vấn tham số hóa.
* **NFR-S07:** Kiểm tra dữ liệu đầu vào.
* **NFR-S08:** Không lưu API Key hoặc mật khẩu trong GitHub.
* **NFR-S09:** Cấu hình CORS phù hợp.
* **NFR-S10:** Chỉ cố vấn được phân công mới được xem dữ liệu sinh viên tương ứng.

### 4.3. Reliability – Độ tin cậy

* **NFR-R01:** Hệ thống phải kiểm tra tình trạng hoạt động của các service.
* **NFR-R02:** Lỗi AI Service không được làm sập toàn bộ Backend.
* **NFR-R03:** Các thao tác cập nhật dữ liệu phải đảm bảo tính nhất quán.
* **NFR-R04:** Kết quả AI phải được lưu cùng phiên bản mô hình.
* **NFR-R05:** Hệ thống phải xử lý trường hợp không có dữ liệu dự đoán.
* **NFR-R06:** Có cơ chế backup và phục hồi Database ở mức phù hợp.

### 4.4. Scalability – Khả năng mở rộng

* **NFR-SC01:** Frontend, Backend và AI Service phải có khả năng triển khai độc lập.
* **NFR-SC02:** Backend phải hỗ trợ mở rộng nhiều instance.
* **NFR-SC03:** AI Service phải hỗ trợ mở rộng nhiều instance khi cần.
* **NFR-SC04:** Database có thể được nâng cấp cấu hình.
* **NFR-SC05:** Kubernetes hỗ trợ Horizontal Pod Autoscaling.

### 4.5. Maintainability – Khả năng bảo trì

* **NFR-M01:** Source code được tổ chức theo module.
* **NFR-M02:** API có tài liệu Swagger/OpenAPI.
* **NFR-M03:** Các module có kiểm thử.
* **NFR-M04:** Code có quy ước đặt tên thống nhất.
* **NFR-M05:** Các cấu hình môi trường được tách riêng.
* **NFR-M06:** Có tài liệu hướng dẫn cài đặt và chạy dự án.

### 4.6. Usability – Khả năng sử dụng

* **NFR-U01:** Giao diện dễ sử dụng.
* **NFR-U02:** Hỗ trợ tiếng Việt.
* **NFR-U03:** Có thông báo lỗi rõ ràng.
* **NFR-U04:** Dashboard trực quan.
* **NFR-U05:** Responsive trên Desktop và Tablet.
* **NFR-U06:** Biểu đồ có chú thích và đơn vị rõ ràng.

### 4.7. AI Model Quality – Chất lượng mô hình

* **NFR-AI01:** Có quy trình đánh giá mô hình rõ ràng.
* **NFR-AI02:** Có thể tái lập thí nghiệm với cùng dữ liệu và cấu hình.
* **NFR-AI03:** Không có Data Leakage.
* **NFR-AI04:** Có báo cáo Precision, Recall, F1-score.
* **NFR-AI05:** Có báo cáo Silhouette Score đối với K-Means.
* **NFR-AI06:** Có thể so sánh các phiên bản mô hình.
* **NFR-AI07:** Có thể giải thích cơ bản kết quả dự đoán.
* **NFR-AI08:** Mô hình không được tự động thay thế quyết định học vụ của con người.

---

## 5. SYSTEM ARCHITECTURE – KIẾN TRÚC HỆ THỐNG

### 5.1. Architecture Overview

Áp dụng kiến trúc phân tách Frontend, Backend và AI Microservice.

Các thành phần:

1. Presentation Layer.
2. Backend Application Layer.
3. AI/ML Service Layer.
4. Data Layer.
5. MLOps Layer.
6. Infrastructure Layer.

### 5.2. Component Architecture

#### Frontend

ReactJS chịu trách nhiệm:

* Hiển thị giao diện.
* Xác thực người dùng ở mức giao diện.
* Gọi REST API.
* Hiển thị kết quả dự đoán.
* Hiển thị Dashboard và Learning Path.

#### Backend

Spring Boot chịu trách nhiệm:

* Authentication.
* Authorization.
* Business Logic.
* Student Management.
* Academic Data Management.
* Advisor Management.
* Giao tiếp AI Service.
* Lưu kết quả AI.
* Cung cấp REST API.

#### AI Service

FastAPI chịu trách nhiệm:

* Data Validation.
* Feature Transformation.
* Model Loading.
* Model Prediction.
* Student Classification.
* K-Means Clustering.
* Learning Recommendation.
* Model Version Identification.

#### Database

PostgreSQL lưu trữ:

* Users.
* Students.
* Advisors.
* Courses.
* Academic Records.
* Learning Activities.
* Predictions.
* Learning Paths.
* Learning Goals.
* Model Metadata.

#### MLOps

MLflow quản lý:

* Experiments.
* Parameters.
* Metrics.
* Artifacts.
* Model Versions.

GitHub Actions tự động hóa:

* Code Testing.
* Build.
* Data Validation.
* Model Evaluation.
* Docker Image Build.
* Deployment.

### 5.3. System Workflow

#### Workflow 1: Student Performance Prediction

 1. Sinh viên đăng nhập.
 2. Frontend gửi yêu cầu đến Backend.
 3. Backend xác thực và kiểm tra quyền.
 4. Backend truy xuất dữ liệu học tập.
 5. Backend gửi dữ liệu đến AI Service.
 6. AI Service kiểm tra dữ liệu.
 7. AI Service thực hiện Feature Transformation.
 8. Mô hình Machine Learning tạo dự đoán.
 9. AI Service trả kết quả cho Backend.
10. Backend lưu lịch sử dự đoán.
11. Frontend hiển thị kết quả.

#### Workflow 2: Learning Path Recommendation

1. Hệ thống lấy dữ liệu học tập của sinh viên.
2. AI Service nhận kết quả phân loại và dự đoán.
3. Hệ thống xác định các điểm yếu.
4. Recommendation Engine áp dụng quy tắc đề xuất.
5. Hệ thống tạo Learning Path.
6. Backend lưu Learning Path.
7. Frontend hiển thị cho sinh viên.
8. Sinh viên cập nhật trạng thái mục tiêu.
9. Hệ thống ghi nhận tiến độ.

#### Workflow 3: MLOps Pipeline

 1. Developer push code lên GitHub.
 2. GitHub Actions được kích hoạt.
 3. Chạy Unit Tests.
 4. Chạy Integration Tests.
 5. Kiểm tra chất lượng dữ liệu.
 6. Huấn luyện hoặc đánh giá mô hình khi pipeline ML được kích hoạt.
 7. Lưu metrics và artifacts vào MLflow.
 8. Kiểm tra tiêu chí nghiệm thu mô hình.
 9. Build Docker Image.
10. Deploy vào môi trường thử nghiệm.
11. Kiểm tra Health Check.
12. Promote phiên bản đạt yêu cầu lên môi trường triển khai.

---

## 6. DATA REQUIREMENTS – YÊU CẦU DỮ LIỆU

### 6.1. Data Sources

Dữ liệu được lấy từ:

* Dataset giáo dục công khai.
* Dataset được nhóm tự xây dựng.
* Dataset tổng hợp phục vụ thử nghiệm.
* Dữ liệu nhập từ hệ thống.

Nguồn dữ liệu phải được ghi rõ trong báo cáo dự án. Không được tuyên bố Dataset là dữ liệu thực tế của một trường đại học nếu chưa có nguồn xác minh.

### 6.2. Student Data

| Trường | Kiểu dữ liệu | Mô tả |
| :--- | :--- | :--- |
| student_id | UUID / BIGINT | ID sinh viên |
| student_code | VARCHAR | Mã sinh viên |
| full_name | VARCHAR | Họ tên |
| email | VARCHAR | Email |
| major | VARCHAR | Ngành học |
| enrollment_year | INTEGER | Năm nhập học |
| advisor_id | UUID / BIGINT | Cố vấn phụ trách |

### 6.3. Academic Data

| Trường | Kiểu dữ liệu | Mô tả |
| :--- | :--- | :--- |
| academic_id | BIGINT | ID bản ghi |
| student_id | BIGINT | Sinh viên |
| course_id | BIGINT | Môn học |
| semester | VARCHAR | Học kỳ |
| score | DECIMAL | Điểm số |
| attendance_rate | DECIMAL | Tỷ lệ chuyên cần |
| study_hours | DECIMAL | Thời gian học |
| assignment_completion | DECIMAL | Tỷ lệ hoàn thành bài tập |
| recorded_at | TIMESTAMP | Thời gian ghi nhận |

### 6.4. LMS Activity Data

| Trường | Kiểu dữ liệu | Mô tả |
| :--- | :--- | :--- |
| activity_id | BIGINT | ID hoạt động |
| student_id | BIGINT | Sinh viên |
| login_count | INTEGER | Số lần đăng nhập |
| resource_views | INTEGER | Số tài nguyên đã xem |
| quiz_attempts | INTEGER | Số lần làm bài |
| active_minutes | INTEGER | Thời gian hoạt động |
| activity_date | DATE | Ngày hoạt động |

### 6.5. Prediction Data

| Trường | Kiểu dữ liệu | Mô tả |
| :--- | :--- | :--- |
| prediction_id | BIGINT | ID dự đoán |
| student_id | BIGINT | Sinh viên |
| predicted_class | VARCHAR | Nhãn dự đoán |
| risk_level | VARCHAR | Mức nguy cơ |
| confidence_score | DECIMAL | Độ tin cậy nếu mô hình hỗ trợ |
| model_version | VARCHAR | Phiên bản mô hình |
| predicted_at | TIMESTAMP | Thời gian dự đoán |

### 6.6. Learning Path Data

| Trường | Kiểu dữ liệu | Mô tả |
| :--- | :--- | :--- |
| path_id | BIGINT | ID lộ trình |
| student_id | BIGINT | Sinh viên |
| title | VARCHAR | Tên lộ trình |
| description | TEXT | Mô tả |
| priority | VARCHAR | Mức ưu tiên |
| start_date | DATE | Ngày bắt đầu |
| end_date | DATE | Ngày kết thúc |
| status | VARCHAR | Trạng thái |

### 6.7. Data Quality Requirements

* Không để trùng bản ghi theo khóa định danh.
* Không chấp nhận GPA vượt ngoài thang điểm quy định.
* Tỷ lệ chuyên cần phải nằm trong khoảng hợp lệ.
* Thời gian học không được âm.
* Không sử dụng thông tin tương lai để dự đoán kết quả quá khứ.
* Không để dữ liệu Train và Test bị trùng lặp sinh viên nếu mục tiêu đánh giá là khả năng tổng quát hóa sang sinh viên chưa từng thấy.
* Các trường thiếu phải được xử lý theo chiến lược được ghi nhận.
* Các nhãn mục tiêu phải có định nghĩa nhất quán.

---

## 7. MACHINE LEARNING REQUIREMENTS – YÊU CẦU MÔ HÌNH AI

### 7.1. Decision Tree

**Mục đích:** Phân loại trình độ sinh viên dựa trên các đặc trưng học tập.

**Đầu vào:**

* GPA.
* Attendance Rate.
* Study Hours.
* Assignment Completion.
* LMS Activity.
* Các đặc trưng hợp lệ khác.

**Đầu ra:**

* Nhãn phân loại.
* Đường đi quyết định hoặc các yếu tố giải thích cơ bản.

### 7.2. XGBoost

**Mục đích:** Xây dựng mô hình phân loại hoặc dự đoán kết quả học tập.

**Yêu cầu:**

* Huấn luyện trên dữ liệu Train.
* Tối ưu tham số bằng Validation hoặc Cross-validation phù hợp.
* Đánh giá trên Test độc lập.
* So sánh với Decision Tree.
* Lưu mô hình và cấu hình huấn luyện.

### 7.3. K-Means

**Mục đích:** Phân cụm sinh viên dựa trên các đặc trưng học tập.

**Các bước:**

1. Chọn Feature.
2. Chuẩn hóa dữ liệu.
3. Xác định số lượng cụm.
4. Huấn luyện K-Means.
5. Đánh giá cụm.
6. Phân tích đặc điểm từng cụm.
7. Đặt tên cụm dựa trên kết quả phân tích.

**Metrics:**

* Silhouette Score.
* Davies-Bouldin Index.
* Inertia.

### 7.4. K-Means + Classification

**Mục đích:** Kết hợp kết quả phân cụm với mô hình phân loại.

**Quy trình:**

1. K-Means phân nhóm sinh viên.
2. Phân tích đặc trưng của các cụm.
3. Sử dụng Cluster Label làm một Feature bổ sung nếu có cơ sở.
4. Huấn luyện mô hình phân loại.
5. Đánh giá kết quả.
6. So sánh với mô hình không sử dụng Cluster Feature.

> Cluster Label phải được tạo từ quy trình fit hợp lệ trên dữ liệu huấn luyện. Không được dùng nhãn cụm tạo từ toàn bộ dữ liệu trước khi chia Train/Test.

### 7.5. Model Evaluation

* **Đối với Classification:** Accuracy, Precision, Recall, F1-score, Confusion Matrix.
* **Đối với Clustering:** Silhouette Score, Davies-Bouldin Index, Inertia.
* **Đối với dự đoán xác suất:** Kiểm tra Calibration nếu hệ thống sử dụng xác suất để đưa ra mức nguy cơ.

### 7.6. Model Selection

Mô hình cuối cùng không được lựa chọn chỉ dựa trên Accuracy.

Cần xem xét:

* F1-score.
* Recall của nhóm sinh viên có nguy cơ cao.
* Khả năng tổng quát hóa.
* Mức độ giải thích.
* Chi phí suy luận.
* Khả năng triển khai.

Ngưỡng chất lượng mục tiêu phải được xác định sau khi đánh giá Dataset thực tế. Nếu mô hình không đạt tiêu chí, hệ thống phải ghi nhận kết quả và không được tuyên bố mô hình có chất lượng cao.

### 7.7. Explainability

Hệ thống cần hiển thị các yếu tố ảnh hưởng đến kết quả phân loại hoặc dự đoán.

Ví dụ:

* GPA giảm.
* Tỷ lệ chuyên cần thấp.
* Thời gian học giảm.
* Tỷ lệ hoàn thành bài tập thấp.

Có thể sử dụng Feature Importance hoặc SHAP nếu phù hợp. Các yếu tố giải thích không được trình bày như quan hệ nhân quả đã được chứng minh.

---

## 8. DATABASE REQUIREMENTS – YÊU CẦU CƠ SỞ DỮ LIỆU

### 8.1. Main Entities

Các bảng dự kiến:

* `users`
* `roles`
* `students`
* `advisors`
* `advisor_students`
* `courses`
* `semesters`
* `academic_records`
* `learning_activities`
* `predictions`
* `learning_paths`
* `learning_goals`
* `model_versions`
* `audit_logs`

### 8.2. Main Relationships

* Một User có một Role chính.
* Một Student liên kết với một User.
* Một Advisor liên kết với một User.
* Một Advisor có thể phụ trách nhiều Student.
* Một Student có nhiều Academic Records.
* Một Course có nhiều Academic Records.
* Một Student có nhiều Learning Activities.
* Một Student có nhiều Predictions.
* Một Student có nhiều Learning Paths.
* Một Learning Path có nhiều Learning Goals.
* Một Model Version có thể được sử dụng trong nhiều Predictions.

### 8.3. Database Constraints

* Primary Key cho mỗi bảng.
* Foreign Key cho quan hệ.
* Unique Constraint cho email và mã sinh viên.
* NOT NULL cho dữ liệu bắt buộc.
* Check Constraint cho các giá trị có giới hạn.
* Index cho các trường thường xuyên truy vấn.
* Timestamp cho các dữ liệu cần theo dõi lịch sử.

---

## 9. API REQUIREMENTS – ĐẶC TẢ API

API sử dụng REST, JSON và JWT.

**Base URL:** `/api/v1`

### 9.1. Authentication API

| Method | Endpoint | Chức năng |
| :--- | :--- | :--- |
| POST | `/auth/login` | Đăng nhập |
| POST | `/auth/logout` | Đăng xuất |
| GET | `/auth/me` | Thông tin người dùng hiện tại |

### 9.2. Student API

| Method | Endpoint | Chức năng |
| :--- | :--- | :--- |
| GET | `/students` | Danh sách sinh viên |
| GET | `/students/{id}` | Chi tiết sinh viên |
| POST | `/students` | Tạo sinh viên |
| PUT | `/students/{id}` | Cập nhật sinh viên |
| GET | `/students/{id}/performance` | Kết quả học tập |
| GET | `/students/{id}/predictions` | Lịch sử dự đoán |
| GET | `/students/{id}/learning-paths` | Lộ trình học tập |

### 9.3. Advisor API

| Method | Endpoint | Chức năng |
| :--- | :--- | :--- |
| GET | `/advisors/students` | Danh sách sinh viên được phân công |
| GET | `/advisors/dashboard` | Dashboard cố vấn |
| GET | `/advisors/students/{id}` | Thông tin sinh viên |

### 9.4. AI API

Các endpoint thuộc AI Service.

| Method | Endpoint | Chức năng |
| :--- | :--- | :--- |
| GET | `/health` | Kiểm tra hoạt động |
| POST | `/predict` | Dự đoán kết quả |
| POST | `/classify` | Phân loại trình độ |
| POST | `/cluster` | Phân cụm sinh viên |
| POST | `/recommend` | Đề xuất Learning Path |
| GET | `/model/info` | Thông tin mô hình |

### 9.5. Prediction API Example

**Request:** `POST /api/v1/predict`

```json
{
  "studentId": 1001,
  "features": {
    "gpa": 2.4,
    "attendanceRate": 65.0,
    "studyHours": 5.0,
    "assignmentCompletion": 60.0,
    "lmsActivity": 20
  }
}
```

**Response:**

```json
{
  "studentId": 1001,
  "predictedClass": "AVERAGE",
  "riskLevel": "HIGH",
  "modelVersion": "1.0.0",
  "explanations": [
    "Attendance rate is below the target",
    "Assignment completion is low"
  ],
  "predictedAt": "2026-11-27T10:00:00Z"
}
```

> Đây là ví dụ minh họa cấu trúc API, không phải kết quả dự đoán thực nghiệm.

### 9.6. Learning Path API Example

**Request:** `GET /api/v1/students/1001/learning-paths`

```json
{
  "studentId": 1001,
  "learningPaths": [
    {
      "title": "Improve Academic Performance",
      "description": "Improve study consistency and course results",
      "priority": "HIGH",
      "goals": [
        {
          "title": "Improve attendance",
          "status": "IN_PROGRESS"
        },
        {
          "title": "Complete assignments",
          "status": "PENDING"
        }
      ]
    }
  ]
}
```

---

## 10. USER INTERFACE REQUIREMENTS – YÊU CẦU GIAO DIỆN

### 10.1. Login Page

* Nhập email/username.
* Nhập mật khẩu.
* Hiển thị thông báo lỗi.
* Điều hướng theo Role.

### 10.2. Student Dashboard

* Student Profile.
* GPA Overview.
* Academic Performance Chart.
* Performance Classification.
* Risk Assessment.
* Learning Path.
* Learning Progress.
* Recent Activities.

### 10.3. Advisor Dashboard

* Total Assigned Students.
* Performance Distribution.
* Risk Distribution.
* High-Risk Students.
* Student Search.
* Student Performance Details.
* Prediction History.

### 10.4. Admin Dashboard

* Total Students.
* Total Advisors.
* User Management.
* Student Management.
* Advisor Assignment.
* Dataset Management.
* Model Information.
* System Status.

### 10.5. Learning Path Page

* Learning Objectives.
* Recommended Activities.
* Priority.
* Deadline.
* Progress.
* Completion Status.

---

## 11. DEVOPS AND MLOPS REQUIREMENTS

### 11.1. Docker

Mỗi service phải có Dockerfile phù hợp:

* `frontend`
* `backend`
* `ai-service`
* `postgres`
* `mlflow`

Docker Compose được sử dụng để chạy môi trường phát triển và tích hợp.

### 11.2. CI/CD

Pipeline phải bao gồm:

**CI**

* Checkout source code.
* Setup environment.
* Install dependencies.
* Run Unit Tests.
* Run Integration Tests.
* Run Code Quality Checks.
* Validate Dataset khi pipeline ML được kích hoạt.

**ML Pipeline**

* Load Dataset.
* Data Validation.
* Feature Engineering.
* Model Training.
* Model Evaluation.
* Log Metrics.
* Register Model nếu đạt tiêu chí.

**CD**

* Build Docker Images.
* Push Images lên Container Registry.
* Deploy ứng dụng.
* Run Health Checks.
* Verify Deployment.

> Không tự động triển khai mô hình chưa vượt qua tiêu chí đánh giá.

### 11.3. MLflow

MLflow phải quản lý:

* Experiment Name.
* Model Parameters.
* Evaluation Metrics.
* Dataset Version.
* Model Artifacts.
* Model Version.
* Training Timestamp.

### 11.4. Kubernetes

Các thành phần triển khai:

* Frontend Deployment.
* Backend Deployment.
* AI Service Deployment.
* PostgreSQL StatefulSet hoặc dịch vụ Database phù hợp.
* Service.
* ConfigMap.
* Secret.
* Ingress.
* Horizontal Pod Autoscaler.

Yêu cầu:

* Health Check.
* Resource Requests.
* Resource Limits.
* Readiness Probe.
* Liveness Probe.
* HPA theo CPU hoặc metric phù hợp.

> Đối với Database, không được tùy tiện tăng số replica của PostgreSQL độc lập mà không có kiến trúc replication phù hợp.

### 11.5. Monitoring

Theo dõi:

* CPU Usage.
* Memory Usage.
* API Response Time.
* Error Rate.
* Service Availability.
* Pod Status.
* Model Version.

Prometheus và Grafana là các công cụ được đề xuất.

---

## 12. TESTING REQUIREMENTS – YÊU CẦU KIỂM THỬ

### 12.1. Unit Testing

* **Backend:** Authentication, Authorization, Student Service, Academic Service, Prediction Service.
* **AI:** Data Validation, Feature Transformation, Model Loading, Prediction, Classification, Recommendation.
* **Frontend:** Login Component, Dashboard Component, Chart Component, Learning Path Component.

### 12.2. Integration Testing

* Frontend kết nối Backend.
* Backend kết nối PostgreSQL.
* Backend kết nối AI Service.
* AI Service tải được Model.
* Backend lưu được kết quả Prediction.
* Learning Path được tạo và truy xuất đúng.

### 12.3. Model Testing

* Kiểm tra dữ liệu đầu vào.
* Kiểm tra dữ liệu thiếu.
* Kiểm tra dữ liệu ngoài phạm vi.
* Kiểm tra kết quả dự đoán.
* Kiểm tra mô hình trên tập Test.
* Kiểm tra Data Leakage.
* Kiểm tra khả năng tái lập.

### 12.4. Security Testing

* Đăng nhập sai.
* JWT hết hạn.
* Truy cập sai Role.
* Sinh viên truy cập dữ liệu người khác.
* Cố vấn truy cập sinh viên không được phân công.
* SQL Injection.
* Dữ liệu đầu vào không hợp lệ.

### 12.5. Performance Testing

* Kiểm tra thời gian phản hồi API.
* Kiểm tra thời gian dự đoán.
* Kiểm tra nhiều yêu cầu đồng thời.
* Kiểm tra tài nguyên khi tải tăng.
* Kiểm tra khả năng Autoscaling.

### 12.6. Acceptance Testing

Sản phẩm chỉ được xem là hoàn thành khi:

* Các chức năng chính hoạt động.
* Người dùng đăng nhập và phân quyền đúng.
* Dashboard hiển thị dữ liệu hợp lệ.
* Các mô hình có kết quả đánh giá thực nghiệm.
* AI Service hoạt động độc lập.
* Learning Path có thể tạo và hiển thị.
* Frontend và Backend tích hợp thành công.
* Docker khởi chạy được hệ thống.
* CI/CD thực hiện được các bước kiểm thử.
* MLflow lưu được thông tin thí nghiệm.
* Có thể trình diễn quy trình triển khai.
* Báo cáo cuối khóa đầy đủ.

---

## 13. USE CASE SPECIFICATION – ĐẶC TẢ CA SỬ DỤNG

### UC-01: Login

* **Actor:** Admin, Student, Advisor.
* **Precondition:** Người dùng có tài khoản hợp lệ.
* **Main Flow:**
  1. Người dùng mở trang đăng nhập.
  2. Nhập tài khoản và mật khẩu.
  3. Nhấn Login.
  4. Backend xác thực.
  5. Backend tạo JWT.
  6. Frontend nhận thông tin xác thực.
  7. Hệ thống chuyển đến Dashboard theo Role.
* **Alternative Flow:**
  * Tài khoản sai: Hiển thị lỗi.
  * Tài khoản bị khóa: Từ chối đăng nhập.
  * Server lỗi: Hiển thị thông báo phù hợp.
* **Postcondition:** Người dùng đăng nhập thành công.

### UC-02: View Academic Performance

* **Actor:** Student.
* **Precondition:** Sinh viên đã đăng nhập.
* **Main Flow:**
  1. Sinh viên mở Dashboard.
  2. Frontend gửi yêu cầu lấy dữ liệu.
  3. Backend kiểm tra quyền.
  4. Backend lấy dữ liệu học tập.
  5. Trả dữ liệu về Frontend.
  6. Hiển thị GPA, biểu đồ và lịch sử học tập.
* **Postcondition:** Sinh viên xem được kết quả học tập của mình.

### UC-03: Predict Student Performance

* **Actor:** Student, Advisor.
* **Precondition:** Người dùng có quyền và sinh viên có đủ dữ liệu đầu vào.
* **Main Flow:**
  1. Người dùng yêu cầu dự đoán.
  2. Backend lấy dữ liệu.
  3. Backend gửi dữ liệu sang AI Service.
  4. AI Service chạy mô hình.
  5. Trả kết quả.
  6. Backend lưu Prediction.
  7. Frontend hiển thị kết quả.
* **Alternative Flow:**
  * Thiếu dữ liệu: Yêu cầu bổ sung.
  * AI Service lỗi: Thông báo không thể dự đoán.
  * Model chưa khả dụng: Không trả kết quả giả định.
* **Postcondition:** Kết quả dự đoán được lưu hoặc hệ thống thông báo lỗi rõ ràng.

### UC-04: Generate Learning Path

* **Actor:** Student.
* **Precondition:** Sinh viên có dữ liệu học tập và kết quả phân tích hợp lệ.
* **Main Flow:**
  1. Sinh viên yêu cầu xem lộ trình.
  2. Backend truy xuất kết quả phân tích.
  3. Recommendation Engine tạo đề xuất.
  4. Backend lưu lộ trình.
  5. Frontend hiển thị Learning Path.
* **Postcondition:** Sinh viên nhận được lộ trình học tập.

### UC-05: Monitor Students

* **Actor:** Advisor.
* **Precondition:** Cố vấn đã đăng nhập và có sinh viên được phân công.
* **Main Flow:**
  1. Cố vấn mở Dashboard.
  2. Hệ thống lấy danh sách sinh viên.
  3. Hiển thị thống kê học tập.
  4. Cố vấn chọn sinh viên.
  5. Hệ thống hiển thị thông tin chi tiết.
  6. Cố vấn xem kết quả dự đoán và lộ trình.
* **Postcondition:** Cố vấn theo dõi được tình hình học tập của sinh viên thuộc phạm vi quản lý.

### UC-06: Manage Users

* **Actor:** Admin.
* **Main Flow:**
  1. Admin mở trang quản lý tài khoản.
  2. Chọn tạo, cập nhật hoặc khóa tài khoản.
  3. Nhập thông tin.
  4. Backend kiểm tra dữ liệu và quyền.
  5. Database được cập nhật.
  6. Hệ thống trả kết quả.

### UC-07: Train and Register Model

* **Actor:** AI/ML Engineer, MLOps Pipeline.
* **Precondition:** Dataset hợp lệ và môi trường huấn luyện sẵn sàng.
* **Main Flow:**
  1. Khởi chạy ML Pipeline.
  2. Kiểm tra Dataset.
  3. Tiền xử lý.
  4. Huấn luyện mô hình.
  5. Đánh giá.
  6. Ghi nhận Metrics vào MLflow.
  7. Kiểm tra tiêu chí.
  8. Đăng ký Model nếu đạt yêu cầu.
  9. Triển khai phiên bản được phê duyệt.
* **Postcondition:** Model được quản lý phiên bản và có thể triển khai.

---

## 14. PROJECT DELIVERABLES – SẢN PHẨM BÀN GIAO

| STT | Sản phẩm | Nội dung |
| :--- | :--- | :--- |
| 1 | SRS | Đặc tả yêu cầu phần mềm |
| 2 | Project Action Plan | Kế hoạch dự án |
| 3 | WBS | Phân rã công việc |
| 4 | Architecture Diagram | Sơ đồ kiến trúc |
| 5 | ERD | Sơ đồ cơ sở dữ liệu |
| 6 | Dataset | Bộ dữ liệu giáo dục |
| 7 | Data Pipeline | Quy trình xử lý dữ liệu |
| 8 | ML Models | Decision Tree, XGBoost, K-Means |
| 9 | Model Evaluation | Báo cáo đánh giá |
| 10 | Backend | Spring Boot REST API |
| 11 | AI Service | Python FastAPI |
| 12 | Frontend | ReactJS Web Portal |
| 13 | Database | PostgreSQL |
| 14 | Docker | Container Configuration |
| 15 | CI/CD | GitHub Actions |
| 16 | MLflow | Model Tracking |
| 17 | Kubernetes | Deployment và Autoscaling |
| 18 | Test Report | Kết quả kiểm thử |
| 19 | User Guide | Hướng dẫn sử dụng |
| 20 | Final Report | Báo cáo dự án cuối khóa |
| 21 | Presentation | Slide và nội dung demo |

---

## 15. PROJECT TEAM AND RESPONSIBILITIES – PHÂN CÔNG NHÓM

Nhóm gồm 5 thành viên.

### Member 1 – Project Manager & Report Lead

* Quản lý tiến độ.
* Theo dõi WBS.
* Điều phối thành viên.
* Quản lý tài liệu.
* Viết Project Action Plan.
* Viết Project Final Report.
* Chuẩn bị slide.
* Điều phối buổi demo và thuyết trình.

### Member 2 – Backend Engineer 1

* Spring Boot Backend.
* PostgreSQL.
* Database Design.
* Authentication.
* Authorization.
* Student Management.
* Advisor Management.
* Academic Management.
* REST API.
* Integration với AI Service.

### Member 3 – Backend Engineer 2 / AI-ML Engineer

* Dataset Processing.
* Data Cleaning.
* EDA.
* Feature Engineering.
* Decision Tree.
* XGBoost.
* K-Means.
* Model Evaluation.
* Prediction API.
* Learning Path Recommendation.

### Member 4 – Frontend Engineer

* UI/UX Design.
* ReactJS.
* Student Portal.
* Advisor Portal.
* Admin Portal.
* Dashboard.
* Charts.
* Learning Path Interface.
* API Integration.

### Member 5 – DevOps/MLOps Engineer

* Docker.
* Docker Compose.
* GitHub Actions.
* CI/CD.
* MLflow.
* Model Deployment.
* Kubernetes.
* Autoscaling.
* Monitoring.
* Deployment Testing.

---

## 16. PROJECT IMPLEMENTATION ROADMAP – LỘ TRÌNH TRIỂN KHAI

Thời gian dự kiến: **6 tuần**.

### Week 1 – Requirement & Design

* Chốt SRS.
* Phân tích Dataset.
* Thiết kế ERD.
* Thiết kế API Contract.
* Thiết kế UI/UX.
* Tạo GitHub Repository.
* Thiết lập môi trường Docker.
* **Deliverable:** Requirement Baseline và System Design.

### Week 2 – Foundation Development

* Xây dựng Authentication.
* Xây dựng Database.
* Xây dựng Data Cleaning.
* Xây dựng Decision Tree baseline.
* Xây dựng Login và Dashboard.
* Docker Compose.
* **Deliverable:** Foundation Modules.

### Week 3 – Core Development

* Student API.
* Academic API.
* XGBoost.
* K-Means.
* Student Portal.
* GitHub Actions.
* **Deliverable:** Core Features.

### Week 4 – AI Integration

* Prediction API.
* Classification API.
* Learning Path.
* Advisor Dashboard.
* MLflow Integration.
* Backend – AI Integration.
* **Deliverable:** Integrated MVP.

### Week 5 – DevOps & Testing

* Hoàn thiện UI.
* Kiểm thử API.
* Đánh giá mô hình.
* Model Registry.
* Kubernetes Deployment.
* Autoscaling.
* Integration Testing.
* **Deliverable:** Release Candidate.

### Week 6 – Finalization

* Fix Bugs.
* Performance Testing.
* Security Testing.
* Kiểm tra toàn bộ chức năng.
* Chuẩn bị Demo.
* Hoàn thiện Final Report.
* Chuẩn bị Presentation.
* **Deliverable:** Final Release.

---

## 17. ACCEPTANCE CRITERIA – TIÊU CHÍ NGHIỆM THU

### 17.1. Functional Acceptance

* Người dùng đăng nhập được.
* Phân quyền đúng theo Role.
* Sinh viên xem được dữ liệu học tập.
* Cố vấn xem được sinh viên được phân công.
* Admin quản lý được tài khoản và dữ liệu.
* AI Service trả được kết quả.
* Hệ thống phân loại sinh viên.
* Hệ thống tạo được dự đoán.
* Hệ thống đề xuất Learning Path.
* Dashboard hiển thị đúng dữ liệu.

### 17.2. AI Acceptance

* Có ít nhất ba thuật toán được triển khai.
* Có kết quả đánh giá thực nghiệm.
* Có bảng so sánh các mô hình.
* Có Confusion Matrix đối với Classification.
* Có Silhouette Score đối với K-Means.
* Có mô hình được lựa chọn dựa trên kết quả đánh giá.
* Có khả năng tái lập thí nghiệm.
* Không có Data Leakage đã biết trong quy trình đánh giá.

### 17.3. DevOps Acceptance

* Docker khởi chạy được các thành phần.
* CI Pipeline thực hiện được kiểm thử.
* MLflow lưu được kết quả huấn luyện.
* Có thể quản lý phiên bản mô hình.
* Có thể triển khai hệ thống.
* Kubernetes Autoscaling hoạt động nếu đây là cấu hình được chọn.
* Có kết quả kiểm thử triển khai.

### 17.4. Documentation Acceptance

* SRS hoàn chỉnh.
* Project Action Plan hoàn chỉnh.
* WBS có phân công.
* Có sơ đồ kiến trúc.
* Có ERD.
* Có API Documentation.
* Có Test Report.
* Có User Guide.
* Có Final Report.
* Có Presentation.

---

## 18. RISKS AND MITIGATION – RỦI RO VÀ GIẢI PHÁP

| ID | Rủi ro | Mức độ | Giải pháp |
| :--- | :--- | :--- | :--- |
| R01 | Dataset không đủ chất lượng | Cao | Kiểm tra và đánh giá dữ liệu từ tuần 1 |
| R02 | Dataset thiếu nhãn | Cao | Xác định chiến lược tạo nhãn hợp lệ |
| R03 | Mô hình dự đoán kém | Cao | So sánh nhiều thuật toán và điều chỉnh Feature |
| R04 | Data Leakage | Cao | Thiết kế quy trình chia dữ liệu đúng |
| R05 | Backend và AI không tương thích | Cao | Thống nhất API Contract sớm |
| R06 | Frontend chậm tiến độ | Trung bình | Sử dụng Mock API trong giai đoạn đầu |
| R07 | Kubernetes quá phức tạp | Cao | Hoàn thiện Docker Compose trước |
| R08 | CI/CD lỗi | Trung bình | Chia Pipeline thành từng bước nhỏ |
| R09 | Không đủ thời gian | Cao | Ưu tiên MVP và chức năng cốt lõi |
| R10 | Không đủ tài nguyên triển khai | Trung bình | Dùng môi trường local hoặc cluster nhỏ |
| R11 | Dữ liệu học tập bị truy cập trái phép | Cao | RBAC và kiểm tra quyền truy cập ở Backend |
| R12 | Kết quả AI gây hiểu nhầm | Cao | Hiển thị giải thích và giới hạn sử dụng |

---

## 19. FUTURE ENHANCEMENTS – HƯỚNG PHÁT TRIỂN

Các chức năng có thể phát triển sau phiên bản đầu:

 1. Deep Learning cho phân tích dữ liệu học tập.
 2. Explainable AI nâng cao.
 3. Reinforcement Learning cho Adaptive Learning.
 4. Tích hợp LMS thực tế.
 5. Real-time Learning Analytics.
 6. Automated Model Retraining.
 7. Data Drift Detection.
 8. Model Performance Monitoring.
 9. Notification System.
10. Mobile Application.
11. AI Learning Assistant.
12. Personalized Course Recommendation.

---

## 20. REQUIREMENTS TRACEABILITY – MA TRẬN TRUY VẾT YÊU CẦU

Ma trận giúp đảm bảo mọi yêu cầu đều có người thực hiện và có kiểm thử.

| Requirement | Module | Responsible | Test |
| :--- | :--- | :--- | :--- |
| FR-01 | Authentication | Backend 1 | TC-AUTH |
| FR-02 | Authorization | Backend 1 | TC-RBAC |
| FR-03 | Student Management | Backend 1 | TC-STUDENT |
| FR-04 | Advisor Management | Backend 1 | TC-ADVISOR |
| FR-05 | Academic Data | Backend 1 | TC-ACADEMIC |
| FR-06 | Data Processing | Backend 2 | TC-DATA |
| FR-07 | Classification | Backend 2 | TC-CLASS |
| FR-08 | Prediction | Backend 2 | TC-PREDICT |
| FR-09 | Learning Path | Backend 2 | TC-PATH |
| FR-10 | Student Dashboard | Frontend | TC-STUDENT-UI |
| FR-11 | Advisor Dashboard | Frontend | TC-ADVISOR-UI |
| FR-12 | Admin Dashboard | Frontend | TC-ADMIN-UI |
| FR-13 | AI Service | Backend 1 + 2 | TC-AI-API |
| FR-14 | MLOps | DevOps | TC-MLOPS |
| FR-15 | Monitoring | DevOps | TC-MONITOR |

---

## 21. CHANGE MANAGEMENT – QUẢN LÝ THAY ĐỔI

Mọi thay đổi yêu cầu phải được ghi nhận.

**Quy trình:**

1. Thành viên đề xuất thay đổi.
2. Trưởng nhóm đánh giá phạm vi ảnh hưởng.
3. Kiểm tra tác động đến Frontend, Backend, AI và DevOps.
4. Thống nhất thay đổi.
5. Cập nhật SRS.
6. Cập nhật WBS.
7. Tạo GitHub Issue.
8. Triển khai và kiểm thử.
9. Đánh dấu hoàn thành.

> Không tự ý thay đổi API Contract, Database Schema hoặc cách định nghĩa nhãn AI mà không thông báo cho các thành viên liên quan.

---

## 22. APPENDIX – PHỤ LỤC

### 22.1. Git Branch Strategy

```text
main
  |
  +-- develop
        |
        +-- feature/backend-core
        |
        +-- feature/ai-ml-service
        |
        +-- feature/frontend-portal
        |
        +-- feature/devops-mlops
```

**Quy tắc:**

* Không commit trực tiếp vào `main`.
* Mỗi tính năng phải có branch riêng.
* Mỗi thành viên tạo Pull Request.
* Code phải được kiểm tra trước khi merge.
* Các thay đổi lớn phải có Issue tương ứng.

### 22.2. Definition of Done (DoD)

Một Task chỉ được xem là hoàn thành khi:

* Code đã hoàn thiện.
* Đáp ứng Acceptance Criteria.
* Có Unit Test phù hợp.
* Không còn lỗi nghiêm trọng đã biết.
* Đã tạo Pull Request.
* Đã được Review.
* Đã merge vào branch tích hợp.
* Có tài liệu cập nhật.
* Có bằng chứng kiểm thử.
* Không làm hỏng chức năng đã hoàn thành.

### 22.3. Documentation Structure

```text
ALPS/
│
├── docs/
│   ├── SRS.md
│   ├── PROJECT_ACTION_PLAN.md
│   ├── WBS.xlsx
│   ├── SYSTEM_ARCHITECTURE.md
│   ├── DATABASE_DESIGN.md
│   ├── API_DOCUMENTATION.md
│   ├── TEST_PLAN.md
│   └── USER_GUIDE.md
│
├── frontend/
│
├── backend/
│
├── ai-service/
│
├── mlops/
│
├── dataset/
│
├── deployment/
│
└── README.md
```

---

**END OF SOFTWARE REQUIREMENTS SPECIFICATION**

* **Document Version:** 1.0
* **Project:** AI-Powered Adaptive Learning & Student Performance Prediction
* **Status:** Initial Requirements Baseline
* **Approval:** Project Team