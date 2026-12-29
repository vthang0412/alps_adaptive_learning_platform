# AI Service - ALPS Base Project

## Overview
FastAPI-based AI Service skeleton per SRS v1.0.

## Structure
```
ai-service/
├── app/
│   ├── main.py           → FastAPI entry point với các endpoint health, predict, classify, cluster, recommend, model/info
│   ├── api/
│   │   ├── health.py     → GET /health → {"status": "UP"}
│   │   ├── prediction.py → POST /predict → 501 Not Implemented (chưa có model)
│   │   ├── classify.py   → POST /classify → 501 Not Implemented
│   │   ├── cluster.py    → POST /cluster → 501 Not Implemented
│   │   └── recommend.py  → POST /recommend → 501 Not Implemented
│   ├── core/
│   │   ├── config.py     → Cấu hình FastAPI, settings
│   │   └── errors.py     → Xử lý lỗi tùy chỉnh
│   ├── schemas/
│   │   ├── prediction.py → Pydantic schema cho /predict
│   │   └── base.py       → Base schema, common fields
│   ├── services/
│   │   └── model_registry.py → Framework cho Model Registry
│   └── models/
│       └── __init__.py   → Models placeholders
├── tests/
│   ├── test_health.py      → Test Pytest cho /health
│   ├── test_prediction.py  → Test endpoint + validation + 501
│   └── test_validation.py  → Test Pydantic validation (422)
├── requirements.txt        → fastapi, uvicorn, pydantic, httpx, pytest, pandas, numpy, scikit-learn, xgboost
├── .env.example            → Biến môi trường (placeholder)
├── README.md               → Mô tả AI Service status
└── main.py                 → Entry point uvicorn app.main:app
```

## Endpoints
- `GET /health` → `{"status": "UP"}` - Health check
- `POST /predict` → 501 Not Implemented - Chưa có model thực tế
- `POST /classify` → 501 Not Implemented
- `POST /cluster` → 501 Not Implemented
- `POST /recommend` → 501 Not Implemented
- `GET /model/info` → 501 Not Implemented

## Chạy service
```bash
# Cài dependencies
pip install -r requirements.txt

# Chạy với uvicorn
uvicorn app.main:app --host 0.0.0.0 --port 8000

# Hoặc dùng Docker
docker build -t alps-ai-service -f deployment/docker/ai-service.Dockerfile .
docker run -p 8000:8000 --name alps-ai-service alps-ai-service
```

## Trạng thái
Skeleton only - Chưa có model thực tế, dự đoán hoặc tính toán.
Sẽ được triển khai trong các Task sau.