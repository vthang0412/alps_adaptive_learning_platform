# Hướng dẫn Thiết lập Môi trường – ALPS

## Yêu cầu hệ thống

- **Java 21** (JDK, đã đặt `JAVA_HOME`), không cần cài Gradle hay Maven riêng lẻ cho Backend vì dùng Gradle Wrapper.
- **Node.js 20+** và npm.
- **Python 3.11+** và pip.
- **Docker Desktop / Docker Engine** + Docker Compose (nếu chạy toàn bộ hệ thống bằng container).
- **PostgreSQL 16** (nếu chạy Backend trực tiếp không dùng Docker).

## 1. Thiết lập biến môi trường

Sao chép `.env.example` sang `.env` và thay toàn bộ giá trị `CHANGE_ME_*` bằng giá trị thực của nhóm:

```powershell
Copy-Item .env.example .env
```

Tương tự cho `frontend/.env.example` và `ai-service/.env.example` nếu chạy riêng lẻ. **Không commit `.env`.**

## 2. Chạy Frontend

```powershell
cd frontend
npm install
npm run dev
```

Mặc định Vite chạy tại `http://localhost:5173`. Kiểm thử: `npm test -- --run`; build: `npm run build`.

## 3. Chạy Backend (bắt buộc Gradle Wrapper)

Thiết lập biến môi trường trước khi chạy (ví dụ PowerShell, thay bằng giá trị thực):

```powershell
$env:DATABASE_URL = "jdbc:postgresql://localhost:5432/alps"
$env:DATABASE_USERNAME = "<user>"
$env:DATABASE_PASSWORD = "<password>"
$env:JWT_SECRET = "<chuoi-ngau-nhien-it-nhat-32-ky-tu>"

cd backend
.\gradlew.bat clean
.\gradlew.bat test
.\gradlew.bat build
.\gradlew.bat bootRun
```

Trên Linux/macOS dùng `./gradlew clean`, `./gradlew test`, `./gradlew build`, `./gradlew bootRun`. **Không dùng Maven/`mvn`/`mvnw`.**

Swagger UI: `http://localhost:8080/swagger-ui.html`; Health: `http://localhost:8080/api/v1/health`.

## 4. Chạy AI Service

```powershell
cd ai-service
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```

Swagger UI: `http://localhost:8000/docs`; Health: `http://localhost:8000/health`. Kiểm thử: `pytest -v`.

## 5. Chạy toàn bộ bằng Docker Compose

```powershell
docker compose up --build
```

Compose khởi chạy theo thứ tự phụ thuộc có health check: `postgres` → `backend` / `mlflow` → `frontend` / `ai-service`. Dừng: `docker compose down`; xem log: `docker compose logs -f backend`.

## Lưu ý

- Task 01 chưa có migration nghiệp vụ và chưa có mô hình AI; các endpoint AI trả `501 Not Implemented`.
- Kubernetes chỉ chuẩn bị manifest trong `deployment/kubernetes/`, chưa triển khai thực tế.
