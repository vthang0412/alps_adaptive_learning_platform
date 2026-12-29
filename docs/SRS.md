# SRS – Tóm tắt tham chiếu (ALPS)

Tài liệu này là bản tóm tắt để định vị yêu cầu trong quá trình phát triển; **nguồn tham chiếu chính là file gốc `SRS_Dự án_ALPS .docx`** (phiên bản 1.0, Initial Baseline, ngôn ngữ tiếng Việt). Khi có sự khác biệt, áp dụng file gốc.

## Thông tin chung

- **Tên dự án:** ALPS – AI-Powered Adaptive Learning & Student Performance Prediction (Hệ thống Gợi ý Lộ trình Học tập và Phân loại Trình độ Sinh viên).
- **Mục tiêu (O1–O6):** Phân loại trình độ học tập; dự đoán nguy cơ kết quả học tập thấp; đề xuất lộ trình học tập cá nhân hóa; dashboard phân tích cho sinh viên và cố vấn; tự động hóa MLOps; triển khai Docker/Kubernetes có khả năng mở rộng.
- **Phạm vi In Scope:** Authentication/Authorization, quản lý tài khoản/hồ sơ sinh viên và dữ liệu học tập, Dataset/EDA/Feature Engineering, Decision Tree, XGBoost, K-Means, Model Evaluation, Prediction/Classification/Recommendation, Student & Advisor Dashboard, Docker, CI/CD, MLflow, Kubernetes/HPA, kiểm thử và monitoring cơ bản.
- **Out of Scope:** tích hợp trực tiếp hệ thống đào tạo của trường, tích hợp LMS thương mại, ứng dụng mobile native, thanh toán học phí, ký túc xá/thư viện, tự động ra quyết định học vụ, AI Chatbot đa năng, nhận diện khuôn mặt/giám sát thi, tự động thay thế quyết định của cố vấn.

## Công nghệ theo SRS

| Thành phần | Công nghệ |
|---|---|
| Frontend | ReactJS + Vite |
| Backend | Java Spring Boot |
| AI Service | Python FastAPI |
| Database | PostgreSQL |
| MLOps | MLflow, Docker, GitHub Actions |
| Deployment | Kubernetes |

## Cấu trúc thư mục theo SRS (mục 22.3)

```text
ALPS/
├── docs/
│   ├── SRS.md
│   ├── PROJECT_ACTION_PLAN.md
│   ├── WBS.xlsx
│   ├── SYSTEM_ARCHITECTURE.md
│   ├── DATABASE_DESIGN.md
│   ├── API_DOCUMENTATION.md
│   ├── TEST_PLAN.md
│   └── USER_GUIDE.md
├── frontend/
├── backend/
├── ai-service/
├── mlops/
├── dataset/
├── deployment/
└── README.md
```

Task 01 mở rộng cấu trúc trên theo mục 4 của yêu cầu bàn giao (thêm `.github/workflows/`, `docker-compose.yml`, `.env.example`, `.gitignore`, `docs/PROJECT_SETUP.md`, `docs/BASE_PROJECT_REPORT.md` và các thư mục con chi tiết). `WBS.xlsx` là tài liệu quản lý dự án của nhóm, không thuộc phạm vi mã nguồn Task 01.

## Định nghĩa & thuật ngữ chính

AI, ML, MLOps, EDA, ETL, GPA, LMS, API, CI/CD, DT (Decision Tree), XGBoost, K-Means, HPA, Model Registry, Learning Path, Data Leakage — xem đầy đủ tại mục 1.6 của SRS gốc.
