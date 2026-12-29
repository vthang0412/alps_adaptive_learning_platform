# RAG/LLM Service - ALPS Base Project

## Overview
FastAPI-based RAG (Retrieval-Augmented Generation) and LLM Service skeleton per SRS v1.0 §8.

## Structure
```
rag-service/
├── app/
│   ├── main.py           → FastAPI entry point với health, document ingestion, search, chat, model/info
│   ├── api/
│   │   ├── health.py     → GET /health → {"status": "UP"}
│   │   ├── documents.py    → POST /documents/ingest, POST /documents/search
│   │   ├── chat.py       → POST /chat
│   │   └── model.py      → GET /model/info
│   ├── core/
│   │   ├── config.py     → Cấu hình RAG service
│   │   ├── embedding.py  → Interface cho embedding models
│   │   ├── retrieval.py  → Interface cho retrieval strategies
│   │   ├── generation.py → Interface cho generation/LLM
│   │   ├── citations.py  → Interface cho citation metadata
│   │   ├── guardrails.py → Interface cho guardrails
│   │   └── providers.py  → Interface cho LLM providers
│   ├── schemas/
│   │   ├── document.py   → Schema cho ingest và search documents
│   │   ├── chat.py       → Schema cho chat requests
│   │   └── base.py       → Base schema, common fields
│   ├── ingestion/        → Document ingestion pipeline skeleton
│   │   └── __init__.py
│   ├── chunking/         → Text chunking strategies skeleton
│   │   └── __init__.py
│   ├── embedding/        → Embedding models interface skeleton
│   │   └── __init__.py
│   ├── retrieval/        → Retrieval strategies skeleton
│   │   └── __init__.py
│   ├── generation/       → LLM generation strategies skeleton
│   │   └── __init__.py
│   ├── citations/        → Citation metadata skeleton
│   │   └── __init__.py
│   ├── guardrails/       → Guardrails skeleton
│   │   └── __init__.py
│   └── providers/        → LLM providers interface skeleton
│       └── __init__.py
├── tests/
│   ├── test_health.py      → Test Pytest cho /health
│   └── ...               → Test files cho các endpoint
├── requirements.txt        → fastapi, uvicorn, pydantic, httpx, pytest, sentence-transformers, qdrant-client
├── .env.example            → Biến môi trường (placeholder)
├── README.md               → Mô tả RAG Service status
└── main.py                 → Entry point uvicorn app.main:app
```

## Endpoints
- `GET /health` → `{"status": "UP"}` - Health check
- `POST /documents/ingest` → 501 Not Implemented - Chưa có ingestion thực tế
- `POST /documents/search` → 501 Not Implemented - Chưa có search thực tế
- `POST /chat` → 501 Not Implemented - Chưa có chatbot/LLM
- `GET /model/info` → 501 Not Implemented

## Cấu hình
- Qdrant vector database cho document storage và retrieval
- sentence-transformers cho embedding generation
- Cấu hình LLM provider (openai, v.v. - optional)

## Chạy service
```bash
# Cài dependencies
pip install -r requirements.txt

# Chạy với uvicorn
uvicorn app.main:app --host 0.0.0.0 --port 8001

# Hoặc dùng Docker (chưa được tạo Dockerfile trong Task 01)
```

## Trạng thái
Skeleton only - Chưa có ingestion dữ liệu thực tế, gọi LLM thực tế hoặc chatbot hoàn chỉnh.
Chứa interface và schema cho các module: ingestion, chunking, embedding, retrieval, generation, citations, guardrails, providers.
Sẽ được triển khai trong các Task sau.